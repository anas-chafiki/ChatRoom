package serveur;

import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Gestionnaire de base de données pour le système de chat
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/chat_room_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    
    private Connection connection;
    
    public DatabaseManager() {
        try {
            System.out.println("========================================");
            System.out.println("INITIALISATION DATABASE MANAGER");
            System.out.println("========================================");
            System.out.println("URL: " + DB_URL);
            System.out.println("User: " + DB_USER);
            System.out.println("Password: " + (DB_PASSWORD.isEmpty() ? "(vide)" : "***"));
            
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Driver MySQL chargé");
            
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("✓✓✓ Connexion à la base de données réussie !");
            
            // Tester la connexion en listant les tables
            try {
                java.sql.DatabaseMetaData meta = connection.getMetaData();
                System.out.println("Base de données: " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
                System.out.println("URL de connexion: " + meta.getURL());
                
                java.sql.ResultSet tables = meta.getTables(null, null, "chatrooms", null);
                if (tables.next()) {
                    System.out.println("✓ Table 'chatrooms' trouvée");
                } else {
                    System.err.println("✗✗✗ Table 'chatrooms' NON trouvée !");
                    System.err.println("   Vérifiez que vous utilisez la bonne base de données: chat_room_db");
                }
                
                // Compter les chatrooms
                Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM chatrooms");
                if (rs.next()) {
                    int count = rs.getInt(1);
                    System.out.println("Nombre de chatrooms dans la BD: " + count);
                    if (count == 0) {
                        System.err.println("⚠ ATTENTION: Aucune chatroom dans la base de données !");
                    }
                }
                rs.close();
                stmt.close();
                
            } catch (SQLException e) {
                System.err.println("Erreur lors de la vérification des tables: " + e.getMessage());
                e.printStackTrace();
            }
            
            System.out.println("========================================");
        } catch (Exception e) {
            System.err.println("✗✗✗ ERREUR CRITIQUE de connexion à la base de données : " + e.getMessage());
            e.printStackTrace();
            connection = null;
        }
    }
    
    /**
     * Teste la connexion et liste toutes les chatrooms (pour debug)
     */
    public void testConnection() {
        if (connection == null) {
            System.err.println("ERREUR: Pas de connexion à la base de données !");
            return;
        }
        
        try {
            System.out.println("=== TEST CONNEXION BASE DE DONNÉES ===");
            
            // Test 1: Compter les chatrooms
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as total FROM chatrooms");
            if (rs.next()) {
                System.out.println("Nombre total de chatrooms: " + rs.getInt("total"));
            }
            
            // Test 2: Lister toutes les chatrooms avec détails
            rs = stmt.executeQuery("SELECT id, name, HEX(name) as hex_name, LENGTH(name) as len, creator_id, is_active FROM chatrooms");
            System.out.println("\nDétails des chatrooms:");
            int count = 0;
            while (rs.next()) {
                count++;
                System.out.println("  #" + count + ": ID=" + rs.getInt("id") + 
                                 ", Name='" + rs.getString("name") + "'" +
                                 ", Hex=" + rs.getString("hex_name") +
                                 ", Length=" + rs.getInt("len") +
                                 ", Creator=" + rs.getInt("creator_id") +
                                 ", Active=" + rs.getObject("is_active"));
            }
            
            // Test 3: Recherche exacte de "wac"
            System.out.println("\nTest recherche 'wac':");
            PreparedStatement pstmt = connection.prepareStatement("SELECT * FROM chatrooms WHERE name = ?");
            pstmt.setString(1, "wac");
            rs = pstmt.executeQuery();
            if (rs.next()) {
                System.out.println("  ✓ Trouvé avec name = 'wac': ID=" + rs.getInt("id"));
            } else {
                System.out.println("  ✗ Non trouvé avec name = 'wac'");
            }
            
            // Test 4: Recherche lowercase
            pstmt = connection.prepareStatement("SELECT * FROM chatrooms WHERE LOWER(name) = ?");
            pstmt.setString(1, "wac");
            rs = pstmt.executeQuery();
            if (rs.next()) {
                System.out.println("  ✓ Trouvé avec LOWER(name) = 'wac': ID=" + rs.getInt("id"));
            } else {
                System.out.println("  ✗ Non trouvé avec LOWER(name) = 'wac'");
            }
            
            System.out.println("=== FIN TEST ===");
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Erreur lors du test: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Vérifie si un utilisateur existe et authentifie
     * Accepte username OU email
     */
    public User authenticateUser(String usernameOrEmail, String password) {
        if (connection == null) {
            System.err.println("ERREUR: Pas de connexion à la base de données !");
            return null;
        }
        
        try {
            String hashedPassword = hashPassword(password);
            System.out.println("Auth - Identifiant: " + usernameOrEmail + ", Hash: " + (hashedPassword.length() > 10 ? hashedPassword.substring(0, 10) + "..." : hashedPassword));
            
            // Chercher par username OU email
            String query = "SELECT id, username, email FROM users WHERE (username = ? OR email = ?) AND password = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, usernameOrEmail);
            stmt.setString(2, usernameOrEmail);
            stmt.setString(3, hashedPassword);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println("✓ Utilisateur trouvé dans la BD: " + rs.getString("username") + " (" + rs.getString("email") + ")");
                updateLastLogin(rs.getInt("id"));
                return new User(rs.getInt("id"), rs.getString("username"), rs.getString("email"));
            } else {
                System.out.println("✗ Utilisateur non trouvé ou mot de passe incorrect");
                // Debug: vérifier si l'utilisateur existe
                checkUserExists(usernameOrEmail);
            }
        } catch (SQLException e) {
            System.err.println("Erreur d'authentification SQL : " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Méthode de debug pour vérifier si un utilisateur existe
     */
    private void checkUserExists(String usernameOrEmail) {
        try {
            String query = "SELECT username, email, password FROM users WHERE username = ? OR email = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, usernameOrEmail);
            stmt.setString(2, usernameOrEmail);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println("DEBUG - Utilisateur existe: username=" + rs.getString("username") + 
                                 ", email=" + rs.getString("email") + 
                                 ", password_hash=" + (rs.getString("password").length() > 20 ? rs.getString("password").substring(0, 20) + "..." : rs.getString("password")));
            } else {
                System.out.println("DEBUG - Aucun utilisateur trouvé avec cet identifiant: " + usernameOrEmail);
            }
        } catch (SQLException e) {
            System.err.println("Erreur de vérification: " + e.getMessage());
        }
    }
    
    /**
     * Crée un nouveau compte utilisateur
     */
    public boolean createUser(String username, String email, String password) {
        if (connection == null) {
            System.err.println("ERREUR: Pas de connexion à la base de données !");
            return false;
        }
        
        try {
            String hashedPassword = hashPassword(password);
            System.out.println("Création user - Username: " + username + ", Email: " + email);
            
            String query = "INSERT INTO users (username, email, password) VALUES (?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.setString(3, hashedPassword);
            
            int result = stmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Erreur de création d'utilisateur : " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Vérifie si un username existe déjà
     */
    public boolean usernameExists(String username) {
        try {
            String query = "SELECT COUNT(*) FROM users WHERE username = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erreur de vérification : " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Vérifie si un email existe déjà
     */
    public boolean emailExists(String email) {
        try {
            String query = "SELECT COUNT(*) FROM users WHERE email = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erreur de vérification email : " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Crée une nouvelle chatroom
     */
    public int createChatroom(String name, String description, int creatorId) {
        try {
            String query = "INSERT INTO chatrooms (name, description, creator_id) VALUES (?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, name);
            stmt.setString(2, description);
            stmt.setInt(3, creatorId);
            
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int chatroomId = rs.getInt(1);
                // Ajouter le créateur à la chatroom
                addUserToChatroom(creatorId, chatroomId);
                return chatroomId;
            }
        } catch (SQLException e) {
            System.err.println("Erreur de création de chatroom : " + e.getMessage());
        }
        return -1;
    }
    
    /**
     * Rejoint une chatroom existante
     */
    public boolean joinChatroom(int userId, int chatroomId) {
        try {
            String query = "INSERT INTO user_chatrooms (user_id, chatroom_id) VALUES (?, ?) " +
                          "ON DUPLICATE KEY UPDATE joined_at = CURRENT_TIMESTAMP";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.setInt(2, chatroomId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur de jointure à la chatroom : " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Récupère la liste des chatrooms disponibles
     */
    public java.util.List<Chatroom> getAvailableChatrooms() {
        java.util.List<Chatroom> chatrooms = new java.util.ArrayList<>();
        try {
            String query = "SELECT id, name, description, creator_id, is_active FROM chatrooms";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Object isActiveObj = rs.getObject("is_active");
                boolean isActive = true;
                if (isActiveObj != null) {
                    if (isActiveObj instanceof Boolean) {
                        isActive = (Boolean) isActiveObj;
                    } else if (isActiveObj instanceof Number) {
                        isActive = ((Number) isActiveObj).intValue() == 1;
                    }
                }
                
                if (isActive) {
                    chatrooms.add(new Chatroom(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("creator_id")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur de récupération des chatrooms : " + e.getMessage());
            e.printStackTrace();
        }
        return chatrooms;
    }
    
    /**
     * Récupère les chatrooms créées par un utilisateur
     */
    public java.util.List<Chatroom> getUserCreatedChatrooms(int userId) {
        java.util.List<Chatroom> chatrooms = new java.util.ArrayList<>();
        if (connection == null) {
            System.err.println("ERREUR: Pas de connexion pour getUserCreatedChatrooms");
            return chatrooms;
        }
        
        try {
            // SIMPLIFIÉ : Pas de condition is_active
            String query = "SELECT id, name, description, creator_id FROM chatrooms WHERE creator_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, userId);
            System.out.println("=== GET USER CREATED ROOMS ===");
            System.out.println("User ID: " + userId);
            System.out.println("Requête: " + query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Chatroom room = new Chatroom(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("creator_id")
                );
                chatrooms.add(room);
                System.out.println("  ✓ Room créée: ID=" + room.id + ", Name='" + room.name + "'");
            }
            System.out.println("Total rooms créées: " + chatrooms.size());
        } catch (SQLException e) {
            System.err.println("ERREUR SQL getUserCreatedChatrooms: " + e.getMessage());
            e.printStackTrace();
        }
        return chatrooms;
    }
    
    /**
     * Récupère les chatrooms où un utilisateur est membre
     */
    public java.util.List<Chatroom> getUserMemberChatrooms(int userId) {
        java.util.List<Chatroom> chatrooms = new java.util.ArrayList<>();
        if (connection == null) {
            System.err.println("ERREUR: Pas de connexion pour getUserMemberChatrooms");
            return chatrooms;
        }
        
        try {
            // SIMPLIFIÉ : Pas de condition is_active
            String query = "SELECT c.id, c.name, c.description, c.creator_id " +
                          "FROM chatrooms c " +
                          "JOIN user_chatrooms uc ON c.id = uc.chatroom_id " +
                          "WHERE uc.user_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, userId);
            System.out.println("=== GET USER MEMBER ROOMS ===");
            System.out.println("User ID: " + userId);
            System.out.println("Requête: " + query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Chatroom room = new Chatroom(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("creator_id")
                );
                chatrooms.add(room);
                System.out.println("  ✓ Room membre: ID=" + room.id + ", Name='" + room.name + "'");
            }
            System.out.println("Total rooms membres: " + chatrooms.size());
        } catch (SQLException e) {
            System.err.println("ERREUR SQL getUserMemberChatrooms: " + e.getMessage());
            e.printStackTrace();
        }
        return chatrooms;
    }
    
    /**
     * Vérifie si un utilisateur est le créateur d'une chatroom
     */
    public boolean isChatroomCreator(int userId, int chatroomId) {
        try {
            String query = "SELECT COUNT(*) FROM chatrooms WHERE id = ? AND creator_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, chatroomId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erreur de vérification du créateur : " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Vérifie si un utilisateur est membre d'une chatroom
     */
    public boolean isUserInChatroom(int userId, int chatroomId) {
        try {
            String query = "SELECT COUNT(*) FROM user_chatrooms WHERE user_id = ? AND chatroom_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.setInt(2, chatroomId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erreur de vérification membre : " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Trouve une chatroom par son nom (insensible à la casse, ignore les espaces)
     */
    public Chatroom findChatroomByName(String name) {
        System.out.println("\n\n╔════════════════════════════════════════════╗");
        System.out.println("║  FIND CHATROOM BY NAME - DEBUG              ║");
        System.out.println("╚════════════════════════════════════════════╝");
        
        if (connection == null) {
            System.err.println("✗✗✗ ERREUR CRITIQUE: Pas de connexion à la base de données !");
            System.err.println("   La connexion n'a pas été établie au démarrage.");
            return null;
        }
        
        // Vérifier que la connexion est toujours valide
        try {
            if (connection.isClosed()) {
                System.err.println("✗✗✗ ERREUR: La connexion est fermée !");
                return null;
            }
        } catch (SQLException e) {
            System.err.println("✗✗✗ ERREUR lors de la vérification de connexion: " + e.getMessage());
            return null;
        }
        
        if (name == null || name.trim().isEmpty()) {
            System.out.println("✗ Nom vide ou null");
            return null;
        }
        
        String trimmedName = name.trim();
        System.out.println("Nom recherché: '" + trimmedName + "'");
        System.out.println("Longueur: " + trimmedName.length());
        System.out.println("Nom (lowercase): '" + trimmedName.toLowerCase() + "'");
        
        try {
            // D'abord, lister TOUTES les rooms pour debug
            System.out.println("\n--- Liste de TOUTES les rooms dans la BD ---");
            debugListAllChatrooms();
            
            System.out.println("\n--- TEST REQUÊTES SQL ---");
            
            // Test 1: Requête directe avec Statement (sans PreparedStatement)
            System.out.println("\n[TEST 1] Requête directe:");
            Statement directStmt = connection.createStatement();
            String directQuery = "SELECT id, name, description, creator_id FROM chatrooms WHERE name = '" + trimmedName + "'";
            System.out.println("SQL: " + directQuery);
            ResultSet rs = directStmt.executeQuery(directQuery);
            if (rs.next()) {
                Chatroom room = new Chatroom(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("creator_id")
                );
                System.out.println("✓✓✓ TROUVÉ avec requête directe: ID=" + room.id + ", Name='" + room.name + "'");
                rs.close();
                directStmt.close();
                return room;
            }
            rs.close();
            directStmt.close();
            System.out.println("  ✗ Non trouvé avec requête directe");
            
            // Test 2: PreparedStatement avec nom exact
            System.out.println("\n[TEST 2] PreparedStatement nom exact:");
            String query = "SELECT id, name, description, creator_id FROM chatrooms WHERE name = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, trimmedName);
            System.out.println("SQL: " + query);
            System.out.println("Paramètre: '" + trimmedName + "'");
            rs = stmt.executeQuery();
            if (rs.next()) {
                Chatroom room = new Chatroom(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("creator_id")
                );
                System.out.println("✓✓✓ TROUVÉ avec PreparedStatement: ID=" + room.id + ", Name='" + room.name + "'");
                rs.close();
                stmt.close();
                return room;
            }
            rs.close();
            stmt.close();
            System.out.println("  ✗ Non trouvé avec PreparedStatement nom exact");
            
            // Test 3: LOWER
            System.out.println("\n[TEST 3] PreparedStatement LOWER:");
            query = "SELECT id, name, description, creator_id FROM chatrooms WHERE LOWER(name) = ?";
            stmt = connection.prepareStatement(query);
            String lowerName = trimmedName.toLowerCase();
            stmt.setString(1, lowerName);
            System.out.println("SQL: " + query);
            System.out.println("Paramètre: '" + lowerName + "'");
            rs = stmt.executeQuery();
            if (rs.next()) {
                Chatroom room = new Chatroom(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("creator_id")
                );
                System.out.println("✓✓✓ TROUVÉ avec LOWER: ID=" + room.id + ", Name='" + room.name + "'");
                rs.close();
                stmt.close();
                return room;
            }
            rs.close();
            stmt.close();
            System.out.println("  ✗ Non trouvé avec LOWER");
            
            // Test 4: LIKE
            System.out.println("\n[TEST 4] LIKE:");
            query = "SELECT id, name, description, creator_id FROM chatrooms WHERE name LIKE ?";
            stmt = connection.prepareStatement(query);
            stmt.setString(1, "%" + trimmedName + "%");
            rs = stmt.executeQuery();
            int likeCount = 0;
            while (rs.next()) {
                likeCount++;
                System.out.println("  Room avec LIKE: ID=" + rs.getInt("id") + ", Name='" + rs.getString("name") + "'");
            }
            rs.close();
            stmt.close();
            if (likeCount == 0) {
                System.out.println("  ✗ Aucune room trouvée même avec LIKE");
            }
            
            System.out.println("\n✗✗✗ ÉCHEC TOTAL - Aucune chatroom trouvée avec le nom: '" + trimmedName + "'");
            System.out.println("╚════════════════════════════════════════════╝\n");
            
        } catch (SQLException e) {
            System.err.println("\n✗✗✗ ERREUR SQL CRITIQUE:");
            System.err.println("   Message: " + e.getMessage());
            System.err.println("   SQLState: " + e.getSQLState());
            System.err.println("   ErrorCode: " + e.getErrorCode());
            e.printStackTrace();
            System.err.println("╚════════════════════════════════════════════╝\n");
        }
        return null;
    }
    
    /**
     * Méthode de debug pour lister toutes les chatrooms
     */
    private void debugListAllChatrooms() {
        if (connection == null) {
            System.err.println("ERREUR: Pas de connexion pour lister les chatrooms");
            return;
        }
        
        try {
            String query = "SELECT id, name, description, creator_id, is_active FROM chatrooms";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            System.out.println("========================================");
            System.out.println("TOUTES LES CHATROOMS DANS LA BASE:");
            System.out.println("========================================");
            boolean found = false;
            while (rs.next()) {
                found = true;
                String name = rs.getString("name");
                String nameLower = name != null ? name.toLowerCase() : "NULL";
                Object isActive = rs.getObject("is_active");
                String isActiveStr = "NULL";
                if (isActive != null) {
                    if (isActive instanceof Boolean) {
                        isActiveStr = ((Boolean) isActive).toString();
                    } else if (isActive instanceof Number) {
                        isActiveStr = String.valueOf(((Number) isActive).intValue());
                    } else {
                        isActiveStr = isActive.toString();
                    }
                }
                
                System.out.println("  ID: " + rs.getInt("id") + 
                                 " | Name: '" + name + "'" +
                                 " | Name(lower): '" + nameLower + "'" +
                                 " | is_active: " + isActiveStr +
                                 " | Creator: " + rs.getInt("creator_id"));
            }
            if (!found) {
                System.out.println("  ❌ AUCUNE CHATROOM dans la base de données !");
            }
            System.out.println("========================================");
        } catch (SQLException e) {
            System.err.println("ERREUR SQL lors du debug: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Crée une demande d'adhésion à une chatroom
     */
    public boolean createJoinRequest(int userId, int chatroomId) {
        try {
            // Vérifier s'il n'y a pas déjà une demande en attente
            String checkQuery = "SELECT id FROM join_requests WHERE user_id = ? AND chatroom_id = ? AND status = 'pending'";
            PreparedStatement checkStmt = connection.prepareStatement(checkQuery);
            checkStmt.setInt(1, userId);
            checkStmt.setInt(2, chatroomId);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                System.out.println("Une demande en attente existe déjà");
                return false; // Demande déjà existante
            }
            
            // Créer la demande
            String query = "INSERT INTO join_requests (chatroom_id, user_id, status) VALUES (?, ?, 'pending')";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, chatroomId);
            stmt.setInt(2, userId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur de création de demande d'adhésion : " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Récupère les demandes d'adhésion en attente pour une chatroom
     */
    public java.util.List<JoinRequest> getPendingJoinRequests(int chatroomId) {
        java.util.List<JoinRequest> requests = new java.util.ArrayList<>();
        try {
            String query = "SELECT jr.id, jr.user_id, jr.chatroom_id, jr.requested_at, u.username, u.email " +
                          "FROM join_requests jr " +
                          "JOIN users u ON jr.user_id = u.id " +
                          "WHERE jr.chatroom_id = ? AND jr.status = 'pending' " +
                          "ORDER BY jr.requested_at ASC";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, chatroomId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                requests.add(new JoinRequest(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getInt("chatroom_id"),
                    rs.getString("username"),
                    rs.getTimestamp("requested_at")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erreur de récupération des demandes : " + e.getMessage());
        }
        return requests;
    }
    
    /**
     * Accepte une demande d'adhésion
     */
    public boolean acceptJoinRequest(int requestId, int chatroomId, int userId) {
        try {
            connection.setAutoCommit(false);
            
            // Mettre à jour le statut de la demande
            String updateQuery = "UPDATE join_requests SET status = 'accepted', responded_at = CURRENT_TIMESTAMP WHERE id = ?";
            PreparedStatement updateStmt = connection.prepareStatement(updateQuery);
            updateStmt.setInt(1, requestId);
            updateStmt.executeUpdate();
            
            // Ajouter l'utilisateur à la chatroom
            String joinQuery = "INSERT INTO user_chatrooms (user_id, chatroom_id) VALUES (?, ?) " +
                              "ON DUPLICATE KEY UPDATE joined_at = CURRENT_TIMESTAMP";
            PreparedStatement joinStmt = connection.prepareStatement(joinQuery);
            joinStmt.setInt(1, userId);
            joinStmt.setInt(2, chatroomId);
            joinStmt.executeUpdate();
            
            connection.commit();
            connection.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            try {
                connection.rollback();
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                System.err.println("Erreur de rollback : " + ex.getMessage());
            }
            System.err.println("Erreur d'acceptation de demande : " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Refuse une demande d'adhésion
     */
    public boolean rejectJoinRequest(int requestId) {
        try {
            String query = "UPDATE join_requests SET status = 'rejected', responded_at = CURRENT_TIMESTAMP WHERE id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, requestId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur de refus de demande : " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Classe pour représenter une demande d'adhésion
     */
    public static class JoinRequest {
        public int id;
        public int userId;
        public int chatroomId;
        public String username;
        public java.sql.Timestamp requestedAt;
        
        public JoinRequest(int id, int userId, int chatroomId, String username, java.sql.Timestamp requestedAt) {
            this.id = id;
            this.userId = userId;
            this.chatroomId = chatroomId;
            this.username = username;
            this.requestedAt = requestedAt;
        }
    }
    
    /**
     * Sauvegarde un message dans la base de données
     */
    public void saveMessage(int chatroomId, int userId, String messageType, String content) {
        try {
            String query = "INSERT INTO messages (chatroom_id, user_id, message_type, content) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, chatroomId);
            stmt.setInt(2, userId);
            stmt.setString(3, messageType);
            stmt.setString(4, content);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur de sauvegarde de message : " + e.getMessage());
        }
    }
    
    /**
     * Récupère tous les messages d'une chatroom depuis la base de données
     * Retourne une liste de Message triés par date (plus ancien en premier)
     */
    public java.util.List<Message> getMessages(int chatroomId) {
        java.util.List<Message> messages = new java.util.ArrayList<>();
        if (connection == null) {
            System.err.println("ERREUR: Pas de connexion pour getMessages");
            return messages;
        }
        
        try {
            String query = "SELECT m.id, m.chatroom_id, m.user_id, m.message_type, m.content, m.created_at, u.username " +
                          "FROM messages m " +
                          "JOIN users u ON m.user_id = u.id " +
                          "WHERE m.chatroom_id = ? " +
                          "ORDER BY m.created_at ASC";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, chatroomId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                messages.add(new Message(
                    rs.getInt("id"),
                    rs.getInt("chatroom_id"),
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("message_type"),
                    rs.getString("content"),
                    rs.getTimestamp("created_at")
                ));
            }
            
            System.out.println("Récupéré " + messages.size() + " messages pour la chatroom " + chatroomId);
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Erreur de récupération des messages : " + e.getMessage());
            e.printStackTrace();
        }
        return messages;
    }
    
    private void updateLastLogin(int userId) {
        try {
            String query = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            // Ignorer les erreurs de mise à jour
        }
    }
    
    private void addUserToChatroom(int userId, int chatroomId) {
        try {
            String query = "INSERT INTO user_chatrooms (user_id, chatroom_id) VALUES (?, ?) " +
                          "ON DUPLICATE KEY UPDATE joined_at = CURRENT_TIMESTAMP";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.setInt(2, chatroomId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur d'ajout à la chatroom : " + e.getMessage());
        }
    }
    
    /**
     * Récupère la liste des membres d'une chatroom
     */
    public java.util.List<ChatroomMember> getChatroomMembers(int chatroomId) {
        java.util.List<ChatroomMember> members = new java.util.ArrayList<>();
        if (connection == null) {
            System.err.println("ERREUR: Pas de connexion pour getChatroomMembers");
            return members;
        }
        
        try {
            // Vérifier d'abord si la colonne is_admin existe
            boolean hasAdminColumn = false;
            try {
                String checkColumnQuery = "SHOW COLUMNS FROM user_chatrooms LIKE 'is_admin'";
                PreparedStatement checkStmt = connection.prepareStatement(checkColumnQuery);
                ResultSet checkRs = checkStmt.executeQuery();
                hasAdminColumn = checkRs.next();
                checkRs.close();
                checkStmt.close();
            } catch (SQLException e) {
                System.out.println("Vérification colonne is_admin: " + e.getMessage());
            }
            
            String query;
            if (hasAdminColumn) {
                query = "SELECT u.id, u.username, u.email, uc.joined_at, c.creator_id, " +
                       "COALESCE(uc.is_admin, FALSE) as is_admin " +
                       "FROM user_chatrooms uc " +
                       "JOIN users u ON uc.user_id = u.id " +
                       "JOIN chatrooms c ON uc.chatroom_id = c.id " +
                       "WHERE uc.chatroom_id = ? " +
                       "ORDER BY uc.joined_at ASC";
            } else {
                // Si la colonne n'existe pas, on l'ignore
                query = "SELECT u.id, u.username, u.email, uc.joined_at, c.creator_id " +
                       "FROM user_chatrooms uc " +
                       "JOIN users u ON uc.user_id = u.id " +
                       "JOIN chatrooms c ON uc.chatroom_id = c.id " +
                       "WHERE uc.chatroom_id = ? " +
                       "ORDER BY uc.joined_at ASC";
            }
            
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, chatroomId);
            System.out.println("=== GET CHATROOM MEMBERS ===");
            System.out.println("Chatroom ID: " + chatroomId);
            System.out.println("Query: " + query);
            ResultSet rs = stmt.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                count++;
                boolean isCreator = rs.getInt("creator_id") == rs.getInt("id");
                boolean isAdmin = false;
                if (hasAdminColumn) {
                    try {
                        isAdmin = rs.getBoolean("is_admin") || isCreator;
                    } catch (SQLException e) {
                        isAdmin = isCreator; // Si erreur, seul le créateur est admin
                    }
                } else {
                    isAdmin = isCreator; // Si la colonne n'existe pas, seul le créateur est admin
                }
                
                System.out.println("Membre trouvé: ID=" + rs.getInt("id") + 
                                 ", Username=" + rs.getString("username") + 
                                 ", Creator=" + isCreator + 
                                 ", Admin=" + isAdmin);
                
                members.add(new ChatroomMember(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getTimestamp("joined_at"),
                    isCreator,
                    isAdmin
                ));
            }
            
            System.out.println("Total membres trouvés: " + count);
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Erreur de récupération des membres : " + e.getMessage());
            e.printStackTrace();
        }
        return members;
    }
    
    /**
     * Vérifie si un utilisateur est admin d'une chatroom (créateur ou is_admin = true)
     */
    public boolean isChatroomAdmin(int userId, int chatroomId) {
        if (connection == null) {
            return false;
        }
        
        try {
            // Le créateur est toujours admin
            if (isChatroomCreator(userId, chatroomId)) {
                return true;
            }
            
            // Vérifier si is_admin = true
            String query = "SELECT COALESCE(uc.is_admin, FALSE) as is_admin " +
                          "FROM user_chatrooms uc " +
                          "WHERE uc.user_id = ? AND uc.chatroom_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.setInt(2, chatroomId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                boolean isAdmin = rs.getBoolean("is_admin");
                rs.close();
                stmt.close();
                return isAdmin;
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Erreur de vérification admin : " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Promeut un membre en admin d'une chatroom
     */
    public boolean promoteToAdmin(int chatroomId, int memberUserId, int creatorId) {
        if (connection == null) {
            System.err.println("ERREUR: Pas de connexion pour promoteToAdmin");
            return false;
        }
        
        try {
            // Vérifier que l'utilisateur à promouvoir n'est pas le créateur (déjà admin)
            if (memberUserId == creatorId) {
                System.err.println("Le créateur est déjà admin");
                return false;
            }
            
            // Vérifier que le membre existe dans la chatroom
            if (!isUserInChatroom(memberUserId, chatroomId)) {
                System.err.println("L'utilisateur n'est pas membre de cette chatroom");
                return false;
            }
            
            String query = "UPDATE user_chatrooms SET is_admin = TRUE WHERE user_id = ? AND chatroom_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, memberUserId);
            stmt.setInt(2, chatroomId);
            
            int result = stmt.executeUpdate();
            stmt.close();
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Erreur de promotion en admin : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Supprime un membre d'une chatroom (ne peut pas supprimer le créateur)
     */
    public boolean removeMemberFromChatroom(int chatroomId, int memberUserId, int creatorId) {
        if (connection == null) {
            System.err.println("ERREUR: Pas de connexion pour removeMemberFromChatroom");
            return false;
        }
        
        try {
            // Vérifier que l'utilisateur à supprimer n'est pas le créateur
            if (memberUserId == creatorId) {
                System.err.println("Impossible de supprimer le créateur de la chatroom");
                return false;
            }
            
            // Vérifier que l'utilisateur est bien membre de la chatroom
            if (!isUserInChatroom(memberUserId, chatroomId)) {
                System.err.println("L'utilisateur n'est pas membre de cette chatroom");
                return false;
            }
            
            String query = "DELETE FROM user_chatrooms WHERE user_id = ? AND chatroom_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, memberUserId);
            stmt.setInt(2, chatroomId);
            
            int result = stmt.executeUpdate();
            stmt.close();
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Erreur de suppression du membre : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return password; // Fallback si SHA-256 n'est pas disponible
        }
    }
    
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Erreur de fermeture de connexion : " + e.getMessage());
        }
    }
    
    // Classes internes pour représenter les données
    public static class User {
        public final int id;
        public final String username;
        public final String email;
        
        public User(int id, String username, String email) {
            this.id = id;
            this.username = username;
            this.email = email;
        }
    }
    
    public static class Chatroom {
        public final int id;
        public final String name;
        public final String description;
        public final int creatorId;
        
        public Chatroom(int id, String name, String description, int creatorId) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.creatorId = creatorId;
        }
    }
    
    /**
     * Classe pour représenter un message
     */
    public static class Message {
        public final int id;
        public final int chatroomId;
        public final int userId;
        public final String username;
        public final String messageType;
        public final String content;
        public final java.sql.Timestamp createdAt;
        
        public Message(int id, int chatroomId, int userId, String username, String messageType, String content, java.sql.Timestamp createdAt) {
            this.id = id;
            this.chatroomId = chatroomId;
            this.userId = userId;
            this.username = username;
            this.messageType = messageType;
            this.content = content;
            this.createdAt = createdAt;
        }
    }
    
    /**
     * Classe pour représenter un membre d'une chatroom
     */
    public static class ChatroomMember {
        public final int userId;
        public final String username;
        public final String email;
        public final java.sql.Timestamp joinedAt;
        public final boolean isCreator;
        public final boolean isAdmin;
        
        public ChatroomMember(int userId, String username, String email, java.sql.Timestamp joinedAt, boolean isCreator, boolean isAdmin) {
            this.userId = userId;
            this.username = username;
            this.email = email;
            this.joinedAt = joinedAt;
            this.isCreator = isCreator;
            this.isAdmin = isAdmin;
        }
    }
}

