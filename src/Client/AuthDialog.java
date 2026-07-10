package Client;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog d'authentification (créer compte / se connecter)
 */
public class AuthDialog extends JDialog {
    private String username;
    private String email;
    private String password;
    private boolean isSignUp;
    private boolean authenticated = false;
    
    public AuthDialog(JFrame parent) {
        super(parent, "Authentification", true);
        setSize(600, 700);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);
        
        // Afficher d'abord le choix : créer compte ou se connecter
        showChoicePanel();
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
        JLabel title = new JLabel("Bienvenue !", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 42));
        title.setForeground(new Color(25, 25, 35));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));
        
        JLabel subtitle = new JLabel("Choisissez une option pour continuer", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        subtitle.setForeground(new Color(120, 120, 140));
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 60, 0));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.CENTER);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        // Panel de choix avec espacement amélioré
        JPanel choicePanel = new JPanel(new GridLayout(2, 1, 20, 20));
        choicePanel.setOpaque(false);
        choicePanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Bouton Créer un compte - Couleur moderne vibrante
        JButton signUpButton = createStyledButton("Créer un compte", new Color(99, 102, 241), 60);
        signUpButton.addActionListener(e -> {
            isSignUp = true;
            showAuthForm(true);
        });
        
        // Bouton Se connecter - Couleur moderne
        JButton loginButton = createStyledButton("Se connecter", new Color(71, 85, 105), 60);
        loginButton.addActionListener(e -> {
            isSignUp = false;
            showAuthForm(false);
        });
        
        choicePanel.add(signUpButton);
        choicePanel.add(loginButton);
        
        mainPanel.add(choicePanel, BorderLayout.CENTER);
        add(mainPanel);
        
        revalidate();
        repaint();
    }
    
    private void showAuthForm(boolean isSignUp) {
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
        
        // Titre avec style ultra-moderne
        JLabel title = new JLabel(isSignUp ? "Créer un compte" : "Se connecter", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 38));
        title.setForeground(new Color(25, 25, 35));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 45, 0));
        mainPanel.add(title, BorderLayout.NORTH);
        
        // Formulaire avec design vertical moderne
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Username
        JLabel usernameLabel = new JLabel("Nom d'utilisateur");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        usernameLabel.setForeground(new Color(50, 50, 70));
        usernameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        formPanel.add(usernameLabel);
        
        JTextField usernameField = createModernTextField();
        usernameField.setPreferredSize(new Dimension(0, 50));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        formPanel.add(usernameField);
        formPanel.add(Box.createVerticalStrut(25));
        
        // Email (seulement pour sign up)
        final JTextField[] emailFieldRef = new JTextField[1];
        if (isSignUp) {
            JLabel emailLabel = new JLabel("Email");
            emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            emailLabel.setForeground(new Color(50, 50, 70));
            emailLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
            formPanel.add(emailLabel);
            
            JTextField emailField = createModernTextField();
            emailField.setPreferredSize(new Dimension(0, 50));
            emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
            emailFieldRef[0] = emailField;
            formPanel.add(emailField);
            formPanel.add(Box.createVerticalStrut(25));
        }
        
        // Password
        JLabel passwordLabel = new JLabel("Mot de passe");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        passwordLabel.setForeground(new Color(50, 50, 70));
        passwordLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        formPanel.add(passwordLabel);
        
        JPasswordField passwordField = createModernPasswordField();
        passwordField.setPreferredSize(new Dimension(0, 50));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        formPanel.add(passwordField);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Boutons avec espacement amélioré
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        
        final boolean isSignUpFinal = isSignUp;
        JButton submitButton = createStyledButton(isSignUp ? "Créer le compte" : "Se connecter", new Color(99, 102, 241), 55);
        submitButton.setPreferredSize(new Dimension(220, 55));
        submitButton.addActionListener(e -> {
            username = usernameField.getText().trim();
            password = new String(passwordField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (isSignUpFinal) {
                if (emailFieldRef[0] == null) {
                    email = "";
                } else {
                    email = emailFieldRef[0].getText().trim();
                }
                if (email.isEmpty() || !email.contains("@")) {
                    JOptionPane.showMessageDialog(this, "Email invalide", "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            authenticated = true;
            dispose();
        });
        
        JButton backButton = createStyledButton("Retour", new Color(148, 163, 184), 55);
        backButton.setPreferredSize(new Dimension(160, 55));
        backButton.addActionListener(e -> showChoicePanel());
        
        buttonPanel.add(backButton);
        buttonPanel.add(submitButton);
        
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
    
    private JPasswordField createModernPasswordField() {
        JPasswordField field = new JPasswordField() {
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
    
    public boolean isAuthenticated() {
        return authenticated;
    }
    
    public boolean isSignUp() {
        return isSignUp;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getEmail() {
        return email;
    }
    
    public String getPassword() {
        return password;
    }
}

