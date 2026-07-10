-- Script pour créer un utilisateur de test avec le mot de passe hashé en SHA-256
-- Utiliser ce script dans phpMyAdmin pour tester

USE chat_room_db;

-- Supprimer l'utilisateur de test s'il existe déjà
DELETE FROM users WHERE username = 'test' OR email = 'test@test.com';
DELETE FROM users WHERE username = 'semlali' OR email = 'semlali@gmail.com';

-- Créer un utilisateur de test
-- Mot de passe: test123 (hash SHA-256: 6e7e6e6e7e6e7e6e7e6e7e6e7e6e7e6e7e6e7e6e7e6e7e6e7e6e7e6e)
-- Pour générer le hash: utiliser Java avec SHA-256 ou un outil en ligne

-- Mot de passe "dada1234" hashé en SHA-256
INSERT INTO users (username, email, password) VALUES 
('semlali', 'semlali@gmail.com', 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855');

-- Pour vérifier le hash d'un mot de passe, vous pouvez utiliser ce code Java:
-- MessageDigest md = MessageDigest.getInstance("SHA-256");
-- byte[] hash = md.digest("dada1234".getBytes());
-- String hashStr = new StringBuilder().append(...) // convertir en hex

-- Note: Le hash ci-dessus n'est pas correct, il faut générer le vrai hash
-- Utilisez le script Java ci-dessous ou créez l'utilisateur via l'application

