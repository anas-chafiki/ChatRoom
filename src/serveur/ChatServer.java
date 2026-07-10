package serveur;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Serveur de chat avec authentification et chatrooms
 */
public class ChatServer {


    private static final int PORT = 5000;
    private final DatabaseManager dbManager;
    private final Map<Integer, Set<ClientHandler>> chatroomClients = new HashMap<>();
    private final Set<ClientHandler> clients = Collections.synchronizedSet(new HashSet<>());
    private final ExecutorService pool = Executors.newCachedThreadPool();

    public ChatServer() {
        dbManager = new DatabaseManager();
        // Tester la connexion et lister les chatrooms
        dbManager.testConnection();
    }

    public static void main(String[] args) {
        new ChatServer().start();
    }

    private void start() {
        System.out.println("Chat server starting on port " + PORT + " ...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
        Socket socket = serverSocket.accept();

                System.out.println("Client connected: " + socket.getRemoteSocketAddress());
                ClientHandler handler = new ClientHandler(socket, this);
                clients.add(handler);
                pool.execute(handler);
            }
        } catch (IOException e) {
            System.err.println("Server stopped with error: " + e.getMessage());
        } finally {
            pool.shutdownNow();
        }
    }

    void broadcast(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != sender) {
                    client.send(message);
                }
            }
        }
    }

    void remove(ClientHandler handler) {
        clients.remove(handler);
    }

    private class ClientHandler implements Runnable {
        private final Socket socket;
        private final ChatServer server;
        private PrintWriter out;
        private DatabaseManager.User user;
        private int chatroomId = -1;
        private boolean authenticated = false;

        ClientHandler(Socket socket, ChatServer server) {
            this.socket = socket;
            this.server = server;
        }

        @Override
        public void run() {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                out = new PrintWriter(socket.getOutputStream(), true);
                String line;
                while ((line = reader.readLine()) != null) {
                    try {
                        handleCommand(line);
                    } catch (Exception e) {
                        System.err.println("Erreur lors du traitement de la commande: " + e.getMessage());
                        e.printStackTrace();
                        // Envoyer une erreur au client si possible
                        if (out != null) {
                            send("ERROR:Failed to process message");
                        }
                    }
                }
            } catch (OutOfMemoryError e) {
                System.err.println("Erreur mémoire - message trop volumineux du client: " + (user != null ? user.username : "?"));
                e.printStackTrace();
            } catch (IOException e) {
                System.err.println("Client disconnected: " + e.getMessage());
            } finally {
                if (chatroomId != -1) {
                    removeFromChatroom();
                }
                server.remove(this);
                closeQuietly();
            }
        }
        
        private void handleCommand(String command) {
            if (command.startsWith("AUTH:")) {
                // Format: AUTH:LOGIN:username:password ou AUTH:SIGNUP:username:email:password
                String[] parts = command.substring(5).split(":");
                if (parts.length >= 3) {
                    if (parts[0].equals("LOGIN")) {
                        user = server.dbManager.authenticateUser(parts[1], parts[2]);
                        if (user != null) {
                            authenticated = true;
                            send("AUTH:SUCCESS:" + user.username);
                        } else {
                            send("AUTH:FAILED");
                        }
                    } else if (parts[0].equals("SIGNUP")) {
                        if (parts.length >= 4) {
                            if (server.dbManager.usernameExists(parts[1])) {
                                send("AUTH:FAILED:Username exists");
                            } else if (server.dbManager.emailExists(parts[2])) {
                                send("AUTH:FAILED:Email exists");
                            } else if (server.dbManager.createUser(parts[1], parts[2], parts[3])) {
                                user = server.dbManager.authenticateUser(parts[1], parts[3]);
                                authenticated = true;
                                send("AUTH:SUCCESS:" + user.username);
                            } else {
                                send("AUTH:FAILED");
                            }
                        }
                    }
                }
            } else if (command.startsWith("CREATE_ROOM:")) {
                // Format: CREATE_ROOM:name:description
                if (!authenticated) {
                    send("ERROR:Not authenticated");
                    return;
                }
                String[] parts = command.substring(12).split(":", 2);
                if (parts.length >= 1) {
                    String name = parts[0];
                    String desc = parts.length > 1 ? parts[1] : "";
                    int roomId = server.dbManager.createChatroom(name, desc, user.id);
                    if (roomId > 0) {
                        chatroomId = roomId;
                        addToChatroom();
                        send("ROOM:CREATED:" + roomId + ":" + name);
                        // Pas besoin d'envoyer l'historique car la room vient d'être créée (vide)
                    } else {
                        send("ROOM:FAILED");
                    }
                }
            } else if (command.startsWith("JOIN_ROOM:")) {
                // Format: JOIN_ROOM:roomId
                if (!authenticated) {
                    send("ERROR:Not authenticated");
                    return;
                }
                try {
                    int roomId = Integer.parseInt(command.substring(10));
                    if (server.dbManager.joinChatroom(user.id, roomId)) {
                        chatroomId = roomId;
                        addToChatroom();
                        send("ROOM:JOINED:" + roomId);
                        // Envoyer les messages historiques
                        sendHistoryMessages(roomId);
                    } else {
                        send("ROOM:FAILED");
                    }
                } catch (NumberFormatException e) {
                    send("ROOM:INVALID_ID");
                }
            } else if (command.startsWith("LIST_ROOMS")) {
                if (!authenticated) {
                    send("ERROR:Not authenticated");
                    return;
                }
                var rooms = server.dbManager.getAvailableChatrooms();
                StringBuilder response = new StringBuilder("ROOMS:");
                for (var room : rooms) {
                    response.append(room.id).append(":").append(room.name).append(";");
                }
                send(response.toString());
            } else if (command.startsWith("LIST_MY_ROOMS")) {
                // Liste les rooms créées ET les rooms où l'utilisateur est membre
                if (!authenticated) {
                    send("ERROR:Not authenticated");
                    return;
                }
                var createdRooms = server.dbManager.getUserCreatedChatrooms(user.id);
                var memberRooms = server.dbManager.getUserMemberChatrooms(user.id);
                
                // Combiner et dédupliquer
                java.util.Set<Integer> roomIds = new java.util.HashSet<>();
                java.util.List<DatabaseManager.Chatroom> allRooms = new java.util.ArrayList<>();
                
                for (var room : createdRooms) {
                    if (!roomIds.contains(room.id)) {
                        roomIds.add(room.id);
                        allRooms.add(room);
                    }
                }
                for (var room : memberRooms) {
                    if (!roomIds.contains(room.id)) {
                        roomIds.add(room.id);
                        allRooms.add(room);
                    }
                }
                
                StringBuilder response = new StringBuilder("MY_ROOMS:");
                for (var room : allRooms) {
                    boolean isCreator = room.creatorId == user.id;
                    response.append(room.id).append(":").append(room.name).append(":")
                           .append(isCreator ? "creator" : "member").append(";");
                }
                send(response.toString());
            } else if (command.startsWith("JOIN_ROOM_BY_NAME:")) {
                // Format: JOIN_ROOM_BY_NAME:roomName
                // Rejoint directement une room par son nom (sans demande)
                if (!authenticated) {
                    send("ERROR:Not authenticated");
                    return;
                }
                // CORRECTION: JOIN_ROOM_BY_NAME: fait 18 caractères (indices 0-17)
                // substring(18) commence après le ':' donc à l'index 18
                String roomName = command.substring(18).trim();
                System.out.println("========================================");
                System.out.println("JOIN_ROOM_BY_NAME reçu");
                System.out.println("Commande complète: '" + command + "'");
                System.out.println("Nom extrait: '" + roomName + "' (longueur: " + roomName.length() + ")");
                System.out.println("User ID: " + user.id + ", Username: " + user.username);
                
                // Vérifier la connexion DB
                if (server.dbManager == null) {
                    System.err.println("ERREUR: dbManager est NULL !");
                    send("ROOM:ERROR:DB_NOT_CONNECTED");
                    return;
                }
                
                DatabaseManager.Chatroom room = server.dbManager.findChatroomByName(roomName);
                if (room == null) {
                    System.out.println("✗✗✗ Room non trouvée: '" + roomName + "'");
                    send("ROOM:NOT_FOUND");
                } else {
                    System.out.println("✓✓✓ Room trouvée: ID=" + room.id + ", Name='" + room.name + "'");
                    // Vérifier si l'utilisateur est déjà membre
                    if (server.dbManager.isUserInChatroom(user.id, room.id)) {
                        chatroomId = room.id;
                        addToChatroom();
                        send("ROOM:JOINED:" + room.id);
                        System.out.println("Utilisateur déjà membre, rejoint la room ID: " + room.id);
                        // Envoyer les messages historiques
                        sendHistoryMessages(room.id);
                    } else {
                        // Ajouter directement l'utilisateur à la room
                        if (server.dbManager.joinChatroom(user.id, room.id)) {
                            chatroomId = room.id;
                            addToChatroom();
                            send("ROOM:JOINED:" + room.id);
                            System.out.println("✓ Utilisateur ajouté et rejoint la room ID: " + room.id);
                            // Envoyer les messages historiques
                            sendHistoryMessages(room.id);
                        } else {
                            send("ROOM:JOIN_FAILED");
                            System.err.println("✗ Échec de l'ajout à la room");
                        }
                    }
                }
                System.out.println("========================================");
            } else if (command.startsWith("GET_PENDING_REQUESTS")) {
                // Récupérer toutes les demandes en attente pour toutes les chatrooms dont l'utilisateur est créateur
                if (!authenticated) {
                    send("ERROR:Not authenticated");
                    return;
                }
                // Récupérer toutes les rooms créées par l'utilisateur
                var createdRooms = server.dbManager.getUserCreatedChatrooms(user.id);
                StringBuilder response = new StringBuilder("REQUESTS:");
                
                for (var room : createdRooms) {
                    var requests = server.dbManager.getPendingJoinRequests(room.id);
                    for (var req : requests) {
                        response.append(req.id).append(":").append(req.userId).append(":").append(req.username)
                               .append(":").append(room.id).append(":").append(room.name).append(";");
                    }
                }
                
                send(response.toString());
            } else if (command.startsWith("GET_ROOM_REQUESTS:")) {
                // Récupérer les demandes pour une room spécifique
                if (!authenticated) {
                    send("ERROR:Not authenticated");
                    return;
                }
                try {
                    int roomId = Integer.parseInt(command.substring(18));
                    // Vérifier que l'utilisateur est bien le créateur
                    if (server.dbManager.isChatroomCreator(user.id, roomId)) {
                        var requests = server.dbManager.getPendingJoinRequests(roomId);
                        StringBuilder response = new StringBuilder("ROOM_REQUESTS:");
                        for (var req : requests) {
                            response.append(req.id).append(":").append(req.userId).append(":").append(req.username).append(";");
                        }
                        send(response.toString());
                    } else {
                        send("ERROR:Not creator");
                    }
                } catch (NumberFormatException e) {
                    send("ERROR:Invalid room ID");
                }
            } else if (command.startsWith("ACCEPT_REQUEST:")) {
                // Format: ACCEPT_REQUEST:requestId:roomId
                if (!authenticated) {
                    send("ERROR:Not authenticated");
                    return;
                }
                try {
                    String[] parts = command.substring(15).split(":");
                    int requestId = Integer.parseInt(parts[0]);
                    int roomId = Integer.parseInt(parts[1]);
                    
                    // Vérifier que l'utilisateur est bien le créateur de la chatroom
                    if (!server.dbManager.isChatroomCreator(user.id, roomId)) {
                        send("REQUEST:ACCEPT_FAILED:Not creator");
                        return;
                    }
                    
                    // Trouver la demande
                    var requests = server.dbManager.getPendingJoinRequests(roomId);
                    DatabaseManager.JoinRequest targetRequest = null;
                    for (var req : requests) {
                        if (req.id == requestId) {
                            targetRequest = req;
                            break;
                        }
                    }
                    
                    if (targetRequest != null && server.dbManager.acceptJoinRequest(requestId, roomId, targetRequest.userId)) {
                        send("REQUEST:ACCEPTED:" + roomId);
                        System.out.println("Demande " + requestId + " acceptée par " + user.username + " pour room " + roomId);
                        // Notifier l'utilisateur qui a fait la demande
                        server.notifyUserRequestAccepted(targetRequest.userId, roomId);
                    } else {
                        send("REQUEST:ACCEPT_FAILED");
                    }
                } catch (NumberFormatException e) {
                    send("REQUEST:INVALID_ID");
                } catch (ArrayIndexOutOfBoundsException e) {
                    send("REQUEST:INVALID_FORMAT");
                }
            } else if (command.startsWith("REJECT_REQUEST:")) {
                // Format: REJECT_REQUEST:requestId:roomId
                if (!authenticated) {
                    send("ERROR:Not authenticated");
                    return;
                }
                try {
                    String[] parts = command.substring(15).split(":");
                    int requestId = Integer.parseInt(parts[0]);
                    int roomId = Integer.parseInt(parts[1]);
                    
                    // Vérifier que l'utilisateur est bien le créateur de la chatroom
                    if (!server.dbManager.isChatroomCreator(user.id, roomId)) {
                        send("REQUEST:REJECT_FAILED:Not creator");
                        return;
                    }
                    
                    if (server.dbManager.rejectJoinRequest(requestId)) {
                        send("REQUEST:REJECTED");
                        System.out.println("Demande " + requestId + " refusée par " + user.username);
                        // Notifier l'utilisateur qui a fait la demande
                        server.notifyUserRequestRejected(Integer.parseInt(parts[0]));
                    } else {
                        send("REQUEST:REJECT_FAILED");
                    }
                } catch (NumberFormatException e) {
                    send("REQUEST:INVALID_ID");
                } catch (ArrayIndexOutOfBoundsException e) {
                    send("REQUEST:INVALID_FORMAT");
                }
            } else if (command.startsWith("CHECK_IS_CREATOR")) {
                // Vérifier si l'utilisateur est le créateur ou admin de la chatroom actuelle
                if (!authenticated) {
                    send("IS_CREATOR:false:false");
                    return;
                }
                if (chatroomId == -1) {
                    send("IS_CREATOR:false:false");
                    return;
                }
                boolean isCreator = server.dbManager.isChatroomCreator(user.id, chatroomId);
                boolean isAdmin = server.dbManager.isChatroomAdmin(user.id, chatroomId);
                send("IS_CREATOR:" + (isCreator ? "true" : "false") + ":" + (isAdmin ? "true" : "false"));
            } else if (command.startsWith("GET_MEMBERS")) {
                // Récupérer la liste des membres de la chatroom actuelle
                if (!authenticated) {
                    send("ERROR:Not authenticated");
                    return;
                }
                if (chatroomId == -1) {
                    send("ERROR:Not in a chatroom");
                    return;
                }
                // Vérifier que l'utilisateur est le créateur ou admin
                boolean isCreator = server.dbManager.isChatroomCreator(user.id, chatroomId);
                boolean isAdmin = server.dbManager.isChatroomAdmin(user.id, chatroomId);
                if (!isCreator && !isAdmin) {
                    send("ERROR:Not creator or admin");
                    return;
                }
                
                var members = server.dbManager.getChatroomMembers(chatroomId);
                System.out.println("GET_MEMBERS: Nombre de membres trouvés: " + members.size());
                StringBuilder response = new StringBuilder("MEMBERS:");
                for (var member : members) {
                    String role = "member";
                    if (member.isCreator) {
                        role = "creator";
                    } else if (member.isAdmin) {
                        role = "admin";
                    }
                    String memberStr = member.userId + ":" + member.username + ":" + member.email + ":" + role + ";";
                    System.out.println("  - Membre: " + memberStr);
                    response.append(memberStr);
                }
                String finalResponse = response.toString();
                System.out.println("Réponse envoyée: " + finalResponse);
                send(finalResponse);
            } else if (command.startsWith("PROMOTE_TO_ADMIN:")) {
                // Format: PROMOTE_TO_ADMIN:memberUserId
                if (!authenticated) {
                    send("ERROR:Not authenticated");
                    return;
                }
                if (chatroomId == -1) {
                    send("ERROR:Not in a chatroom");
                    return;
                }
                // Vérifier que l'utilisateur est le créateur (seul le créateur peut promouvoir)
                if (!server.dbManager.isChatroomCreator(user.id, chatroomId)) {
                    send("ERROR:Only creator can promote");
                    return;
                }
                
                try {
                    int memberUserId = Integer.parseInt(command.substring(17));
                    // Utiliser l'ID de l'utilisateur actuel comme créateur (déjà vérifié)
                    if (server.dbManager.promoteToAdmin(chatroomId, memberUserId, user.id)) {
                        send("ADMIN:PROMOTED:" + memberUserId);
                    } else {
                        send("ADMIN:PROMOTE_FAILED");
                    }
                } catch (NumberFormatException e) {
                    send("ERROR:Invalid member ID");
                }
            } else if (command.startsWith("REMOVE_MEMBER:")) {
                // Format: REMOVE_MEMBER:memberUserId
                if (!authenticated) {
                    send("ERROR:Not authenticated");
                    return;
                }
                if (chatroomId == -1) {
                    send("ERROR:Not in a chatroom");
                    return;
                }
                // Vérifier que l'utilisateur est le créateur
                if (!server.dbManager.isChatroomCreator(user.id, chatroomId)) {
                    send("ERROR:Not creator");
                    return;
                }
                
                try {
                    int memberUserId = Integer.parseInt(command.substring(14));
                    // user.id est le créateur (déjà vérifié)
                    if (server.dbManager.removeMemberFromChatroom(chatroomId, memberUserId, user.id)) {
                        send("MEMBER:REMOVED:" + memberUserId);
                        // Notifier le membre qu'il a été supprimé
                        server.notifyMemberRemoved(memberUserId, chatroomId);
                    } else {
                        send("MEMBER:REMOVE_FAILED");
                    }
                } catch (NumberFormatException e) {
                    send("ERROR:Invalid member ID");
                }
            } else if (authenticated && chatroomId != -1) {
                // Message normal dans la chatroom
                // Format simplifié : "username : message" (sans l'adresse IP)
                // Pour les messages spéciaux [IMG] et [AUD], on préserve le format original
                String taggedMessage;
                String messageType = "text";
                String cleanCommand = command;
                
                if (command.startsWith("[IMG]") || command.startsWith("[AUD]")) {
                    // Messages spéciaux : préserver le format mais ajouter le préfixe pour compatibilité
                    messageType = command.startsWith("[IMG]") ? "image" : "audio";
                    
                    // Nettoyer le Base64 dans le message (supprimer les sauts de ligne et espaces)
                    // Format: [IMG]username|fileName|base64 ou [AUD]username|fileName|base64
                    try {
                        String prefix = command.startsWith("[IMG]") ? "[IMG]" : "[AUD]";
                        String data = command.substring(prefix.length());
                        String[] parts = data.split("\\|", 3);
                        if (parts.length >= 3) {
                            // Nettoyer le Base64 (partie 2)
                            String base64 = parts[2].replaceAll("\\s+", "");
                            cleanCommand = prefix + parts[0] + "|" + parts[1] + "|" + base64;
                        }
                    } catch (Exception e) {
                        System.err.println("Erreur lors du nettoyage du Base64: " + e.getMessage());
                        // Utiliser la commande originale si le nettoyage échoue
                        cleanCommand = command;
                    }
                    
                    taggedMessage = user.username + " : " + cleanCommand;
                } else {
                    // Message texte normal
                    taggedMessage = user.username + " : " + command;
                }
                
                // Logs adaptés selon le type de message (réduire pour les messages Base64)
                if (messageType.equals("text")) {
                    System.out.println("\n=== MESSAGE RECU ===");
                    System.out.println("De: " + user.username);
                    System.out.println("Room ID: " + chatroomId);
                    System.out.println("Type: " + messageType);
                    System.out.println("Message: " + (command.length() > 200 ? command.substring(0, 200) + "..." : command));
                    System.out.println("=== FIN MESSAGE ===\n");
                } else {
                    // Message image/audio - logs réduits
                    int base64Length = 0;
                    if (cleanCommand.contains("|")) {
                        String[] parts = cleanCommand.split("\\|");
                        if (parts.length >= 3) {
                            base64Length = parts[2].length();
                        }
                    }
                    System.out.println("\n=== MESSAGE RECU ===");
                    System.out.println("De: " + user.username);
                    System.out.println("Room ID: " + chatroomId);
                    System.out.println("Type: " + messageType);
                    System.out.println("Taille Base64: " + base64Length + " caractères");
                    System.out.println("=== FIN MESSAGE ===\n");
                }
                
                // Sauvegarder dans la BD (utiliser la commande nettoyée)
                try {
                    server.dbManager.saveMessage(chatroomId, user.id, messageType, cleanCommand);
                } catch (Exception e) {
                    System.err.println("Erreur lors de la sauvegarde du message: " + e.getMessage());
                    // Continuer même si la sauvegarde échoue
                }
                
                // Broadcast aux autres clients dans la même room
                server.broadcastToChatroom(taggedMessage, this, chatroomId);
            } else if (authenticated) {
                System.out.println("⚠ Message reçu mais utilisateur pas dans une room (chatroomId=" + chatroomId + ")");
                send("ERROR:Not in a chatroom. Join a room first.");
            }
            }
        
        private void addToChatroom() {
            synchronized (server.chatroomClients) {
                server.chatroomClients.computeIfAbsent(chatroomId, k -> Collections.synchronizedSet(new HashSet<>())).add(this);
                System.out.println("✓ Utilisateur '" + (user != null ? user.username : "?") + "' ajouté à la room ID: " + chatroomId);
                // Debug: compter les clients dans cette room
                Set<ClientHandler> roomClients = server.chatroomClients.get(chatroomId);
                if (roomClients != null) {
                    System.out.println("  Total clients dans room " + chatroomId + ": " + roomClients.size());
                    for (ClientHandler client : roomClients) {
                        System.out.println("    - " + (client.user != null ? client.user.username : "?"));
                    }
                }
            }
        }
        
        private void removeFromChatroom() {
            synchronized (server.chatroomClients) {
                Set<ClientHandler> roomClients = server.chatroomClients.get(chatroomId);
                if (roomClients != null) {
                    roomClients.remove(this);
                }
            }
        }
        
        /**
         * Envoie les messages historiques de la chatroom au client
         */
        private void sendHistoryMessages(int roomId) {
            try {
                var messages = server.dbManager.getMessages(roomId);
                if (messages.isEmpty()) {
                    System.out.println("Aucun message historique pour la room " + roomId);
                    return;
                }
                
                System.out.println("Envoi de " + messages.size() + " messages historiques à " + (user != null ? user.username : "?"));
                
                // Envoyer chaque message dans le format attendu par le client
                for (var msg : messages) {
                    String formattedMessage;
                    if (msg.messageType.equals("text")) {
                        // Messages texte : format "username : content"
                        formattedMessage = msg.username + " : " + msg.content;
                    } else if (msg.messageType.equals("image") || msg.messageType.equals("audio")) {
                        // Messages image/audio : le username est déjà dans le contenu
                        // Format sauvegardé: [IMG]username|fileName|base64 ou [AUD]username|fileName|base64
                        // On doit ajouter "username : " devant pour le format d'affichage
                        // Mais attention : extraire le vrai username du contenu pour éviter la duplication
                        String content = msg.content;
                        if (content.startsWith("[IMG]") || content.startsWith("[AUD]")) {
                            // Le format est déjà correct, juste ajouter le préfixe username
                            formattedMessage = msg.username + " : " + content;
                        } else {
                            // Format inattendu, utiliser le username de la BD
                            formattedMessage = msg.username + " : " + content;
                        }
                    } else {
                        // Type inconnu, format par défaut
                        formattedMessage = msg.username + " : " + msg.content;
                    }
                    
                    // Préfixer avec HISTORY: pour indiquer que c'est un message historique
                    send("HISTORY:" + formattedMessage);
                }
                
                // Envoyer un marqueur de fin d'historique
                send("HISTORY:END");
                System.out.println("✓ Historique envoyé avec succès");
            } catch (Exception e) {
                System.err.println("Erreur lors de l'envoi de l'historique: " + e.getMessage());
                e.printStackTrace();
            }
        }

        void send(String message) {
            if (out != null) {
                out.println(message);
            }
        }

        private void closeQuietly() {
            try {
                socket.close();
            } catch (IOException ignored) {
                // ignore
            }
        }
    }
    
    void broadcastToChatroom(String message, ClientHandler sender, int chatroomId) {
        synchronized (chatroomClients) {
            Set<ClientHandler> roomClients = chatroomClients.get(chatroomId);
            if (roomClients != null) {
                System.out.println("Broadcast à room " + chatroomId + " - " + roomClients.size() + " client(s) connecté(s)");
                int sentCount = 0;
                for (ClientHandler client : roomClients) {
                    if (client != sender && client.user != null) {
                        client.send(message);
                        sentCount++;
                        System.out.println("  → Message envoyé à: " + client.user.username);
                    } else if (client == sender) {
                        System.out.println("  ⊗ Ignoré (expéditeur): " + (client.user != null ? client.user.username : "?"));
                    }
                }
                System.out.println("  Total messages envoyés: " + sentCount + " sur " + (roomClients.size() - 1) + " autre(s) client(s)");
            } else {
                System.err.println("✗ Aucun client dans la room " + chatroomId + " (roomClients est null)");
            }
        }
    }
    
    /**
     * Notifie le créateur d'une chatroom qu'une nouvelle demande d'adhésion a été faite
     * Envoie un message dans le chat si le créateur est connecté à cette room
     */
    void notifyCreatorOfJoinRequest(int chatroomId, int creatorId, int requesterUserId, String requesterUsername, String chatroomName) {
        synchronized (clients) {
            // Récupérer la demande pour avoir son ID
            var requests = dbManager.getPendingJoinRequests(chatroomId);
            int requestId = -1;
            for (var req : requests) {
                if (req.userId == requesterUserId && req.chatroomId == chatroomId) {
                    requestId = req.id;
                    break;
                }
            }
            
            for (ClientHandler client : clients) {
                if (client.user != null && client.user.id == creatorId) {
                    // Envoyer une notification dans le chat si le créateur est dans la room
                    if (client.chatroomId == chatroomId) {
                        // Message spécial dans le chat avec les boutons d'action
                        String notificationMsg = String.format(
                            "JOIN_REQUEST:%d:%d:%s:%s", 
                            requestId, requesterUserId, requesterUsername, chatroomName
                        );
                        client.send(notificationMsg);
                        System.out.println("Notification envoyée dans le chat au créateur (ID: " + creatorId + ") pour la demande de " + requesterUsername);
                    } else {
                        // Notification générale si le créateur n'est pas dans la room
                        client.send("NOTIFICATION:NEW_JOIN_REQUEST:" + chatroomId + ":" + requesterUsername + ":" + chatroomName);
                        System.out.println("Notification générale envoyée au créateur (ID: " + creatorId + ") pour la demande de " + requesterUsername);
                    }
                }
            }
        }
    }
    
    /**
     * Notifie un utilisateur que sa demande d'adhésion a été acceptée
     */
    void notifyUserRequestAccepted(int userId, int chatroomId) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client.user != null && client.user.id == userId) {
                    client.send("REQUEST:ACCEPTED:" + chatroomId);
                    System.out.println("Notification d'acceptation envoyée à l'utilisateur ID: " + userId + " pour room " + chatroomId);
                }
            }
        }
    }
    
    /**
     * Notifie un utilisateur que sa demande d'adhésion a été refusée
     */
    void notifyUserRequestRejected(int userId) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client.user != null && client.user.id == userId) {
                    client.send("REQUEST:REJECTED");
                    System.out.println("Notification de refus envoyée à l'utilisateur ID: " + userId);
                }
            }
        }
    }
    
    /**
     * Notifie un membre qu'il a été supprimé d'une chatroom
     */
    void notifyMemberRemoved(int userId, int chatroomId) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client.user != null && client.user.id == userId) {
                    client.send("MEMBER:REMOVED:" + chatroomId);
                    System.out.println("Notification de suppression envoyée à l'utilisateur ID: " + userId + " pour room " + chatroomId);
                    // Retirer le membre de la room s'il est connecté
                    if (client.chatroomId == chatroomId) {
                        client.chatroomId = -1;
                        synchronized (chatroomClients) {
                            Set<ClientHandler> roomClients = chatroomClients.get(chatroomId);
                            if (roomClients != null) {
                                roomClients.remove(client);
                            }
                        }
                    }
                }
            }
        }
    }
}

