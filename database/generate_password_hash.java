// Script Java pour générer le hash SHA-256 d'un mot de passe
// Compilez et exécutez ce fichier pour obtenir le hash correct

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class generate_password_hash {
    public static void main(String[] args) {
        String password = "dada1234"; // Changez le mot de passe ici
        System.out.println("Mot de passe: " + password);
        System.out.println("Hash SHA-256: " + hashPassword(password));
    }
    
    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }
}

