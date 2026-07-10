package Client;


import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.*;

import java.nio.file.Files;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;

/**
 * Client Swing pour le chat.
 * Démarrer plusieurs instances pour simuler plusieurs utilisateurs.
 */
public class ChatClient {


    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    // Les variables socket, in, out sont maintenant dans ServerConnection

    private JFrame frame;
    private JPanel usersPanel;
    private JPanel messagesPanel;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private String username;
    private final Set<String> users = new HashSet<>();
    private final DefaultListModel<String> usersModel = new DefaultListModel<>();
    
    // Pour la gestion des membres
    private JPanel membersPanel;
    private DefaultListModel<String> membersModel = new DefaultListModel<>();
    private java.util.List<Integer> memberIds = new java.util.ArrayList<>();
    private java.util.List<String> memberRoles = new java.util.ArrayList<>(); // Pour stocker les rôles
    private JList<String> membersList;
    private boolean isCreator = false;
    private boolean isAdmin = false;
    private JTabbedPane tabbedPane;
    
    // Enregistrement vocal
    private JButton voiceButton;
    private boolean isRecording = false;
    private TargetDataLine audioLine;
    private ByteArrayOutputStream audioBuffer;

    private ServerConnection serverConnection;
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new ChatClient().start();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Erreur : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }
    
    private void start() {
        // Étape 1: Authentification
        AuthDialog authDialog = new AuthDialog(null);
        authDialog.setVisible(true);
        
        if (!authDialog.isAuthenticated()) {
            System.exit(0);
            return;
        }
        
        // Étape 2: Connexion au serveur
        serverConnection = new ServerConnection();
        if (!serverConnection.connect(HOST, PORT)) {
            JOptionPane.showMessageDialog(null, "Impossible de se connecter au serveur", "Erreur", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
            return;
        }
        
        // Étape 3: Authentification au serveur
        boolean authSuccess = serverConnection.authenticate(
            authDialog.getUsername(),
            authDialog.getPassword(),
            authDialog.isSignUp(),
            authDialog.getEmail()
        );
        
        if (!authSuccess) {
            JOptionPane.showMessageDialog(null, 
                "Échec de l'authentification.\n\n" +
                "Vérifiez:\n" +
                "- Que vous utilisez le bon nom d'utilisateur OU email\n" +
                "- Que le mot de passe est correct\n" +
                "- Que le compte existe dans la base de données\n\n" +
                "Si vous venez de créer un compte, assurez-vous que la création a réussi.",
                "Erreur d'authentification", 
                JOptionPane.ERROR_MESSAGE);
            serverConnection.close();
            System.exit(0);
            return;
        }
        
        // Étape 4: Choix de chatroom
        ChatroomDialog chatroomDialog = new ChatroomDialog(null, serverConnection);
        
        // Récupérer les chatrooms de l'utilisateur (créées + membres)
        String[] myRooms = serverConnection.getMyChatrooms();
        java.util.List<ChatroomDialog.RoomInfo> roomList = new java.util.ArrayList<>();
        for (String room : myRooms) {
            if (!room.isEmpty()) {
                String[] parts = room.split(":");
                if (parts.length >= 3) {
                    try {
                        int roomId = Integer.parseInt(parts[0]);
                        String roomName = parts[1];
                        String role = parts[2]; // "creator" ou "member"
                        roomList.add(new ChatroomDialog.RoomInfo(roomId, roomName, role));
                    } catch (NumberFormatException e) {
                        System.err.println("Erreur parsing room: " + room);
                    }
                }
            }
        }
        chatroomDialog.updateMyChatroomList(roomList);
        
        chatroomDialog.setVisible(true);
        
        if (!chatroomDialog.isConfirmed()) {
            serverConnection.close();
            System.exit(0);
            return;
        }
        
        // Étape 5: Créer, se connecter ou rejoindre directement
        boolean roomSuccess = false;
        if (chatroomDialog.getSelectedAction().equals("CREATE")) {
            roomSuccess = serverConnection.createChatroom(
                chatroomDialog.getChatroomName(),
                chatroomDialog.getChatroomDescription()
            );
        } else if (chatroomDialog.getSelectedAction().equals("CONNECT")) {
            // Se connecter à une room existante (depuis "Mes Rooms")
            int roomId = chatroomDialog.getSelectedChatroomId();
            roomSuccess = serverConnection.joinChatroom(roomId);
            if (!roomSuccess) {
                JOptionPane.showMessageDialog(null, "Impossible de se connecter à la chatroom", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } else if (chatroomDialog.getSelectedAction().equals("JOIN_DIRECT")) {
            // Rejoindre directement par nom (sans demande)
            String roomName = chatroomDialog.getChatroomName();
            if (roomName != null && !roomName.isEmpty()) {
                roomSuccess = serverConnection.joinChatroomByName(roomName);
                if (!roomSuccess) {
                    JOptionPane.showMessageDialog(null, 
                        "Impossible de rejoindre la chatroom.\n" +
                        "Vérifiez que le nom est correct : " + roomName,
                        "Erreur", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } else {
                roomSuccess = false;
            }
        }
        
        if (!roomSuccess) {
            if (chatroomDialog.getSelectedAction().equals("CREATE")) {
                JOptionPane.showMessageDialog(null, "Échec de la création de la chatroom", "Erreur", JOptionPane.ERROR_MESSAGE);
                serverConnection.close();
                System.exit(0);
                return;
            } else {
                // CONNECT ou JOIN_DIRECT a échoué
                serverConnection.close();
                System.exit(0);
                return;
            }
        }
        
        // Étape 6: Démarrer l'interface de chat (seulement si on est connecté à une room)
        username = serverConnection.getUsername();
        try {
            startUi();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erreur lors du démarrage : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void startUi() throws IOException {
        // Plus besoin de askUsername() et connect() car c'est déjà fait

        frame = new JFrame("Chat - " + username);
        frame.setSize(800, 700);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // En-tête style WhatsApp - Vert WhatsApp (#075E54)
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Couleur WhatsApp
                g2.setColor(new Color(7, 94, 84)); // #075E54
                g2.fillRect(0, 0, getWidth(), getHeight());
                
                g2.dispose();
            }
        };
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        header.setPreferredSize(new Dimension(0, 60));

        // Partie gauche : Avatar + Nom + Statut
        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftHeader.setOpaque(false);

        // Avatar circulaire
        JPanel avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(200, 200, 200));
                g2.fillOval(0, 0, getWidth(), getHeight());
                // Initiale au centre
                g2.setColor(new Color(100, 100, 100));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
                FontMetrics fm = g2.getFontMetrics();
                String initial = username.length() > 0 ? username.substring(0, 1).toUpperCase() : "?";
                int x = (getWidth() - fm.stringWidth(initial)) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(initial, x, y);
                g2.dispose();
            }
        };
        avatarPanel.setPreferredSize(new Dimension(40, 40));
        avatarPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        avatarPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showUserProfile(username, true);
            }
        });

        // Panel nom + statut
        JPanel nameStatusPanel = new JPanel();
        nameStatusPanel.setLayout(new BoxLayout(nameStatusPanel, BoxLayout.Y_AXIS));
        nameStatusPanel.setOpaque(false);
        
        JLabel title = new JLabel(username, SwingConstants.LEFT);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel status = new JLabel("en ligne", SwingConstants.LEFT);
        status.setForeground(new Color(200, 255, 200));
        status.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        nameStatusPanel.add(title);
        nameStatusPanel.add(status);

        leftHeader.add(avatarPanel);
        leftHeader.add(nameStatusPanel);

        // Partie droite : Icônes (menu et gestion membres)
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightHeader.setOpaque(false);
        
        // Icône menu - dessinée manuellement
        JButton menuButton = createMenuIconButton("Menu");
        menuButton.addActionListener(e -> toggleUsersPanel());
        
        // Bouton pour gérer les membres (seulement visible pour le créateur ou admin)
        JButton membersButton = createMembersIconButton("Gérer les membres");
        membersButton.addActionListener(e -> showMembersPanel());
        membersButton.setVisible(false); // Masqué par défaut, sera affiché si créateur ou admin

        rightHeader.add(membersButton);
        rightHeader.add(menuButton);

        header.add(leftHeader, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);
        frame.add(header, BorderLayout.NORTH);

        // Panneau des utilisateurs ultra-moderne (avec onglets pour Contacts et Membres)
        usersPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(252, 252, 255));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        usersPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(230, 232, 240)));
        usersPanel.setPreferredSize(new Dimension(250, 0));

        // Panel avec onglets
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Onglet Contacts
        JPanel contactsPanel = new JPanel(new BorderLayout());
        contactsPanel.setOpaque(false);
        
        JLabel usersTitle = new JLabel("Contacts", SwingConstants.LEFT);
        usersTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        usersTitle.setForeground(new Color(0, 0, 0));
        usersTitle.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));
        contactsPanel.add(usersTitle, BorderLayout.NORTH);

        // Liste des utilisateurs style WhatsApp avec avatars
        JList<String> usersList = new JList<String>(usersModel) {
            @Override
            public ListCellRenderer<? super String> getCellRenderer() {
                return new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                 boolean isSelected, boolean cellHasFocus) {
                        JPanel cell = new JPanel(new BorderLayout(10, 0));
                        cell.setOpaque(true);
                        cell.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                        
                        if (isSelected) {
                            cell.setBackground(new Color(220, 248, 198));
                        } else {
                            cell.setBackground(Color.WHITE);
                        }
                        
                        // Avatar circulaire
                        JPanel avatar = new JPanel() {
                            @Override
                            protected void paintComponent(Graphics g) {
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                                g2.setColor(new Color(200, 200, 200));
                                g2.fillOval(0, 0, getWidth(), getHeight());
                                g2.setColor(new Color(100, 100, 100));
                                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                                FontMetrics fm = g2.getFontMetrics();
                                String userName = value.toString();
                                String initial = userName.length() > 0 ? userName.substring(0, 1).toUpperCase() : "?";
                                int x = (getWidth() - fm.stringWidth(initial)) / 2;
                                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                                g2.drawString(initial, x, y);
                                g2.dispose();
                            }
                        };
                        avatar.setPreferredSize(new Dimension(45, 45));
                        avatar.setCursor(new Cursor(Cursor.HAND_CURSOR));
                        String userName = value.toString();
                        avatar.addMouseListener(new MouseAdapter() {
                            @Override
                            public void mouseClicked(MouseEvent e) {
                                showUserProfile(userName, false);
                            }
                        });
                        
                        JLabel nameLabel = new JLabel(value.toString());
                        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                        nameLabel.setForeground(new Color(0, 0, 0));
                        
                        cell.add(avatar, BorderLayout.WEST);
                        cell.add(nameLabel, BorderLayout.CENTER);
                        
                        return cell;
                    }
                };
            }
        };
        usersList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        usersList.setFocusable(false);
        usersList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    String selected = usersList.getSelectedValue();
                    if (selected != null) {
                        showUserProfile(selected, false);
                    }
                }
            }
        });
        JScrollPane usersScroll = new JScrollPane(usersList);
        usersScroll.setBorder(null);
        contactsPanel.add(usersScroll, BorderLayout.CENTER);
        
        tabbedPane.addTab("Contacts", contactsPanel);
        
        // L'onglet Membres sera ajouté seulement si l'utilisateur est créateur
        // Vérifier si l'utilisateur est créateur (de manière asynchrone)
        checkAndSetupCreatorFeatures();
        
        usersPanel.add(tabbedPane, BorderLayout.CENTER);

        usersPanel.setVisible(false);
        frame.add(usersPanel, BorderLayout.WEST);

        // Zone de messages style WhatsApp - Fond #ECE5DD
        messagesPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Fond WhatsApp #ECE5DD
                g2.setColor(new Color(236, 229, 221));
                g2.fillRect(0, 0, getWidth(), getHeight());
                
                // Motif de points subtil style WhatsApp
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
                g2.setColor(new Color(200, 200, 200));
                int dotSize = 1;
                int spacing = 20;
                for (int x = spacing; x < getWidth(); x += spacing) {
                    for (int y = spacing; y < getHeight(); y += spacing) {
                        g2.fillOval(x, y, dotSize, dotSize);
                    }
                }
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                g2.dispose();
            }
        };
        messagesPanel.setLayout(new BoxLayout(messagesPanel, BoxLayout.Y_AXIS));
        messagesPanel.setOpaque(false);

        scrollPane = new JScrollPane(messagesPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Zone de saisie style WhatsApp
        JPanel inputPanel = new JPanel(new BorderLayout(8, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(240, 242, 245)); // Fond gris clair WhatsApp
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        inputPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        
        // Panel gauche avec icônes
        JPanel leftIcons = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        leftIcons.setOpaque(false);
        
        // Bouton emoji - dessiné manuellement
        JButton emojiButton = createEmojiIconButton("Emoji");
        emojiButton.addActionListener(e -> {
            String[] emojis = {"😀", "😂", "😍", "😎", "👍", "❤️", "🎉", "🔥", "💯", "✨"};
            String selected = (String) JOptionPane.showInputDialog(frame, "Choisir un emoji", "Emoji", 
                JOptionPane.PLAIN_MESSAGE, null, emojis, emojis[0]);
            if (selected != null) {
                inputField.setText(inputField.getText() + selected);
            }
        });
        
        // Bouton attach (pièce jointe) - dessiné manuellement
        JButton attachButton = createAttachIconButton("Pièce jointe");
        attachButton.addActionListener(e -> sendImage());
        
        leftIcons.add(emojiButton);
        leftIcons.add(attachButton);
        
        inputField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Fond blanc style WhatsApp
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        inputField.setForeground(new Color(0, 0, 0));
        inputField.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        inputField.setOpaque(false);
        inputField.setPreferredSize(new Dimension(0, 40));
        
        // Panel droit avec microphone/envoyer
        JPanel rightIcons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightIcons.setOpaque(false);
        
        voiceButton = createMicrophoneIconButton("Enregistrer un message vocal");
        voiceButton.addActionListener(e -> startStopVoiceRecording());
        
        // Bouton envoyer (apparaît quand il y a du texte)
        JButton sendButton = createWhatsAppSendButton();
        sendButton.addActionListener(e -> sendTextMessage());
        
        // Afficher microphone ou envoyer selon le contenu
        inputField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateButton(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateButton(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateButton(); }
            private void updateButton() {
                rightIcons.removeAll();
                if (inputField.getText().trim().isEmpty()) {
                    rightIcons.add(voiceButton);
                } else {
                    rightIcons.add(sendButton);
                }
                rightIcons.revalidate();
                rightIcons.repaint();
            }
        });
        rightIcons.add(voiceButton);

        inputPanel.add(leftIcons, BorderLayout.WEST);
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(rightIcons, BorderLayout.EAST);
        frame.add(inputPanel, BorderLayout.SOUTH);

        inputField.addActionListener(e -> sendTextMessage());

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                close();
            }
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        startListening();
    }


    private void startListening() {
        Thread listener = new Thread(() -> {
            try {
                String line;
                while ((line = serverConnection.readMessage()) != null) {
                    final String message = line; // Copier pour usage dans lambda
                    // Gérer les notifications spéciales
                    if (message.startsWith("REQUEST:ACCEPTED:")) {
                        SwingUtilities.invokeLater(() -> {
                                String roomIdStr = message.substring(17);
                            try {
                                int roomId = Integer.parseInt(roomIdStr);
                                int option = JOptionPane.showConfirmDialog(frame,
                                    "Votre demande d'adhésion a été acceptée !\n" +
                                    "Voulez-vous rejoindre la chatroom maintenant ?",
                                    "Demande acceptée",
                                    JOptionPane.YES_NO_OPTION,
                                    JOptionPane.INFORMATION_MESSAGE);
                                if (option == JOptionPane.YES_OPTION) {
                                    // Rejoindre la chatroom
                                    if (serverConnection.joinChatroom(roomId)) {
                                        JOptionPane.showMessageDialog(frame,
                                            "Vous êtes maintenant dans la chatroom !",
                                            "Connecté",
                                            JOptionPane.INFORMATION_MESSAGE);
                                        // Rafraîchir ou redémarrer l'interface
                                        frame.dispose();
                                        try {
                                            // Reconnecter à la room
                                            username = serverConnection.getUsername();
                                            startUi();
                                        } catch (IOException e) {
                                            System.err.println("Erreur lors du redémarrage: " + e.getMessage());
                                        }
                                    }
                                }
                            } catch (NumberFormatException e) {
                                System.err.println("Erreur parsing room ID: " + message.substring(17));
                            }
                        });
                        continue;
                    } else if (message.startsWith("REQUEST:REJECTED")) {
                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(frame,
                                "Votre demande d'adhésion a été refusée.",
                                "Demande refusée",
                                JOptionPane.WARNING_MESSAGE);
                        });
                        continue;
                    } else if (message.startsWith("JOIN_REQUEST:")) {
                        // Notification dans le chat pour le créateur avec boutons d'action
                        SwingUtilities.invokeLater(() -> {
                            String[] parts = message.substring(13).split(":");
                            if (parts.length >= 4) {
                                try {
                                    int requestId = Integer.parseInt(parts[0]);
                                    int requesterUserId = Integer.parseInt(parts[1]);
                                    String requesterUsername = parts[2];
                                    String chatroomName = parts[3];
                                    
                                    // Afficher dans le chat avec boutons
                                    appendJoinRequestMessage(requestId, requesterUserId, requesterUsername, chatroomName);
                                } catch (NumberFormatException e) {
                                    System.err.println("Erreur parsing JOIN_REQUEST: " + message);
                                }
                            }
                        });
                        continue;
                    } else if (message.startsWith("NOTIFICATION:NEW_JOIN_REQUEST:")) {
                        // Notification générale pour le créateur (pas dans la room)
                        SwingUtilities.invokeLater(() -> {
                            String[] parts = message.substring(31).split(":");
                            if (parts.length >= 3) {
                                String requesterUsername = parts[1];
                                String chatroomName = parts[2];
                                JOptionPane.showMessageDialog(frame,
                                    "Nouvelle demande d'adhésion de " + requesterUsername + "\n" +
                                    "pour la chatroom : " + chatroomName + "\n\n" +
                                    "Rejoignez la room pour gérer la demande directement dans le chat.",
                                    "Nouvelle demande d'adhésion",
                                    JOptionPane.INFORMATION_MESSAGE);
                            }
                        });
                        continue;
                    } else if (message.startsWith("HISTORY:")) {
                        // Message historique
                        if (message.equals("HISTORY:END")) {
                            // Fin de l'historique
                            System.out.println("✓ Historique chargé complètement");
                            continue;
                        }
                        
                        // Extraire le message historique (sans le préfixe HISTORY:)
                        String historyMessage = message.substring(8); // "HISTORY:".length() = 8
                        
                        // Déterminer si le message est de l'utilisateur actuel
                        boolean isFromMe = false;
                        // Format: "username : content" ou "username : [IMG]..." ou "username : [AUD]..."
                        int colonIndex = historyMessage.indexOf(" : ");
                        if (colonIndex > 0) {
                            String messageSender = historyMessage.substring(0, colonIndex).trim();
                            String messageContent = historyMessage.substring(colonIndex + 3).trim();
                            
                            // Comparer avec le nom d'utilisateur actuel
                            isFromMe = messageSender.equals(username);
                            
                            // Pour les messages image/audio, vérifier aussi le username dans le contenu
                            // Format: [IMG]username|fileName|base64 ou [AUD]username|fileName|base64
                            if (!isFromMe && (messageContent.startsWith("[IMG]") || messageContent.startsWith("[AUD]"))) {
                                String prefix = messageContent.startsWith("[IMG]") ? "[IMG]" : "[AUD]";
                                String data = messageContent.substring(prefix.length());
                                String[] parts = data.split("\\|", 3);
                                if (parts.length >= 1) {
                                    String contentSender = parts[0].trim();
                                    isFromMe = contentSender.equals(username);
                                }
                            }
                        }
                        
                        // Afficher le message historique avec le bon alignement
                        appendMessage(historyMessage, isFromMe);
                        continue;
                    } else if (message.startsWith("IS_CREATOR:")) {
                        // Réponse à une demande de vérification si créateur
                        serverConnection.handleIsCreatorResponse(message);
                        continue;
                    } else if (message.startsWith("MEMBERS:")) {
                        // Réponse à une demande de liste des membres
                        serverConnection.handleMembersResponse(message);
                        continue;
                    } else if (message.startsWith("ADMIN:PROMOTED:")) {
                        // Réponse à une demande de promotion en admin
                        serverConnection.handlePromoteToAdminResponse(message);
                        continue;
                    } else if (message.startsWith("MEMBER:REMOVED:")) {
                        String data = message.substring(15);
                        try {
                            int value = Integer.parseInt(data);
                            int currentRoomId = serverConnection.getChatroomId();
                            
                            // Si la valeur correspond au chatroomId actuel, c'est une notification
                            // Sinon, c'est probablement une réponse à notre demande de suppression (memberUserId)
                            if (value == currentRoomId) {
                                // Notification : nous avons été supprimés de cette room
                                SwingUtilities.invokeLater(() -> {
                                    JOptionPane.showMessageDialog(frame,
                                        "Vous avez été supprimé de cette chatroom par le créateur.",
                                        "Suppression",
                                        JOptionPane.WARNING_MESSAGE);
                                    frame.dispose();
                                    System.exit(0);
                                });
                            } else {
                                // Réponse à notre demande de suppression (memberUserId)
                                serverConnection.handleRemoveMemberResponse(message);
                            }
                        } catch (NumberFormatException e) {
                            System.err.println("Erreur parsing MEMBER:REMOVED: " + data);
                            // Essayer quand même de traiter comme réponse
                            serverConnection.handleRemoveMemberResponse(message);
                        }
                        continue;
                    }
                    
                    // Message normal
                    appendMessage(message, false);
                }
            } catch (IOException e) {
                appendSystemMessage("Connexion perdue : " + e.getMessage());
            } finally {
                close();
            }
        }, "chat-listener");
        listener.setDaemon(true);
        listener.start();
    }

    private void sendTextMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        String formatted = username + " : " + text;
        serverConnection.sendMessage(formatted);
        appendMessage(formatted, true);
        inputField.setText("");
    }

    private void appendMessage(String message, boolean fromMe) {
        SwingUtilities.invokeLater(() -> {
            // Mettre à jour la liste des utilisateurs à partir du message
            String content = message;
              // Supprimer le préfixe d'adresse IP si présent (format: [127.0.0.1:xxxxx] username : message)
              if (content.startsWith("[")) {// préfixe adresse venant du serveur
                int idxBracket = content.indexOf("]");
                if (idxBracket >= 0 && idxBracket + 1 < content.length()) {
                    content = content.substring(idxBracket + 1).trim();
                }
            }

            // Vérifier d'abord si c'est un message spécial [IMG] ou [AUD]
            // Ils peuvent être envoyés directement (fromMe) ou avec préfixe "username : " (reçu du serveur)
            String messageContent = content;
            int idxColon = content.indexOf(" : ");
            if (idxColon > 0) {
                // Le message a un préfixe "username : ", extraire le contenu après
                messageContent = content.substring(idxColon + 3).trim();
            }
            
            // Messages spéciaux : image / audio
            if (messageContent.startsWith("[IMG]")) {
                // Si le message était préfixé, utiliser messageContent directement
                // Sinon, utiliser content (message envoyé directement)
                handleImageMessage(messageContent, fromMe);
                // Ajouter l'utilisateur si ce n'est pas notre message
                if (!fromMe && idxColon > 0) {
                    String namePart = content.substring(0, idxColon).trim();
                    if (!namePart.isEmpty() && !namePart.equals(username)) {
                        addUser(namePart);
                    }
                }
                return;
            } else if (messageContent.startsWith("[AUD]")) {
                // Si le message était préfixé, utiliser messageContent directement
                // Sinon, utiliser content (message envoyé directement)
                handleAudioMessage(messageContent, fromMe);
                // Ajouter l'utilisateur si ce n'est pas notre message
                if (!fromMe && idxColon > 0) {
                    String namePart = content.substring(0, idxColon).trim();
                    if (!namePart.isEmpty() && !namePart.equals(username)) {
                        addUser(namePart);
                    }
                }
                return;
            }
            
            // Extraire le nom et le texte du message (messages texte normaux)
            String displayText = content;
            if (idxColon > 0) {
                String namePart = content.substring(0, idxColon).trim();
                // Extraire juste le texte du message (sans le nom)
                displayText = content.substring(idxColon + 3).trim();
                
                // Si c'est notre message (fromMe = true) ou si le nom correspond à notre username,
                // s'assurer que displayText ne contient pas le nom
                if (fromMe || namePart.equals(username)) {
                    // Vérifier si displayText contient encore le nom au début (au cas où)
                    if (displayText.startsWith(namePart + " : ")) {
                        displayText = displayText.substring(namePart.length() + 3).trim();
                    } else if (displayText.startsWith(namePart + ":")) {
                        displayText = displayText.substring(namePart.length() + 1).trim();
                    }
                } else {
                    // Ajouter l'utilisateur à la liste seulement si ce n'est pas notre message
                    if (!namePart.isEmpty()) {
                        addUser(namePart);
                    }
                }
            } else {
                // Si pas de format "username : message", vérifier si le contenu commence par notre nom
                if (fromMe && content.startsWith(username + " : ")) {
                    displayText = content.substring(username.length() + 3).trim();
                } else if (fromMe && content.startsWith(username + ":")) {
                    displayText = content.substring(username.length() + 1).trim();
                } else {
                    displayText = content;
                }
            }


            JPanel wrapper = new JPanel(new FlowLayout(fromMe ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
            wrapper.setOpaque(false);
            wrapper.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

            // Bulle style WhatsApp avec queue
            RoundedPanel bubble = new RoundedPanel(8);
            bubble.setLayout(new BorderLayout());
            bubble.setHasTail(true, fromMe);

            // Calculer la taille optimale selon la longueur du message
            int textLength = displayText.length();
            
            // Utiliser JLabel pour les petits messages (plus compact), JTextArea pour les longs
            Component textComponent;
            if (textLength < 50 && !displayText.contains("\n")) {
                // Petit message : utiliser JLabel
                JLabel label = new JLabel(displayText);
                label.setFont(label.getFont().deriveFont(14f));
                textComponent = label;
            } else {
                // Long message : utiliser JTextArea avec wrap
                JTextArea textArea = new JTextArea(displayText);
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);
                textArea.setOpaque(false);
                textArea.setFont(textArea.getFont().deriveFont(14f));
                textComponent = textArea;
            }
            
            // Largeur adaptative : plus petite pour les petits messages
            int maxWidth;
            if (textLength < 10) {
                maxWidth = Math.max(50, textLength * 6 + 20); // Très petit message
            } else if (textLength < 30) {
                maxWidth = Math.max(80, textLength * 6 + 30); // Petit message
            } else {
                maxWidth = Math.min(300, Math.max(120, textLength * 7 + 40)); // Message moyen/grand
            }
            
            // Padding très réduit pour les petits messages
            int padding;
            if (textLength < 10) {
                padding = 8; // Très petit padding
            } else if (textLength < 20) {
                padding = 10; // Petit padding
            } else if (textLength < 50) {
                padding = 12; // Padding moyen
            } else {
                padding = 14; // Padding normal
            }
            
            bubble.setBorder(BorderFactory.createEmptyBorder(padding, padding + 4, padding, padding + 4));
            bubble.add(textComponent, BorderLayout.CENTER);
            
            // Ne pas forcer une taille trop grande pour les petits messages
            if (textComponent instanceof JTextArea) {
                int lines = (int) Math.ceil((double) textLength / 40);
                ((JTextArea) textComponent).setPreferredSize(new Dimension(maxWidth, lines * 20 + 5));
            } else {
                ((JLabel) textComponent).setPreferredSize(new Dimension(maxWidth, 22));
            }
            
            // S'assurer que la bulle ne prend que l'espace nécessaire
            bubble.setMaximumSize(new Dimension(maxWidth + padding * 2 + 8, Integer.MAX_VALUE));

            if (fromMe) {
                // Vert WhatsApp pour mes messages (#DCF8C6)
                bubble.setBackground(new Color(220, 248, 198));
                if (textComponent instanceof JLabel) {
                    ((JLabel) textComponent).setForeground(new Color(0, 0, 0));
                } else if (textComponent instanceof JTextArea) {
                    ((JTextArea) textComponent).setForeground(new Color(0, 0, 0));
                }
            } else {
                // Blanc pour les messages reçus style WhatsApp
                bubble.setBackground(new Color(255, 255, 255));
                if (textComponent instanceof JLabel) {
                    ((JLabel) textComponent).setForeground(new Color(0, 0, 0));
                } else if (textComponent instanceof JTextArea) {
                    ((JTextArea) textComponent).setForeground(new Color(0, 0, 0));
                }
            }
            wrapper.add(bubble);

            messagesPanel.add(wrapper);
            messagesPanel.revalidate();

            SwingUtilities.invokeLater(() ->
                    scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum()));
        });
    }

    /**
     * Affiche une demande d'adhésion dans le chat avec des boutons pour accepter/refuser
     */
    private void appendJoinRequestMessage(int requestId, int requesterUserId, String requesterUsername, String chatroomName) {
        SwingUtilities.invokeLater(() -> {
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            wrapper.setOpaque(false);
            wrapper.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            
            RoundedPanel bubble = new RoundedPanel(18);
            bubble.setLayout(new BorderLayout(12, 8));
            bubble.setBackground(new Color(255, 243, 224)); // Couleur orange clair pour les notifications
            bubble.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));
            
            // Message
            JLabel messageLabel = new JLabel("<html><b>" + requesterUsername + "</b> demande à rejoindre cette chatroom</html>");
            messageLabel.setFont(messageLabel.getFont().deriveFont(Font.PLAIN, 14f));
            bubble.add(messageLabel, BorderLayout.NORTH);
            
            // Boutons
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
            buttonPanel.setOpaque(false);
            
            JButton acceptButton = new JButton("✓ Accepter") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(76, 175, 80));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            acceptButton.setForeground(Color.WHITE);
            acceptButton.setFont(acceptButton.getFont().deriveFont(Font.BOLD, 12f));
            acceptButton.setFocusPainted(false);
            acceptButton.setBorderPainted(false);
            acceptButton.setContentAreaFilled(false);
            acceptButton.setPreferredSize(new Dimension(100, 30));
            acceptButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            acceptButton.addActionListener(e -> {
                // Récupérer le roomId depuis serverConnection
                int roomId = serverConnection.getChatroomId();
                if (roomId != -1 && serverConnection.acceptRequest(requestId, roomId)) {
                    appendSystemMessage("✓ Demande de " + requesterUsername + " acceptée !");
                    // Retirer le message de demande
                    wrapper.setVisible(false);
                    messagesPanel.remove(wrapper);
                    messagesPanel.revalidate();
                    messagesPanel.repaint();
                } else {
                    JOptionPane.showMessageDialog(frame, "Erreur lors de l'acceptation", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            JButton rejectButton = new JButton("✗ Refuser") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(244, 67, 54));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            rejectButton.setForeground(Color.WHITE);
            rejectButton.setFont(rejectButton.getFont().deriveFont(Font.BOLD, 12f));
            rejectButton.setFocusPainted(false);
            rejectButton.setBorderPainted(false);
            rejectButton.setContentAreaFilled(false);
            rejectButton.setPreferredSize(new Dimension(100, 30));
            rejectButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            rejectButton.addActionListener(e -> {
                int roomId = serverConnection.getChatroomId();
                if (roomId != -1 && serverConnection.rejectRequest(requestId, roomId)) {
                    appendSystemMessage("✗ Demande de " + requesterUsername + " refusée.");
                    // Retirer le message de demande
                    wrapper.setVisible(false);
                    messagesPanel.remove(wrapper);
                    messagesPanel.revalidate();
                    messagesPanel.repaint();
                } else {
                    JOptionPane.showMessageDialog(frame, "Erreur lors du refus", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            buttonPanel.add(acceptButton);
            buttonPanel.add(rejectButton);
            bubble.add(buttonPanel, BorderLayout.CENTER);
            
            wrapper.add(bubble);
            messagesPanel.add(wrapper);
            messagesPanel.revalidate();
            
            SwingUtilities.invokeLater(() ->
                    scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum()));
        });
    }
    
    private void appendSystemMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            wrapper.setOpaque(false);
            JLabel label = new JLabel(message);
            label.setFont(label.getFont().deriveFont(Font.ITALIC, 11f));
            label.setForeground(new Color(120, 120, 120));
            wrapper.add(label);
            wrapper.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

            messagesPanel.add(wrapper);
            messagesPanel.revalidate();

            SwingUtilities.invokeLater(() ->
                    scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum()));
        });
    }

    private void handleImageMessage(String content, boolean fromMe) {
        // format attendu : [IMG]username|fileName|base64
        String data = content.substring("[IMG]".length());
        String[] parts = data.split("\\|", 3);
        if (parts.length < 3) {
            System.err.println("Erreur: Format de message image invalide (pas assez de parties)");
            return;
        }
        String sender = parts[0].trim();
        String base64 = parts[2];

        addUser(sender);

        try {
            // Nettoyer le Base64 (supprimer tous les espaces et sauts de ligne)
            base64 = base64.replaceAll("\\s+", "");
            
            // Vérifier que le Base64 n'est pas vide
            if (base64.isEmpty()) {
                System.err.println("Erreur: Base64 vide pour l'image de " + sender);
                appendSystemMessage("Erreur: Impossible de charger l'image de " + sender);
                return;
            }
            
            byte[] bytes = Base64.getDecoder().decode(base64);
            
            // Vérifier la taille des données décodées
            if (bytes.length > 10 * 1024 * 1024) {
                System.err.println("Erreur: Image trop volumineuse (" + bytes.length + " bytes)");
                appendSystemMessage("Erreur: Image trop volumineuse de " + sender);
                return;
            }
            
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img == null) {
                System.err.println("Erreur: Impossible de décoder l'image de " + sender);
                appendSystemMessage("Erreur: Format d'image non supporté de " + sender);
                return;
            }

            int maxWidth = 180;
            int width = img.getWidth();
            int height = img.getHeight();
            if (width > maxWidth) {
                float ratio = (float) maxWidth / width;
                width = maxWidth;
                height = (int) (height * ratio);
                Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = img.createGraphics();
                g2.drawImage(scaled, 0, 0, null);
                g2.dispose();
            }

            BufferedImage finalImg = img;
            int finalWidth = width;
            int finalHeight = height;
            SwingUtilities.invokeLater(() -> {
                JPanel wrapper = new JPanel(new FlowLayout(fromMe || sender.equals(username) ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
                wrapper.setOpaque(false);
                wrapper.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

                RoundedPanel bubble = new RoundedPanel(18);
                bubble.setLayout(new BorderLayout(6, 6));
                // Padding adaptatif selon la taille de l'image
                int padding = finalWidth < 100 ? 10 : (finalWidth < 150 ? 12 : 14);
                bubble.setBorder(BorderFactory.createEmptyBorder(padding, padding + 4, padding, padding + 4));

                // Ne pas afficher le nom si c'est l'utilisateur actuel
                boolean isCurrentUser = fromMe || sender.equals(username);
                if (!isCurrentUser) {
                    JLabel nameLabel = new JLabel(sender + " a envoyé une image");
                    nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN, 11f));
                    bubble.add(nameLabel, BorderLayout.NORTH);
                }

                JLabel imageLabel = new JLabel(new ImageIcon(finalImg));
                imageLabel.setBorder(BorderFactory.createEmptyBorder(isCurrentUser ? 0 : 2, 0, 0, 0));

                bubble.add(imageLabel, BorderLayout.CENTER);
                // Ajuster la hauteur selon si on affiche le nom ou non
                int nameLabelHeight = isCurrentUser ? 0 : 18;
                bubble.setPreferredSize(new Dimension(finalWidth + padding * 2 + 4, finalHeight + padding * 2 + nameLabelHeight));

                if (fromMe || sender.equals(username)) {
                    bubble.setBackground(new Color(102, 126, 234));
                } else {
                    bubble.setBackground(new Color(255, 255, 255));
                }
                wrapper.add(bubble);

                messagesPanel.add(wrapper);
                messagesPanel.revalidate();
                SwingUtilities.invokeLater(() ->
                        scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum()));
            });
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur de décodage Base64 pour l'image de " + sender + ": " + e.getMessage());
            appendSystemMessage("Erreur: Impossible de décoder l'image de " + sender);
        } catch (IOException e) {
            System.err.println("Erreur de lecture de l'image de " + sender + ": " + e.getMessage());
            appendSystemMessage("Erreur: Impossible de lire l'image de " + sender);
        } catch (OutOfMemoryError e) {
            System.err.println("Erreur mémoire lors du décodage de l'image de " + sender);
            appendSystemMessage("Erreur: Image trop volumineuse de " + sender);
        } catch (Exception e) {
            System.err.println("Erreur inattendue lors du traitement de l'image de " + sender + ": " + e.getMessage());
            e.printStackTrace();
            appendSystemMessage("Erreur: Impossible d'afficher l'image de " + sender);
        }
    }

    private void handleAudioMessage(String content, boolean fromMe) {
        // format attendu : [AUD]username|fileName|base64
        String data = content.substring("[AUD]".length());
        String[] parts = data.split("\\|", 3);
        if (parts.length < 3) {
            System.err.println("Erreur: Format de message audio invalide (pas assez de parties)");
            return;
        }
        String sender = parts[0].trim();
        String base64 = parts[2];

        addUser(sender);

        try {
            // Nettoyer le Base64 (supprimer tous les espaces et sauts de ligne)
            base64 = base64.replaceAll("\\s+", "");
            
            // Vérifier que le Base64 n'est pas vide
            if (base64.isEmpty()) {
                System.err.println("Erreur: Base64 vide pour l'audio de " + sender);
                appendSystemMessage("Erreur: Impossible de charger l'audio de " + sender);
                return;
            }
            
            byte[] bytes = Base64.getDecoder().decode(base64);
            
            // Vérifier la taille des données décodées
            if (bytes.length > 15 * 1024 * 1024) {
                System.err.println("Erreur: Fichier audio trop volumineux (" + bytes.length + " bytes)");
                appendSystemMessage("Erreur: Fichier audio trop volumineux de " + sender);
                return;
            }
            File tempFile = Files.createTempFile("audio_", ".wav").toFile();
            tempFile.deleteOnExit();
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(bytes);
                fos.flush();
            }
            
            // Vérifier que le fichier est un WAV valide
            try {
                AudioSystem.getAudioFileFormat(tempFile);
            } catch (UnsupportedAudioFileException e) {
                appendSystemMessage("Erreur : format audio non supporté");
                return;
            }

            File finalAudioFile = tempFile;
            
            SwingUtilities.invokeLater(() -> {
                JPanel wrapper = new JPanel(new FlowLayout(fromMe || sender.equals(username) ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
                wrapper.setOpaque(false);
                wrapper.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

                RoundedPanel bubble = new RoundedPanel(18);
                bubble.setLayout(new BorderLayout(10, 0));
                int padding = 10;
                bubble.setBorder(BorderFactory.createEmptyBorder(padding, padding + 4, padding, padding + 4));
                bubble.setPreferredSize(new Dimension(170, 45));
                bubble.setMaximumSize(new Dimension(190, 50));

                // Icône play/pause moderne
                JButton playButton = new JButton("▶") {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        
                        if (getModel().isPressed()) {
                            g2.setColor(new Color(85, 105, 200));
                        } else if (getModel().isRollover()) {
                            g2.setColor(new Color(118, 75, 162));
                        } else {
                            g2.setColor(new Color(102, 126, 234));
                        }
                        
                        g2.fillOval(0, 0, getWidth(), getHeight());
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };
                playButton.setFont(playButton.getFont().deriveFont(Font.BOLD, 14f));
                playButton.setFocusPainted(false);
                playButton.setBorderPainted(false);
                playButton.setContentAreaFilled(false);
                playButton.setPreferredSize(new Dimension(32, 32));
                playButton.setForeground(Color.WHITE);
                playButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

                // Label pour indiquer que c'est un message vocal
                JLabel voiceLabel = new JLabel("🎤 Message vocal");
                voiceLabel.setFont(voiceLabel.getFont().deriveFont(Font.PLAIN, 12f));
                if (fromMe || sender.equals(username)) {
                    voiceLabel.setForeground(Color.WHITE);
                } else {
                    voiceLabel.setForeground(new Color(70, 80, 100));
                }

                JPanel textPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                textPanel.setOpaque(false);
                textPanel.add(voiceLabel);

                bubble.add(playButton, BorderLayout.WEST);
                bubble.add(textPanel, BorderLayout.CENTER);

                // Lecteur audio intégré
                Clip[] audioClip = {null};
                playButton.addActionListener(e -> {
                    try {
                        if (audioClip[0] != null && audioClip[0].isRunning()) {
                            // Pause
                            audioClip[0].stop();
                            playButton.setText("▶");
                        } else {
                            // Play
                            if (audioClip[0] != null) {
                                audioClip[0].close();
                            }
                            AudioInputStream audioStream = AudioSystem.getAudioInputStream(finalAudioFile);
                            audioClip[0] = AudioSystem.getClip();
                            audioClip[0].open(audioStream);
                            audioClip[0].start();
                            playButton.setText("⏸");
                            
                            // Réinitialiser le bouton quand l'audio se termine
                            audioClip[0].addLineListener(event -> {
                                if (event.getType() == LineEvent.Type.STOP) {
                                    SwingUtilities.invokeLater(() -> {
                                        playButton.setText("▶");
                                        audioClip[0].close();
                                        audioClip[0] = null;
                                    });
                                }
                            });
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(frame, 
                            "Impossible de lire l'audio : " + ex.getMessage(), 
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                });

                if (fromMe || sender.equals(username)) {
                    bubble.setBackground(new Color(102, 126, 234));
                } else {
                    bubble.setBackground(new Color(255, 255, 255));
                }
                wrapper.add(bubble);

                messagesPanel.add(wrapper);
                messagesPanel.revalidate();
                SwingUtilities.invokeLater(() ->
                        scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum()));
                
                // Lecture automatique si c'est un message reçu (pas le nôtre)
                if (!fromMe && !sender.equals(username)) {
                    SwingUtilities.invokeLater(() -> {
                        try {
                            Thread.sleep(300); // Petit délai pour que l'interface soit prête
                            playButton.doClick(); // Déclencher la lecture automatique
                        } catch (InterruptedException ignored) {
                        }
                    });
                }
            });

        } catch (IllegalArgumentException e) {
            System.err.println("Erreur de décodage Base64 pour l'audio de " + sender + ": " + e.getMessage());
            appendSystemMessage("Erreur: Impossible de décoder l'audio de " + sender);
        } catch (IOException e) {
            System.err.println("Erreur de lecture de l'audio de " + sender + ": " + e.getMessage());
            appendSystemMessage("Erreur: Impossible de lire l'audio de " + sender);
        } catch (OutOfMemoryError e) {
            System.err.println("Erreur mémoire lors du décodage de l'audio de " + sender);
            appendSystemMessage("Erreur: Fichier audio trop volumineux de " + sender);
        } catch (Exception e) {
            System.err.println("Erreur inattendue lors du traitement de l'audio de " + sender + ": " + e.getMessage());
            e.printStackTrace();
            appendSystemMessage("Erreur: Impossible d'afficher l'audio de " + sender);
        }
    }

    private void sendImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choisir une image");
        int result = chooser.showOpenDialog(frame);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try {
            // Vérifier la taille du fichier (limite: 5MB)
            long fileSize = file.length();
            if (fileSize > 5 * 1024 * 1024) {
                JOptionPane.showMessageDialog(frame, 
                    "Le fichier est trop volumineux. La taille maximum est de 5MB.", 
                    "Fichier trop grand", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            byte[] bytes = Files.readAllBytes(file.toPath());
            // Encoder en Base64 et supprimer tous les sauts de ligne
            String base64 = Base64.getEncoder().encodeToString(bytes);
            base64 = base64.replaceAll("\\s+", ""); // Supprimer tous les espaces et sauts de ligne
            
            String content = "[IMG]" + username + "|" + file.getName() + "|" + base64;
            serverConnection.sendMessage(content);
            // Appeler directement handleImageMessage pour afficher correctement l'image
            handleImageMessage(content, true);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, 
                "Erreur lors de la lecture du fichier : " + e.getMessage(), 
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
        } catch (OutOfMemoryError e) {
            JOptionPane.showMessageDialog(frame, 
                "Le fichier est trop volumineux pour être chargé en mémoire.", 
                "Erreur mémoire", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void startStopVoiceRecording() {
        if (!isRecording) {
            startVoiceRecording();
        } else {
            stopVoiceRecording();
        }
    }

    private void startVoiceRecording() {
        try {
            AudioFormat format = new AudioFormat(16000.0f, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
            
            audioLine = (TargetDataLine) AudioSystem.getLine(info);
            audioLine.open(format);
            audioBuffer = new ByteArrayOutputStream();
            
            isRecording = true;
            voiceButton.repaint();
            voiceButton.setToolTipText("Cliquez pour arrêter l'enregistrement");
            
            audioLine.start();
            
            Thread recordingThread = new Thread(() -> {
                byte[] buffer = new byte[4096];
                while (isRecording && audioLine.isOpen()) {
                    int bytesRead = audioLine.read(buffer, 0, buffer.length);
                    if (bytesRead > 0) {
                        audioBuffer.write(buffer, 0, bytesRead);
                    }
                }
            }, "voice-recording");
            recordingThread.setDaemon(true);
            recordingThread.start();
            
        } catch (LineUnavailableException e) {
            JOptionPane.showMessageDialog(frame, 
                "Impossible d'accéder au microphone : " + e.getMessage(), 
                "Erreur", JOptionPane.ERROR_MESSAGE);
            isRecording = false;
        }
    }

    private void stopVoiceRecording() {
        if (audioLine != null && audioLine.isOpen()) {
            audioLine.stop();
            audioLine.close();
        }
        
        isRecording = false;
        voiceButton.repaint();
        voiceButton.setToolTipText("Appuyez pour enregistrer un message vocal");
        
        if (audioBuffer != null && audioBuffer.size() > 0) {
            byte[] audioData = audioBuffer.toByteArray();
            if (audioData.length > 1000) { // minimum 1KB pour éviter les enregistrements trop courts
                sendVoiceMessage(audioData);
            } else {
                JOptionPane.showMessageDialog(frame, 
                    "Enregistrement trop court", "Information", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        
        audioBuffer = null;
    }

    private void sendVoiceMessage(byte[] audioData) {
        try {
            // Vérifier la taille des données audio (limite: 10MB pour le WAV final)
            if (audioData.length > 10 * 1024 * 1024) {
                JOptionPane.showMessageDialog(frame, 
                    "L'enregistrement est trop long. Limitez-vous à environ 5 minutes.", 
                    "Enregistrement trop long", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Créer un fichier WAV valide avec les en-têtes
            AudioFormat format = new AudioFormat(16000.0f, 16, 1, true, false);
            ByteArrayInputStream bais = new ByteArrayInputStream(audioData);
            AudioInputStream audioInputStream = new AudioInputStream(bais, format, audioData.length / format.getFrameSize());
            
            // Créer un fichier temporaire WAV
            File tempWavFile = File.createTempFile("voice_", ".wav");
            tempWavFile.deleteOnExit();
            
            // Écrire le fichier WAV avec les en-têtes
            AudioSystem.write(audioInputStream, AudioFileFormat.Type.WAVE, tempWavFile);
            
            // Vérifier la taille finale du fichier WAV
            long wavSize = tempWavFile.length();
            if (wavSize > 10 * 1024 * 1024) {
                tempWavFile.delete();
                JOptionPane.showMessageDialog(frame, 
                    "Le fichier audio est trop volumineux. La taille maximum est de 10MB.", 
                    "Fichier trop grand", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Lire le fichier WAV complet (avec en-têtes)
            byte[] wavBytes = Files.readAllBytes(tempWavFile.toPath());
            
            // Encoder en Base64 et supprimer tous les sauts de ligne
            String base64 = Base64.getEncoder().encodeToString(wavBytes);
            base64 = base64.replaceAll("\\s+", ""); // Supprimer tous les espaces et sauts de ligne
            
            String fileName = "message_vocal_" + System.currentTimeMillis() + ".wav";
            String content = "[AUD]" + username + "|" + fileName + "|" + base64;
            serverConnection.sendMessage(content);
            // Appeler directement handleAudioMessage pour afficher correctement l'audio
            handleAudioMessage(content, true);
            
            // Nettoyer
            tempWavFile.delete();
        } catch (OutOfMemoryError e) {
            JOptionPane.showMessageDialog(frame, 
                "L'enregistrement est trop volumineux pour être traité.", 
                "Erreur mémoire", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, 
                "Erreur lors de l'envoi : " + e.getMessage(), 
                "Erreur", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Crée un bouton d'icône d'appel vidéo dessinée manuellement
     */
    private JButton createVideoCallIconButton(String tooltip) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(255, 255, 255, 40));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 20));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
                
                // Dessiner l'icône d'appel vidéo (caméra)
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f));
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                int size = 16;
                
                // Rectangle de la caméra
                g2.drawRoundRect(centerX - size/2, centerY - size/2, size, size - 2, 2, 2);
                // Objectif (cercle)
                g2.drawOval(centerX - size/2 + 2, centerY - size/2 + 2, size - 4, size - 4);
                // Flash (petit carré en haut à droite)
                g2.fillRect(centerX + size/2 - 4, centerY - size/2, 3, 3);
                
                g2.dispose();
            }
        };
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(40, 40));
        button.setToolTipText(tooltip);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    /**
     * Crée un bouton d'icône d'appel dessinée manuellement
     */
    private JButton createCallIconButton(String tooltip) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(255, 255, 255, 40));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 20));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
                
                // Dessiner l'icône de téléphone
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.5f));
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                
                // Forme du téléphone (rectangle arrondi)
                g2.drawRoundRect(centerX - 8, centerY - 10, 10, 16, 3, 3);
                // Antenne (ligne courbe)
                g2.drawArc(centerX - 2, centerY - 14, 4, 6, 0, 180);
                
                g2.dispose();
            }
        };
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(40, 40));
        button.setToolTipText(tooltip);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    /**
     * Crée un bouton d'icône pour gérer les membres (icône utilisateurs)
     */
    private JButton createMembersIconButton(String tooltip) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(255, 255, 255, 40));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 20));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
                
                // Dessiner l'icône de groupe d'utilisateurs (deux cercles superposés)
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f));
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                
                // Premier cercle (utilisateur gauche)
                g2.drawOval(centerX - 8, centerY - 4, 6, 6);
                // Deuxième cercle (utilisateur droite)
                g2.drawOval(centerX + 2, centerY - 4, 6, 6);
                // Ligne de base (représentant les corps)
                g2.drawLine(centerX - 6, centerY + 2, centerX + 8, centerY + 2);
                
                g2.dispose();
            }
        };
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(40, 40));
        button.setToolTipText(tooltip);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    /**
     * Crée un bouton d'icône de menu (trois points verticaux) dessinée manuellement
     */
    private JButton createMenuIconButton(String tooltip) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(255, 255, 255, 40));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 20));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
                
                // Dessiner trois points verticaux
                g2.setColor(Color.WHITE);
                g2.fillOval(getWidth() / 2 - 2, getHeight() / 2 - 6, 4, 4);
                g2.fillOval(getWidth() / 2 - 2, getHeight() / 2 - 1, 4, 4);
                g2.fillOval(getWidth() / 2 - 2, getHeight() / 2 + 4, 4, 4);
                
                g2.dispose();
            }
        };
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(40, 40));
        button.setToolTipText(tooltip);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    /**
     * Crée un bouton d'icône emoji dessinée manuellement
     */
    private JButton createEmojiIconButton(String tooltip) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(0, 0, 0, 10));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(0, 0, 0, 5));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
                
                // Dessiner un visage souriant
                g2.setColor(new Color(100, 100, 100));
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                int radius = 12;
                
                // Visage (cercle)
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
                
                // Yeux
                g2.fillOval(centerX - 6, centerY - 4, 3, 3);
                g2.fillOval(centerX + 3, centerY - 4, 3, 3);
                
                // Sourire (arc)
                g2.drawArc(centerX - 6, centerY - 2, 12, 8, 0, -180);
                
                g2.dispose();
            }
        };
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(40, 40));
        button.setToolTipText(tooltip);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    /**
     * Crée un bouton d'icône attach (trombone) dessinée manuellement
     */
    private JButton createAttachIconButton(String tooltip) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(0, 0, 0, 10));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(0, 0, 0, 5));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
                
                // Dessiner un trombone (pièce jointe)
                g2.setColor(new Color(100, 100, 100));
                g2.setStroke(new BasicStroke(2.5f));
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                
                // Forme du trombone (courbe)
                g2.drawArc(centerX - 8, centerY - 6, 8, 8, 0, 180);
                g2.drawArc(centerX - 2, centerY - 2, 8, 8, 180, 180);
                g2.drawLine(centerX + 6, centerY + 2, centerX + 8, centerY + 4);
                
                g2.dispose();
            }
        };
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(40, 40));
        button.setToolTipText(tooltip);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    /**
     * Crée un bouton d'icône microphone dessinée manuellement
     */
    private JButton createMicrophoneIconButton(String tooltip) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(0, 0, 0, 10));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(0, 0, 0, 5));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
                
                // Dessiner le microphone
                Color micColor = isRecording ? new Color(244, 67, 54) : new Color(100, 100, 100);
                g2.setColor(micColor);
                g2.setStroke(new BasicStroke(2.5f));
                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                
                // Corps du micro (rectangle arrondi)
                g2.fillRoundRect(centerX - 4, centerY - 8, 8, 10, 2, 2);
                // Support du micro
                g2.fillRect(centerX - 2, centerY + 2, 4, 3);
                // Base du micro (ligne)
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawLine(centerX - 6, centerY + 5, centerX + 6, centerY + 5);
                
                g2.dispose();
            }
        };
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(40, 40));
        button.setToolTipText(tooltip);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    /**
     * Crée le bouton envoyer style WhatsApp
     */
    private JButton createWhatsAppSendButton() {
        JButton button = new JButton("➤") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Cercle vert WhatsApp
                g2.setColor(new Color(7, 94, 84));
                g2.fillOval(0, 0, getWidth(), getHeight());
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(40, 40));
        button.setToolTipText("Envoyer");
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    /**
     * Affiche le profil d'un utilisateur
     */
    private void showUserProfile(String userName, boolean isMyProfile) {
        JDialog profileDialog = new JDialog(frame, isMyProfile ? "Mon Profil" : "Profil de " + userName, true);
        profileDialog.setSize(400, 500);
        profileDialog.setLocationRelativeTo(frame);
        profileDialog.setLayout(new BorderLayout());
        
        // Panel principal avec fond blanc
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        
        // En-tête avec avatar grand
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(7, 94, 84));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        headerPanel.setPreferredSize(new Dimension(0, 200));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));
        
        // Avatar grand
        JPanel bigAvatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(200, 200, 200));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(100, 100, 100));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 48));
                FontMetrics fm = g2.getFontMetrics();
                String initial = userName.length() > 0 ? userName.substring(0, 1).toUpperCase() : "?";
                int x = (getWidth() - fm.stringWidth(initial)) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(initial, x, y);
                g2.dispose();
            }
        };
        bigAvatar.setPreferredSize(new Dimension(120, 120));
        bigAvatar.setOpaque(false);
        
        headerPanel.add(bigAvatar, BorderLayout.CENTER);
        
        // Contenu
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));
        contentPanel.setOpaque(false);
        
        // Nom
        JLabel nameLabel = new JLabel(userName, SwingConstants.CENTER);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        nameLabel.setForeground(new Color(0, 0, 0));
        nameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // Statut
        JLabel statusLabel = new JLabel("en ligne", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        statusLabel.setForeground(new Color(100, 100, 100));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        
        // Informations
        JLabel infoLabel = new JLabel("<html><b>À propos</b><br>Membre de la chatroom</html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        infoLabel.setForeground(new Color(0, 0, 0));
        infoLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        contentPanel.add(nameLabel);
        contentPanel.add(statusLabel);
        contentPanel.add(infoLabel);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        profileDialog.add(mainPanel);
        profileDialog.setVisible(true);
    }
    
    
    private void addUser(String userName) {
        if (users.add(userName)) {
            usersModel.addElement(userName);
        }
    }

    private void toggleUsersPanel() {
        boolean visible = !usersPanel.isVisible();
        usersPanel.setVisible(visible);
        frame.revalidate();
        frame.repaint();
    }
    
    /**
     * Vérifie si l'utilisateur est créateur ou admin et configure les fonctionnalités en conséquence
     */
    private void checkAndSetupCreatorFeatures() {
        // Vérifier de manière asynchrone si l'utilisateur est créateur ou admin
        serverConnection.requestCheckIfCreator(status -> {
            SwingUtilities.invokeLater(() -> {
                isCreator = status.isCreator;
                isAdmin = status.isAdmin;
                if (isCreator || isAdmin) {
                    // Créer l'onglet Membres
                    createMembersTab();
                    // Afficher le bouton "Gérer les membres"
                    findAndShowMembersButton((JPanel) frame.getContentPane());
                }
            });
        });
    }
    
    /**
     * Trouve et affiche le bouton "Gérer les membres" dans le header
     */
    private void findAndShowMembersButton(JPanel panel) {
        Component[] components = panel.getComponents();
        for (Component comp : components) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                if (btn.getToolTipText() != null && btn.getToolTipText().equals("Gérer les membres")) {
                    btn.setVisible(true);
                    return;
                }
            } else if (comp instanceof JPanel) {
                findAndShowMembersButton((JPanel) comp);
            } else if (comp instanceof Container) {
                Component[] subComponents = ((Container) comp).getComponents();
                for (Component subComp : subComponents) {
                    if (subComp instanceof JButton) {
                        JButton btn = (JButton) subComp;
                        if (btn.getToolTipText() != null && btn.getToolTipText().equals("Gérer les membres")) {
                            btn.setVisible(true);
                            return;
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Crée l'onglet Membres pour le créateur
     */
    private void createMembersTab() {
        if (membersPanel != null) {
            // L'onglet existe déjà
            return;
        }
        
        // Onglet Membres (pour le créateur)
        membersPanel = new JPanel(new BorderLayout());
        membersPanel.setOpaque(false);
        
        JLabel membersTitle = new JLabel("Membres", SwingConstants.LEFT);
        membersTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        membersTitle.setForeground(new Color(0, 0, 0));
        membersTitle.setBorder(BorderFactory.createEmptyBorder(15, 18, 10, 18));
        membersPanel.add(membersTitle, BorderLayout.NORTH);
        
        membersList = new JList<>(membersModel);
        membersList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        membersList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        membersList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                         boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                if (isSelected) {
                    label.setBackground(new Color(220, 248, 198));
                } else {
                    label.setBackground(Color.WHITE);
                }
                return label;
            }
        });
        
        JScrollPane membersScroll = new JScrollPane(membersList);
        membersScroll.setBorder(null);
        membersPanel.add(membersScroll, BorderLayout.CENTER);
        
        // Boutons d'action (supprimer et promouvoir)
        JPanel membersButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        membersButtonPanel.setOpaque(false);
        
        // Bouton supprimer (visible pour créateur et admin)
        JButton removeMemberButton = new JButton("Supprimer");
        removeMemberButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        removeMemberButton.setForeground(Color.WHITE);
        removeMemberButton.setBackground(new Color(244, 67, 54));
        removeMemberButton.setFocusPainted(false);
        removeMemberButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        removeMemberButton.addActionListener(e -> {
            int selectedIndex = membersList.getSelectedIndex();
            if (selectedIndex == -1 || selectedIndex >= memberIds.size()) {
                JOptionPane.showMessageDialog(frame, 
                    "Veuillez sélectionner un membre à supprimer.", 
                    "Aucune sélection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int memberUserId = memberIds.get(selectedIndex);
            String memberName = membersModel.getElementAt(selectedIndex);
            
            if (memberName.contains("(Créateur)")) {
                JOptionPane.showMessageDialog(frame, 
                    "Impossible de supprimer le créateur.", 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(frame,
                "Supprimer " + memberName.split(" \\(")[0] + " de cette chatroom ?",
                "Confirmer",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                removeMemberButton.setEnabled(false);
                serverConnection.requestRemoveMember(memberUserId, success -> {
                    SwingUtilities.invokeLater(() -> {
                        removeMemberButton.setEnabled(true);
                        if (success) {
                            // Rafraîchir la liste
                            loadMembersList();
                        } else {
                            JOptionPane.showMessageDialog(frame, 
                                "Erreur lors de la suppression.", 
                                "Erreur", 
                                JOptionPane.ERROR_MESSAGE);
                        }
                    });
                });
            }
        });
        
        // Bouton promouvoir en admin (visible seulement pour le créateur)
        JButton promoteButton = new JButton("Promouvoir Admin");
        promoteButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        promoteButton.setForeground(Color.WHITE);
        promoteButton.setBackground(new Color(33, 150, 243));
        promoteButton.setFocusPainted(false);
        promoteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Le bouton sera visible seulement si on est créateur (vérifié après la création)
        // Pour l'instant, on le rend visible et on mettra à jour la visibilité après vérification
        promoteButton.setVisible(true); // Sera ajusté dans checkAndSetupCreatorFeatures
        promoteButton.addActionListener(e -> {
            int selectedIndex = membersList.getSelectedIndex();
            if (selectedIndex == -1 || selectedIndex >= memberIds.size()) {
                JOptionPane.showMessageDialog(frame, 
                    "Veuillez sélectionner un membre à promouvoir.", 
                    "Aucune sélection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int memberUserId = memberIds.get(selectedIndex);
            String memberName = membersModel.getElementAt(selectedIndex);
            String role = memberRoles.get(selectedIndex);
            
            if (role.equals("creator")) {
                JOptionPane.showMessageDialog(frame, 
                    "Le créateur est déjà admin.", 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (role.equals("admin")) {
                JOptionPane.showMessageDialog(frame, 
                    "Ce membre est déjà admin.", 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(frame,
                "Promouvoir " + memberName.split(" \\(")[0] + " au rang d'admin ?",
                "Confirmer",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                promoteButton.setEnabled(false);
                serverConnection.requestPromoteToAdmin(memberUserId, success -> {
                    SwingUtilities.invokeLater(() -> {
                        promoteButton.setEnabled(true);
                        if (success) {
                            // Rafraîchir la liste
                            loadMembersList();
                            JOptionPane.showMessageDialog(frame, 
                                "Membre promu admin avec succès.", 
                                "Succès", 
                                JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(frame, 
                                "Erreur lors de la promotion.", 
                                "Erreur", 
                                JOptionPane.ERROR_MESSAGE);
                        }
                    });
                });
            }
        });
        
        // Ajouter les boutons dans le bon ordre : Supprimer puis Promouvoir
        membersButtonPanel.add(removeMemberButton);
        membersButtonPanel.add(promoteButton);
        membersPanel.add(membersButtonPanel, BorderLayout.SOUTH);
        
        if (tabbedPane != null) {
            tabbedPane.addTab("Membres", membersPanel);
            tabbedPane.revalidate();
            tabbedPane.repaint();
        }
    }
    
    /**
     * Affiche le panneau des membres dans le panneau latéral
     */
    private void showMembersPanel() {
        // Vérifier que l'utilisateur est créateur ou admin
        if (!isCreator && !isAdmin) {
            JOptionPane.showMessageDialog(frame, 
                "Vous devez être le créateur ou un admin de la chatroom pour gérer les membres.",
                "Accès refusé", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // S'assurer que l'onglet Membres existe
        if (membersPanel == null) {
            createMembersTab();
        }
        
        // Afficher le panneau latéral et sélectionner l'onglet Membres
        if (!usersPanel.isVisible()) {
            usersPanel.setVisible(true);
            frame.revalidate();
            frame.repaint();
        }
        
        // Sélectionner l'onglet Membres (index 1)
        if (tabbedPane != null && tabbedPane.getTabCount() > 1) {
            tabbedPane.setSelectedIndex(1);
        }
        
        // Charger la liste des membres
        loadMembersList();
    }
    
    /**
     * Charge la liste des membres depuis le serveur
     */
    private void loadMembersList() {
        System.out.println("loadMembersList appelé");
        // Afficher un message de chargement
        SwingUtilities.invokeLater(() -> {
            membersModel.clear();
            memberIds.clear();
            memberRoles.clear();
            membersModel.addElement("Chargement...");
        });
        
        // Demander la liste des membres
        System.out.println("Demande de la liste des membres au serveur...");
        serverConnection.requestChatroomMembers(membersData -> {
            System.out.println("Callback appelé avec " + (membersData != null ? membersData.length : 0) + " membres");
            SwingUtilities.invokeLater(() -> {
                membersModel.clear();
                memberIds.clear();
                memberRoles.clear();
                
                if (membersData == null || membersData.length == 0) {
                    System.out.println("Aucun membre reçu");
                    membersModel.addElement("Aucun membre ou vous n'êtes pas créateur/admin");
                    return;
                }
                
                System.out.println("Traitement de " + membersData.length + " membres");
                for (String memberStr : membersData) {
                    if (memberStr.isEmpty()) continue;
                    System.out.println("Traitement membre: " + memberStr);
                    String[] parts = memberStr.split(":");
                    if (parts.length >= 4) {
                        try {
                            int userId = Integer.parseInt(parts[0]);
                            String username = parts[1];
                            String role = parts[3];
                            
                            memberIds.add(userId);
                            memberRoles.add(role);
                            String displayText = username;
                            if (role.equals("creator")) {
                                displayText += " (Créateur)";
                            } else if (role.equals("admin")) {
                                displayText += " (Admin)";
                            }
                            membersModel.addElement(displayText);
                            System.out.println("Membre ajouté: " + displayText);
                        } catch (NumberFormatException e) {
                            System.err.println("Erreur parsing membre: " + memberStr);
                            e.printStackTrace();
                        }
                    } else {
                        System.err.println("Format invalide pour membre: " + memberStr + " (parts.length=" + parts.length + ")");
                    }
                }
                
                if (membersModel.isEmpty()) {
                    membersModel.addElement("Aucun membre trouvé");
                } else {
                    System.out.println("Total membres affichés: " + membersModel.size());
                }
            });
        });
    }

    private void close() {
        // Arrêter l'enregistrement vocal si actif
        if (isRecording) {
            isRecording = false;
            if (audioLine != null && audioLine.isOpen()) {
                audioLine.stop();
                audioLine.close();
            }
        }
        
        if (serverConnection != null) {
            serverConnection.close();
        }
    }
    
    // Classe pour créer des panneaux avec bordures arrondies style WhatsApp
    private static class RoundedPanel extends JPanel {
        private int cornerRadius = 8;
        private boolean hasTail = false;
        private boolean tailRight = true;
        
        public RoundedPanel(int cornerRadius) {
            this.cornerRadius = cornerRadius;
            setOpaque(false);
        }
        
        public void setHasTail(boolean hasTail, boolean tailRight) {
            this.hasTail = hasTail;
            this.tailRight = tailRight;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Ombre subtile style WhatsApp
            g2.setColor(new Color(0, 0, 0, 8));
            g2.fill(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, cornerRadius, cornerRadius));
            
            // Dessiner le panneau arrondi
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius));
            
            // Queue style WhatsApp (petit triangle)
            if (hasTail) {
                int tailSize = 8;
                int tailY = getHeight() - tailSize - 2;
                if (tailRight) {
                    // Queue à droite (messages envoyés)
                    int[] xPoints = {getWidth() - 1, getWidth() - 1, getWidth() - tailSize};
                    int[] yPoints = {tailY, tailY + tailSize, tailY + tailSize / 2};
                    g2.fillPolygon(xPoints, yPoints, 3);
                } else {
                    // Queue à gauche (messages reçus)
                    int[] xPoints = {0, 0, tailSize};
                    int[] yPoints = {tailY, tailY + tailSize, tailY + tailSize / 2};
                    g2.fillPolygon(xPoints, yPoints, 3);
                }
            }
            
            g2.dispose();
            super.paintComponent(g);
        }
    }
    
}


