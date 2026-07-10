package Client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Gestion de la connexion au serveur avec authentification
 */
public class ServerConnection {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String username;
    private int chatroomId = -1;
    
    // Pour les callbacks de réponses asynchrones
    private java.util.function.Consumer<String[]> membersCallback = null;
    private final Object membersCallbackLock = new Object();
    
    // Classe pour retourner les valeurs isCreator et isAdmin
    public static class CreatorStatus {
        public final boolean isCreator;
        public final boolean isAdmin;
        
        public CreatorStatus(boolean isCreator, boolean isAdmin) {
            this.isCreator = isCreator;
            this.isAdmin = isAdmin;
        }
    }
    
    private java.util.function.Consumer<CreatorStatus> isCreatorCallback = null;
    private final Object isCreatorCallbackLock = new Object();
    
    public boolean connect(String host, int port) {
        try {
            socket = new Socket(host, port);
            socket.setSoTimeout(0);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            System.out.println("Connecté au serveur " + host + ":" + port);
            return true;
        } catch (IOException e) {
            System.err.println("Erreur de connexion : " + e.getMessage());
            return false;
        }
    }
    
    public boolean authenticate(String username, String password, boolean isSignUp, String email) {
        try {
            String command;
            if (isSignUp) {
                command = "AUTH:SIGNUP:" + username + ":" + email + ":" + password;
            } else {
                command = "AUTH:LOGIN:" + username + ":" + password;
            }
            
            System.out.println("Envoi commande: " + command);
            out.println(command);
            out.flush();
            
            System.out.println("Attente réponse du serveur...");
            String response = in.readLine();
            System.out.println("Réponse reçue: " + response);
            
            if (response != null && response.startsWith("AUTH:SUCCESS:")) {
                this.username = response.substring(13);
                System.out.println("✓ Authentification réussie pour: " + this.username);
                return true;
            }
            
            if (response != null) {
                if (response.contains("Username exists")) {
                    System.out.println("✗ Erreur: Ce nom d'utilisateur existe déjà");
                } else if (response.contains("Email exists")) {
                    System.out.println("✗ Erreur: Cet email existe déjà");
                } else if (response.contains("FAILED")) {
                    System.out.println("✗ Authentification échouée");
                } else {
                    System.out.println("✗ Réponse inattendue: " + response);
                }
            } else {
                System.out.println("✗ Aucune réponse du serveur");
            }
            return false;
        } catch (IOException e) {
            System.err.println("Erreur d'authentification : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean createChatroom(String name, String description) {
        try {
            out.println("CREATE_ROOM:" + name + ":" + description);
            String response = in.readLine();
            
            if (response != null && response.startsWith("ROOM:CREATED:")) {
                String[] parts = response.substring(13).split(":");
                chatroomId = Integer.parseInt(parts[0]);
                return true;
            }
            return false;
        } catch (IOException e) {
            return false;
        }
    }
    
    public boolean joinChatroom(int roomId) {
        try {
            out.println("JOIN_ROOM:" + roomId);
            String response = in.readLine();
            
            if (response != null && response.startsWith("ROOM:JOINED:")) {
                chatroomId = Integer.parseInt(response.substring(12));
                return true;
            }
            return false;
        } catch (IOException e) {
            return false;
        }
    }
    
    public boolean joinChatroomByName(String roomName) {
        try {
            System.out.println("Demande de rejoindre directement: " + roomName);
            out.println("JOIN_ROOM_BY_NAME:" + roomName);
            out.flush();
            String response = in.readLine();
            System.out.println("Réponse serveur: " + response);
            
            if (response != null && response.startsWith("ROOM:JOINED:")) {
                chatroomId = Integer.parseInt(response.substring(12));
                System.out.println("✓ Rejoint room ID: " + chatroomId);
                return true;
            } else if (response != null && response.startsWith("ROOM:NOT_FOUND")) {
                System.out.println("✗ Room non trouvée: " + roomName);
                return false;
            }
            return false;
        } catch (IOException e) {
            System.err.println("Erreur lors de la jointure: " + e.getMessage());
            return false;
        }
    }
    
    public String requestJoinChatroom(String roomName) {
        try {
            System.out.println("Envoi demande d'adhésion pour: " + roomName);
            out.println("REQUEST_JOIN:" + roomName);
            out.flush();
            
            String response = in.readLine();
            System.out.println("Réponse serveur: " + response);
            return response;
        } catch (IOException e) {
            System.err.println("Erreur lors de la demande d'adhésion: " + e.getMessage());
            return null;
        }
    }
    
    public boolean waitForJoinApproval(String roomName) {
        try {
            System.out.println("Attente de l'approbation pour: " + roomName);
            String response = in.readLine();
            if (response != null) {
                if (response.startsWith("REQUEST:ACCEPTED:")) {
                    String roomIdStr = response.substring(17);
                    try {
                        chatroomId = Integer.parseInt(roomIdStr);
                        System.out.println("✓ Demande acceptée! Room ID: " + chatroomId);
                        return true;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                } else if (response.startsWith("REQUEST:REJECTED:")) {
                    System.out.println("✗ Demande refusée");
                    return false;
                }
            }
            return false;
        } catch (IOException e) {
            System.err.println("Erreur lors de l'attente: " + e.getMessage());
            return false;
        }
    }
    
    public String[] getChatrooms() {
        try {
            out.println("LIST_ROOMS");
            String response = in.readLine();
            
            if (response != null && response.startsWith("ROOMS:")) {
                String roomsStr = response.substring(6);
                if (roomsStr.isEmpty()) {
                    return new String[0];
                }
                return roomsStr.split(";");
            }
            return new String[0];
        } catch (IOException e) {
            return new String[0];
        }
    }
    
    public String[] getMyChatrooms() {
        try {
            System.out.println("Demande des rooms de l'utilisateur...");
            out.println("LIST_MY_ROOMS");
            out.flush();
            String response = in.readLine();
            System.out.println("Réponse MY_ROOMS: " + response);
            
            if (response != null && response.startsWith("MY_ROOMS:")) {
                String roomsStr = response.substring(9);
                if (roomsStr.isEmpty()) {
                    return new String[0];
                }
                return roomsStr.split(";");
            }
            return new String[0];
        } catch (IOException e) {
            System.err.println("Erreur lors de la récupération des rooms: " + e.getMessage());
            return new String[0];
        }
    }
    
    public String[] getPendingRequests() {
        try {
            out.println("GET_PENDING_REQUESTS");
            out.flush();
            String response = in.readLine();
            
            if (response != null && response.startsWith("REQUESTS:")) {
                String requestsStr = response.substring(9);
                if (requestsStr.isEmpty()) {
                    return new String[0];
                }
                return requestsStr.split(";");
            }
            return new String[0];
        } catch (IOException e) {
            System.err.println("Erreur lors de la récupération des demandes: " + e.getMessage());
            return new String[0];
        }
    }
    
    public boolean acceptRequest(int requestId, int roomId) {
        try {
            out.println("ACCEPT_REQUEST:" + requestId + ":" + roomId);
            out.flush();
            String response = in.readLine();
            return response != null && response.startsWith("REQUEST:ACCEPTED:");
        } catch (IOException e) {
            System.err.println("Erreur lors de l'acceptation: " + e.getMessage());
            return false;
        }
    }
    
    public boolean rejectRequest(int requestId, int roomId) {
        try {
            out.println("REJECT_REQUEST:" + requestId + ":" + roomId);
            out.flush();
            String response = in.readLine();
            return response != null && response.startsWith("REQUEST:REJECTED");
        } catch (IOException e) {
            System.err.println("Erreur lors du refus: " + e.getMessage());
            return false;
        }
    }
    
    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }
    
    public String readMessage() throws IOException {
        if (in != null) {
            try {
                String line = in.readLine();
                if (line != null) {
                    String preview = line.length() > 100 ? line.substring(0, 100) + "..." : line;
                    System.out.println("Message reçu du serveur: " + preview);
                }
                return line;
            } catch (java.net.SocketTimeoutException e) {
                System.out.println("Timeout de lecture (attente de message)...");
                return null;
            }
        }
        return null;
    }
    
    public String getUsername() {
        return username;
    }
    
    public int getChatroomId() {
        return chatroomId;
    }
    
    public BufferedReader getReader() {
        return in;
    }
    
    /**
     * Demande si l'utilisateur est créateur ou admin (réponse asynchrone via callback)
     */
    public void requestCheckIfCreator(java.util.function.Consumer<CreatorStatus> callback) {
        synchronized (isCreatorCallbackLock) {
            this.isCreatorCallback = callback;
        }
        try {
            out.println("CHECK_IS_CREATOR");
            out.flush();
        } catch (Exception e) {
            System.err.println("Erreur lors de la demande de vérification: " + e.getMessage());
            synchronized (isCreatorCallbackLock) {
                this.isCreatorCallback = null;
            }
            callback.accept(new CreatorStatus(false, false));
        }
    }
    
    /**
     * Appelé par le listener thread quand la réponse IS_CREATOR arrive
     * Format: IS_CREATOR:true/false:true/false (isCreator:isAdmin)
     */
    public void handleIsCreatorResponse(String response) {
        synchronized (isCreatorCallbackLock) {
            if (isCreatorCallback != null) {
                boolean isCreator = false;
                boolean isAdmin = false;
                if (response != null && response.startsWith("IS_CREATOR:")) {
                    String[] parts = response.substring(11).split(":");
                    if (parts.length >= 1) {
                        isCreator = "true".equals(parts[0]);
                    }
                    if (parts.length >= 2) {
                        isAdmin = "true".equals(parts[1]);
                    }
                }
                isCreatorCallback.accept(new CreatorStatus(isCreator, isAdmin));
                isCreatorCallback = null;
            }
        }
    }
    
    /**
     * Demande la liste des membres (la réponse sera gérée par le listener via handleMembersResponse)
     */
    public void requestChatroomMembers(java.util.function.Consumer<String[]> callback) {
        synchronized (membersCallbackLock) {
            this.membersCallback = callback;
            System.out.println("Callback configuré pour récupérer les membres");
        }
        try {
            System.out.println("Envoi commande: GET_MEMBERS");
            out.println("GET_MEMBERS");
            out.flush();
        } catch (Exception e) {
            System.err.println("Erreur lors de la demande des membres: " + e.getMessage());
            e.printStackTrace();
            synchronized (membersCallbackLock) {
                this.membersCallback = null;
            }
            callback.accept(new String[0]);
        }
    }
    
    /**
     * Appelé par le listener thread quand la réponse MEMBERS arrive
     */
    public void handleMembersResponse(String response) {
        System.out.println("handleMembersResponse appelé avec: " + (response != null ? response.substring(0, Math.min(100, response.length())) : "null"));
        synchronized (membersCallbackLock) {
            if (membersCallback != null) {
                System.out.println("Callback trouvé, traitement de la réponse...");
                if (response != null && response.startsWith("MEMBERS:")) {
                    String membersStr = response.substring(8);
                    String[] members = membersStr.isEmpty() ? new String[0] : membersStr.split(";");
                    System.out.println("Nombre de membres reçus: " + members.length);
                    membersCallback.accept(members);
                } else if (response != null && response.startsWith("ERROR:")) {
                    System.err.println("Erreur lors de la récupération des membres: " + response);
                    membersCallback.accept(new String[0]);
                } else {
                    System.err.println("Réponse inattendue pour MEMBERS: " + response);
                    membersCallback.accept(new String[0]);
                }
                membersCallback = null;
            } else {
                System.err.println("Aucun callback configuré pour handleMembersResponse!");
            }
        }
    }
    
    // Pour les callbacks de suppression de membre
    private java.util.function.Consumer<Boolean> removeMemberCallback = null;
    private final Object removeMemberCallbackLock = new Object();
    
    /**
     * Demande la suppression d'un membre (la réponse sera gérée par le listener)
     */
    public void requestRemoveMember(int memberUserId, java.util.function.Consumer<Boolean> callback) {
        synchronized (removeMemberCallbackLock) {
            this.removeMemberCallback = callback;
        }
        try {
            out.println("REMOVE_MEMBER:" + memberUserId);
            out.flush();
        } catch (Exception e) {
            System.err.println("Erreur lors de la demande de suppression: " + e.getMessage());
            synchronized (removeMemberCallbackLock) {
                this.removeMemberCallback = null;
            }
            callback.accept(false);
        }
    }
    
    /**
     * Appelé par le listener thread quand la réponse MEMBER:REMOVED arrive
     */
    public void handleRemoveMemberResponse(String response) {
        synchronized (removeMemberCallbackLock) {
            if (removeMemberCallback != null) {
                boolean success = response != null && response.startsWith("MEMBER:REMOVED:");
                removeMemberCallback.accept(success);
                removeMemberCallback = null;
            }
        }
    }
    
    /**
     * Demande de promouvoir un membre en admin (la réponse sera gérée par le listener)
     */
    private java.util.function.Consumer<Boolean> promoteToAdminCallback = null;
    private final Object promoteToAdminCallbackLock = new Object();
    
    public void requestPromoteToAdmin(int memberUserId, java.util.function.Consumer<Boolean> callback) {
        synchronized (promoteToAdminCallbackLock) {
            this.promoteToAdminCallback = callback;
        }
        try {
            out.println("PROMOTE_TO_ADMIN:" + memberUserId);
            out.flush();
        } catch (Exception e) {
            System.err.println("Erreur lors de la demande de promotion: " + e.getMessage());
            synchronized (promoteToAdminCallbackLock) {
                this.promoteToAdminCallback = null;
            }
            callback.accept(false);
        }
    }
    
    /**
     * Appelé par le listener thread quand la réponse ADMIN:PROMOTED arrive
     */
    public void handlePromoteToAdminResponse(String response) {
        synchronized (promoteToAdminCallbackLock) {
            if (promoteToAdminCallback != null) {
                boolean success = response != null && response.startsWith("ADMIN:PROMOTED:");
                promoteToAdminCallback.accept(success);
                promoteToAdminCallback = null;
            }
        }
    }
    
    public void close() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            // ignore
        }
    }
}

