-- Script pour créer l'utilisateur semlali avec le mot de passe "dada1234"
-- Le hash SHA-256 de "dada1234" est calculé par l'application Java
-- Pour créer l'utilisateur, utilisez l'application (créer un compte)

USE chat_room_db;

-- IMPORTANT: Ne pas insérer directement ici car le hash doit être généré par Java
-- Utilisez plutôt l'application pour créer le compte

-- Si vous voulez créer un utilisateur de test manuellement, vous devez:
-- 1. Lancer un script Java pour générer le hash SHA-256 du mot de passe
-- 2. Insérer avec le hash généré

-- Exemple de script Java pour générer le hash:
-- String password = "dada1234";
-- MessageDigest md = MessageDigest.getInstance("SHA-256");
-- byte[] hash = md.digest(password.getBytes());
-- String hashStr = convertir en hexadécimal

-- Pour créer l'utilisateur semlali avec le mot de passe "dada1234":
-- 1. Lancez l'application ChatClient
-- 2. Cliquez sur "Créer un compte"
-- 3. Entrez:
--    - Username: semlali (ou n'importe quel nom)
--    - Email: semlali@gmail.com
--    - Password: dada1234
-- 4. Le compte sera créé automatiquement avec le bon hash

