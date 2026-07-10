package Client;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Dialog pour choisir de créer ou rejoindre une chatroom
 */
public class ChatroomDialog extends JDialog {
    private String selectedAction;
    private String chatroomName;
    private String chatroomDescription;
    private int selectedChatroomId = -1;
    private boolean confirmed = false;
    private ServerConnection serverConnection;
    private List<RoomInfo> myRooms;
    
    /**
     * Classe pour stocker les informations d'une room
     */
    public static class RoomInfo {
        public int id;
        public String name;
        public String role; // "creator" ou "member"
        
        public RoomInfo(int id, String name, String role) {
            this.id = id;
            this.name = name;
            this.role = role;
        }
        
        @Override
        public String toString() {
            String roleText = role.equals("creator") ? " (Créateur)" : " (Membre)";
            return name + roleText;
        }
    }
    
    public ChatroomDialog(JFrame parent, ServerConnection serverConnection) {
        super(parent, "Chatroom", true);
        this.serverConnection = serverConnection;
        setSize(650, 750);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);
        
        showChoicePanel();
    }
    
    /**
     * Met à jour la liste des rooms de l'utilisateur
     */
    public void updateMyChatroomList(List<RoomInfo> rooms) {
        this.myRooms = rooms;
    }
    
    private void showChoicePanel() {
        getContentPane().removeAll();
        
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Dégradé de fond ultra-moderne avec effet glassmorphism
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(255, 255, 255),
                    0, getHeight(), new Color(245, 247, 255)
                );
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
                
                // Effet de brillance subtile en haut
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight() / 3);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                // Motif de points subtil pour texture
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                g2.setColor(new Color(100, 120, 200));
                int dotSize = 2;
                int spacing = 50;
                for (int x = spacing; x < getWidth(); x += spacing) {
                    for (int y = spacing; y < getHeight(); y += spacing) {
                        g2.fillOval(x, y, dotSize, dotSize);
                    }
                }
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                g2.dispose();
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(60, 50, 60, 50));
        
        // Titre avec style ultra-moderne
        JLabel title = new JLabel("Choisir une action", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 42));
        title.setForeground(new Color(25, 25, 35));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));
        
        JLabel subtitle = new JLabel("Créez ou rejoignez une chatroom", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        subtitle.setForeground(new Color(120, 120, 140));
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 60, 0));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.CENTER);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        // Panel de choix avec espacement amélioré
        JPanel choicePanel = new JPanel(new GridLayout(3, 1, 20, 20));
        choicePanel.setOpaque(false);
        choicePanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Bouton Mes Rooms
        JButton myRoomsButton = createStyledButton("Mes Rooms", new Color(0, 120, 215), 55);
        myRoomsButton.addActionListener(e -> {
            showMyRoomsPanel();
        });
        
        // Bouton Créer une chatroom
        JButton createButton = createStyledButton("Créer une chatroom", new Color(0, 150, 136), 55);
        createButton.addActionListener(e -> {
            selectedAction = "CREATE";
            showCreateChatroomForm();
        });
        
        // Bouton Rejoindre une chatroom
        JButton joinButton = createStyledButton("Rejoindre une chatroom", new Color(100, 100, 100), 55);
        joinButton.addActionListener(e -> {
            selectedAction = "JOIN";
            showJoinChatroomForm();
        });
        
        choicePanel.add(myRoomsButton);
        choicePanel.add(createButton);
        choicePanel.add(joinButton);
        
        mainPanel.add(choicePanel, BorderLayout.CENTER);
        add(mainPanel);
        
        revalidate();
        repaint();
    }
    
    private void showCreateChatroomForm() {
        getContentPane().removeAll();
        
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Dégradé de fond ultra-moderne avec effet glassmorphism
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(255, 255, 255),
                    0, getHeight(), new Color(245, 247, 255)
                );
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
                
                // Effet de brillance subtile en haut
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight() / 3);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                // Motif de points subtil pour texture
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                g2.setColor(new Color(100, 120, 200));
                int dotSize = 2;
                int spacing = 50;
                for (int x = spacing; x < getWidth(); x += spacing) {
                    for (int y = spacing; y < getHeight(); y += spacing) {
                        g2.fillOval(x, y, dotSize, dotSize);
                    }
                }
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                g2.dispose();
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));
        
        // Titre ultra-moderne
        JLabel title = new JLabel("Créer une chatroom", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 38));
        title.setForeground(new Color(25, 25, 35));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 45, 0));
        mainPanel.add(title, BorderLayout.NORTH);
        
        // Formulaire vertical moderne
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Nom de la chatroom
        JLabel nameLabel = new JLabel("Nom de la chatroom");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nameLabel.setForeground(new Color(50, 50, 70));
        nameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        formPanel.add(nameLabel);
        
        JTextField nameField = createModernTextField();
        nameField.setPreferredSize(new Dimension(0, 50));
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        formPanel.add(nameField);
        formPanel.add(Box.createVerticalStrut(25));
        
        // Description
        JLabel descLabel = new JLabel("Description");
        descLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        descLabel.setForeground(new Color(50, 50, 70));
        descLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        formPanel.add(descLabel);
        
        JTextArea descField = createModernTextArea();
        descField.setPreferredSize(new Dimension(0, 120));
        descField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        JScrollPane scrollPane = new JScrollPane(descField);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        formPanel.add(scrollPane);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        
        JButton createButton = createStyledButton("Créer", new Color(99, 102, 241), 55);
        createButton.setPreferredSize(new Dimension(220, 55));
        createButton.addActionListener(e -> {
            chatroomName = nameField.getText().trim();
            chatroomDescription = descField.getText().trim();
            
            if (chatroomName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le nom de la chatroom est requis", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            confirmed = true;
            dispose();
        });
        
        JButton backButton = createStyledButton("Retour", new Color(148, 163, 184), 55);
        backButton.setPreferredSize(new Dimension(160, 55));
        backButton.addActionListener(e -> showChoicePanel());
        
        buttonPanel.add(backButton);
        buttonPanel.add(createButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        revalidate();
        repaint();
    }
    
    private JTextField createModernTextField() {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Fond blanc avec ombre portée moderne
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                
                // Ombre portée subtile
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                g2.setColor(Color.BLACK);
                g2.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 16, 16);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                // Bordure moderne avec effet focus
                if (hasFocus()) {
                    g2.setColor(new Color(99, 102, 241));
                    g2.setStroke(new BasicStroke(2.5f));
                } else {
                    g2.setColor(new Color(226, 232, 240));
                    g2.setStroke(new BasicStroke(1.5f));
                }
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                
                super.paintComponent(g);
            }
        };
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setForeground(new Color(30, 30, 50));
        field.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        field.setOpaque(false);
        return field;
    }
    
    private JTextArea createModernTextArea() {
        JTextArea area = new JTextArea() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Fond blanc avec ombre portée moderne
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                
                // Ombre portée subtile
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                g2.setColor(Color.BLACK);
                g2.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 16, 16);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                // Bordure moderne avec effet focus
                if (hasFocus()) {
                    g2.setColor(new Color(99, 102, 241));
                    g2.setStroke(new BasicStroke(2.5f));
                } else {
                    g2.setColor(new Color(226, 232, 240));
                    g2.setStroke(new BasicStroke(1.5f));
                }
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                
                super.paintComponent(g);
            }
        };
        area.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        area.setForeground(new Color(30, 30, 50));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        area.setOpaque(false);
        return area;
    }
    
    private void showJoinChatroomForm() {
        getContentPane().removeAll();
        
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Dégradé de fond ultra-moderne avec effet glassmorphism
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(255, 255, 255),
                    0, getHeight(), new Color(245, 247, 255)
                );
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
                
                // Effet de brillance subtile en haut
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight() / 3);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                // Motif de points subtil pour texture
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                g2.setColor(new Color(100, 120, 200));
                int dotSize = 2;
                int spacing = 50;
                for (int x = spacing; x < getWidth(); x += spacing) {
                    for (int y = spacing; y < getHeight(); y += spacing) {
                        g2.fillOval(x, y, dotSize, dotSize);
                    }
                }
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                g2.dispose();
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));
        
        // Titre ultra-moderne
        JLabel title = new JLabel("Rejoindre une chatroom", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 38));
        title.setForeground(new Color(25, 25, 35));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));
        
        JLabel subtitle = new JLabel("Entrez le nom de la chatroom pour rejoindre directement", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        subtitle.setForeground(new Color(120, 120, 140));
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 45, 0));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.CENTER);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        // Formulaire pour saisir le nom de la chatroom
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Label et champ pour le nom
        JLabel nameLabel = new JLabel("Nom de la chatroom");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nameLabel.setForeground(new Color(50, 50, 70));
        nameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        formPanel.add(nameLabel);
        
        JTextField nameField = createModernTextField();
        nameField.setPreferredSize(new Dimension(0, 50));
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        formPanel.add(nameField);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        
        JButton joinButton = createStyledButton("Rejoindre", new Color(99, 102, 241), 55);
        joinButton.setPreferredSize(new Dimension(250, 55));
        joinButton.addActionListener(e -> {
            String roomName = nameField.getText().trim();
            if (roomName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Veuillez entrer le nom de la chatroom", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Stocker le nom de la chatroom pour rejoindre directement
            chatroomName = roomName;
            selectedChatroomId = -1; // On utilisera le nom, pas l'ID
            selectedAction = "JOIN_DIRECT"; // Nouvelle action pour rejoindre directement
            confirmed = true;
            dispose();
        });
        
        JButton backButton = createStyledButton("Retour", new Color(150, 150, 150), 50);
        backButton.setPreferredSize(new Dimension(150, 50));
        backButton.addActionListener(e -> showChoicePanel());
        
        buttonPanel.add(backButton);
        buttonPanel.add(joinButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        revalidate();
        repaint();
        
        // Focus sur le champ de texte
        SwingUtilities.invokeLater(() -> nameField.requestFocus());
    }
    
    private DefaultListModel<String> chatroomListModel;
    private JList<String> chatroomListComponent;
    
    public void updateChatroomList(java.util.List<String> chatrooms) {
        if (chatroomListModel != null) {
            chatroomListModel.clear();
            for (String chatroom : chatrooms) {
                chatroomListModel.addElement(chatroom);
            }
        }
    }
    
    /**
     * Affiche les rooms de l'utilisateur avec possibilité de cliquer dessus
     */
    private void showMyRoomsPanel() {
        getContentPane().removeAll();
        
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Dégradé de fond ultra-moderne avec effet glassmorphism
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(255, 255, 255),
                    0, getHeight(), new Color(245, 247, 255)
                );
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
                
                // Effet de brillance subtile en haut
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight() / 3);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                // Motif de points subtil pour texture
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                g2.setColor(new Color(100, 120, 200));
                int dotSize = 2;
                int spacing = 50;
                for (int x = spacing; x < getWidth(); x += spacing) {
                    for (int y = spacing; y < getHeight(); y += spacing) {
                        g2.fillOval(x, y, dotSize, dotSize);
                    }
                }
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                g2.dispose();
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));
        
        // Titre ultra-moderne
        JLabel title = new JLabel("Mes Rooms", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 38));
        title.setForeground(new Color(25, 25, 35));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 35, 0));
        mainPanel.add(title, BorderLayout.NORTH);
        
        // Liste des rooms avec possibilité de cliquer
        DefaultListModel<RoomInfo> listModel = new DefaultListModel<>();
        if (myRooms != null) {
            for (RoomInfo room : myRooms) {
                listModel.addElement(room);
            }
        }
        
        JList<RoomInfo> roomList = new JList<>(listModel) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                
                // Ombre portée subtile
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                g2.setColor(Color.BLACK);
                g2.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 16, 16);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                g2.dispose();
                
                super.paintComponent(g);
            }
        };
        roomList.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        roomList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomList.setOpaque(false);
        roomList.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        roomList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                         boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof RoomInfo) {
                    RoomInfo room = (RoomInfo) value;
                    setText(room.toString());
                    if (room.role.equals("creator")) {
                        setForeground(new Color(99, 102, 241)); // Indigo pour créateur
                    } else {
                        setForeground(new Color(71, 85, 105)); // Gris moderne pour membre
                    }
                }
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(roomList);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setPreferredSize(new Dimension(0, 300));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        
        JButton connectButton = createStyledButton("Se connecter", new Color(99, 102, 241), 55);
        connectButton.setPreferredSize(new Dimension(190, 55));
        connectButton.addActionListener(e -> {
            RoomInfo selected = roomList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner une room", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            selectedChatroomId = selected.id;
            selectedAction = "CONNECT";
            confirmed = true;
            dispose();
        });
        
        JButton requestsButton = createStyledButton("Voir Invitations", new Color(245, 158, 11), 55);
        requestsButton.setPreferredSize(new Dimension(190, 55));
        requestsButton.addActionListener(e -> {
            RoomInfo selected = roomList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner une room", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!selected.role.equals("creator")) {
                JOptionPane.showMessageDialog(this, "Vous devez être le créateur pour voir les invitations", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            showRequestsPanel(selected.id, selected.name);
        });
        
        JButton backButton = createStyledButton("Retour", new Color(148, 163, 184), 55);
        backButton.setPreferredSize(new Dimension(160, 55));
        backButton.addActionListener(e -> showChoicePanel());
        
        buttonPanel.add(backButton);
        buttonPanel.add(connectButton);
        buttonPanel.add(requestsButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        revalidate();
        repaint();
    }
    
    /**
     * Affiche le panel des demandes d'adhésion pour une room
     */
    private void showRequestsPanel(int roomId, String roomName) {
        getContentPane().removeAll();
        
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Dégradé de fond ultra-moderne avec effet glassmorphism
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(255, 255, 255),
                    0, getHeight(), new Color(245, 247, 255)
                );
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
                
                // Effet de brillance subtile en haut
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight() / 3);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                // Motif de points subtil pour texture
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                g2.setColor(new Color(100, 120, 200));
                int dotSize = 2;
                int spacing = 50;
                for (int x = spacing; x < getWidth(); x += spacing) {
                    for (int y = spacing; y < getHeight(); y += spacing) {
                        g2.fillOval(x, y, dotSize, dotSize);
                    }
                }
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                g2.dispose();
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));
        
        // Titre ultra-moderne
        JLabel title = new JLabel("Invitations - " + roomName, SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 34));
        title.setForeground(new Color(25, 25, 35));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 35, 0));
        mainPanel.add(title, BorderLayout.NORTH);
        
        // Récupérer les demandes
        String[] requests = serverConnection.getPendingRequests();
        DefaultListModel<String> requestsModel = new DefaultListModel<>();
        java.util.Map<Integer, String> requestIdMap = new java.util.HashMap<>(); // Map pour stocker requestId -> affichage
        
        for (String request : requests) {
            if (!request.isEmpty()) {
                String[] parts = request.split(":");
                if (parts.length >= 5) {
                    try {
                        int reqId = Integer.parseInt(parts[0]);
                        int userId = Integer.parseInt(parts[1]);
                        String username = parts[2];
                        int reqRoomId = Integer.parseInt(parts[3]);
                        String reqRoomName = parts[4];
                        
                        // Afficher seulement les demandes pour cette room
                        if (reqRoomId == roomId) {
                            String display = username + " veut rejoindre " + reqRoomName;
                            requestsModel.addElement(display);
                            requestIdMap.put(requestsModel.getSize() - 1, parts[0] + ":" + parts[3]); // requestId:roomId
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Erreur parsing request: " + request);
                    }
                }
            }
        }
        
        JList<String> requestsList = new JList<>(requestsModel);
        requestsList.setFont(requestsList.getFont().deriveFont(16f));
        requestsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        requestsList.setOpaque(false);
        requestsList.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(requestsList);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setPreferredSize(new Dimension(0, 300));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        
        JButton acceptButton = createStyledButton("Accepter", new Color(34, 197, 94), 55);
        acceptButton.setPreferredSize(new Dimension(160, 55));
        acceptButton.addActionListener(e -> {
            int selectedIndex = requestsList.getSelectedIndex();
            if (selectedIndex == -1) {
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner une demande", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String requestInfo = requestIdMap.get(selectedIndex);
            if (requestInfo != null) {
                String[] parts = requestInfo.split(":");
                int requestId = Integer.parseInt(parts[0]);
                int reqRoomId = Integer.parseInt(parts[1]);
                
                if (serverConnection.acceptRequest(requestId, reqRoomId)) {
                    JOptionPane.showMessageDialog(this, "Demande acceptée!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                    // Rafraîchir la liste
                    showRequestsPanel(roomId, roomName);
                } else {
                    JOptionPane.showMessageDialog(this, "Erreur lors de l'acceptation", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        JButton rejectButton = createStyledButton("Refuser", new Color(239, 68, 68), 55);
        rejectButton.setPreferredSize(new Dimension(160, 55));
        rejectButton.addActionListener(e -> {
            int selectedIndex = requestsList.getSelectedIndex();
            if (selectedIndex == -1) {
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner une demande", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String requestInfo = requestIdMap.get(selectedIndex);
            if (requestInfo != null) {
                String[] parts = requestInfo.split(":");
                int requestId = Integer.parseInt(parts[0]);
                int reqRoomId = Integer.parseInt(parts[1]);
                
                if (serverConnection.rejectRequest(requestId, reqRoomId)) {
                    JOptionPane.showMessageDialog(this, "Demande refusée", "Information", JOptionPane.INFORMATION_MESSAGE);
                    // Rafraîchir la liste
                    showRequestsPanel(roomId, roomName);
                } else {
                    JOptionPane.showMessageDialog(this, "Erreur lors du refus", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        JButton backButton = createStyledButton("Retour", new Color(148, 163, 184), 55);
        backButton.setPreferredSize(new Dimension(160, 55));
        backButton.addActionListener(e -> showMyRoomsPanel());
        
        buttonPanel.add(backButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(acceptButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        revalidate();
        repaint();
    }
    
    private JButton createStyledButton(String text, Color color, int height) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color buttonColor;
                if (getModel().isPressed()) {
                    buttonColor = color.darker();
                } else if (getModel().isRollover()) {
                    buttonColor = color.brighter();
                } else {
                    buttonColor = color;
                }
                
                // Dégradé moderne pour le bouton
                GradientPaint gradient = new GradientPaint(
                    0, 0, buttonColor,
                    0, getHeight(), buttonColor.darker().darker()
                );
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                
                // Ombre portée prononcée
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
                g2.setColor(Color.BLACK);
                g2.fillRoundRect(2, 4, getWidth() - 2, getHeight() - 2, 16, 16);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                // Effet de brillance en haut
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() / 3, 16, 16);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 17));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(180, height));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    public String getSelectedAction() {
        return selectedAction;
    }
    
    public String getChatroomName() {
        return chatroomName;
    }
    
    public String getChatroomDescription() {
        return chatroomDescription;
    }
    
    public int getSelectedChatroomId() {
        return selectedChatroomId;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
}

