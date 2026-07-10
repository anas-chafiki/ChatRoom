// Script Java simple pour tester la connexion à la base de données
// Compilez et exécutez: javac test_connection.java && java test_connection

import java.sql.*;

public class test_connection {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/chat_room_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    
    public static void main(String[] args) {
        try {
            System.out.println("Test de connexion à MySQL...");
            System.out.println("URL: " + DB_URL);
            System.out.println("User: " + DB_USER);
            
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            
            System.out.println("✓ Connexion réussie !");
            
            // Lister les tables
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(null, null, "%", null);
            
            System.out.println("\nTables dans la base de données:");
            while (tables.next()) {
                System.out.println("  - " + tables.getString("TABLE_NAME"));
            }
            tables.close();
            
            // Lister les chatrooms
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, name, creator_id FROM chatrooms");
            
            System.out.println("\nChatrooms:");
            int count = 0;
            while (rs.next()) {
                count++;
                System.out.println("  ID: " + rs.getInt("id") + 
                                 ", Name: '" + rs.getString("name") + "'" +
                                 ", Creator: " + rs.getInt("creator_id"));
            }
            
            if (count == 0) {
                System.out.println("  (Aucune chatroom)");
            }
            
            rs.close();
            stmt.close();
            conn.close();
            
            System.out.println("\n✓ Test terminé avec succès !");
        } catch (Exception e) {
            System.err.println("✗ Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

