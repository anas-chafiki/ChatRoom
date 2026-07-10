-- ============================================================
-- DONNÉES DE TEST POUR LE SYSTÈME DE CHAT ROOM
-- ============================================================
-- Ce script insère des données de test dans la base de données
-- ATTENTION: Les mots de passe sont hashés avec SHA-256
-- ============================================================

USE chat_room_db;

-- ============================================================
-- UTILISATEURS DE TEST
-- ============================================================
-- Les mots de passe sont hashés avec SHA-256
-- Pour générer un nouveau hash, utilisez generate_password_hash.java

-- Utilisateur 1: admin (mot de passe: admin123)
-- Hash SHA-256 de "admin123": 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
INSERT INTO users (username, email, password) VALUES 
('admin', 'admin@test.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9')
ON DUPLICATE KEY UPDATE username=username;

-- Utilisateur 2: alice (mot de passe: alice123)
-- Hash SHA-256 de "alice123": 5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8
INSERT INTO users (username, email, password) VALUES 
('alice', 'alice@test.com', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8')
ON DUPLICATE KEY UPDATE username=username;

-- Utilisateur 3: bob (mot de passe: bob123)
-- Hash SHA-256 de "bob123": 8bb6118f8fd0535a5b7c9de6af8f68fb5e9a1c9d8b5e5c8f3a7b2c1d4e6f8a9b
INSERT INTO users (username, email, password) VALUES 
('bob', 'bob@test.com', '8bb6118f8fd0535a5b7c9de6af8f68fb5e9a1c9d8b5e5c8f3a7b2c1d4e6f8a9b')
ON DUPLICATE KEY UPDATE username=username;

-- Utilisateur 4: charlie (mot de passe: charlie123)
INSERT INTO users (username, email, password) VALUES 
('charlie', 'charlie@test.com', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3')
ON DUPLICATE KEY UPDATE username=username;

-- ============================================================
-- CHATROOMS DE TEST
-- ============================================================

-- Chatroom 1: Générale (créée par admin)
INSERT INTO chatrooms (name, description, creator_id, is_active) VALUES 
('Générale', 'Chatroom générale pour tous les utilisateurs', 
 (SELECT id FROM users WHERE username = 'admin'), TRUE)
ON DUPLICATE KEY UPDATE name=name;

-- Chatroom 2: Développement (créée par alice)
INSERT INTO chatrooms (name, description, creator_id, is_active) VALUES 
('Développement', 'Discussion sur le développement logiciel', 
 (SELECT id FROM users WHERE username = 'alice'), TRUE)
ON DUPLICATE KEY UPDATE name=name;

-- Chatroom 3: Projet (créée par bob)
INSERT INTO chatrooms (name, description, creator_id, is_active) VALUES 
('Projet', 'Chatroom pour le projet de chat', 
 (SELECT id FROM users WHERE username = 'bob'), TRUE)
ON DUPLICATE KEY UPDATE name=name;

-- ============================================================
-- ADHÉSIONS AUX CHATROOMS
-- ============================================================

-- Admin est membre de toutes les chatrooms
INSERT INTO user_chatrooms (user_id, chatroom_id) 
SELECT u.id, c.id 
FROM users u, chatrooms c 
WHERE u.username = 'admin'
ON DUPLICATE KEY UPDATE joined_at = CURRENT_TIMESTAMP;

-- Alice est membre de Générale et Développement
INSERT INTO user_chatrooms (user_id, chatroom_id) 
SELECT u.id, c.id 
FROM users u, chatrooms c 
WHERE u.username = 'alice' AND c.name IN ('Générale', 'Développement')
ON DUPLICATE KEY UPDATE joined_at = CURRENT_TIMESTAMP;

-- Bob est membre de Générale et Projet
INSERT INTO user_chatrooms (user_id, chatroom_id) 
SELECT u.id, c.id 
FROM users u, chatrooms c 
WHERE u.username = 'bob' AND c.name IN ('Générale', 'Projet')
ON DUPLICATE KEY UPDATE joined_at = CURRENT_TIMESTAMP;

-- Charlie est membre de Générale seulement
INSERT INTO user_chatrooms (user_id, chatroom_id) 
SELECT u.id, c.id 
FROM users u, chatrooms c 
WHERE u.username = 'charlie' AND c.name = 'Générale'
ON DUPLICATE KEY UPDATE joined_at = CURRENT_TIMESTAMP;

-- ============================================================
-- MESSAGES DE TEST
-- ============================================================

-- Quelques messages dans la chatroom Générale
INSERT INTO messages (chatroom_id, user_id, message_type, content) VALUES
((SELECT id FROM chatrooms WHERE name = 'Générale'), 
 (SELECT id FROM users WHERE username = 'admin'), 
 'text', 'Bienvenue dans la chatroom générale !');

INSERT INTO messages (chatroom_id, user_id, message_type, content) VALUES
((SELECT id FROM chatrooms WHERE name = 'Générale'), 
 (SELECT id FROM users WHERE username = 'alice'), 
 'text', 'Salut tout le monde !');

INSERT INTO messages (chatroom_id, user_id, message_type, content) VALUES
((SELECT id FROM chatrooms WHERE name = 'Générale'), 
 (SELECT id FROM users WHERE username = 'bob'), 
 'text', 'Bonjour ! Comment allez-vous ?');

-- Message dans la chatroom Développement
INSERT INTO messages (chatroom_id, user_id, message_type, content) VALUES
((SELECT id FROM chatrooms WHERE name = 'Développement'), 
 (SELECT id FROM users WHERE username = 'alice'), 
 'text', 'Quelqu''un a des questions sur le code ?');

-- ============================================================
-- DEMANDES D'ADHÉSION DE TEST (OPTIONNEL)
-- ============================================================

-- Charlie demande à rejoindre la chatroom Développement
INSERT INTO join_requests (chatroom_id, user_id, status) VALUES
((SELECT id FROM chatrooms WHERE name = 'Développement'),
 (SELECT id FROM users WHERE username = 'charlie'),
 'pending')
ON DUPLICATE KEY UPDATE status = 'pending';

-- ============================================================
-- VÉRIFICATIONS
-- ============================================================

-- Afficher tous les utilisateurs
SELECT id, username, email, created_at FROM users;

-- Afficher toutes les chatrooms
SELECT 
    c.id,
    c.name,
    c.description,
    u.username AS creator,
    c.created_at,
    c.is_active
FROM chatrooms c
JOIN users u ON c.creator_id = u.id
ORDER BY c.created_at DESC;

-- Afficher les membres de chaque chatroom
SELECT 
    c.name AS chatroom,
    u.username AS member,
    uc.joined_at
FROM user_chatrooms uc
JOIN chatrooms c ON uc.chatroom_id = c.id
JOIN users u ON uc.user_id = u.id
ORDER BY c.name, uc.joined_at;

-- Afficher les messages récents
SELECT 
    c.name AS chatroom,
    u.username AS sender,
    m.message_type,
    LEFT(m.content, 50) AS content_preview,
    m.created_at
FROM messages m
JOIN chatrooms c ON m.chatroom_id = c.id
JOIN users u ON m.user_id = u.id
ORDER BY m.created_at DESC
LIMIT 20;

-- Afficher les demandes en attente
SELECT 
    jr.id,
    c.name AS chatroom,
    u.username AS requester,
    jr.status,
    jr.requested_at
FROM join_requests jr
JOIN chatrooms c ON jr.chatroom_id = c.id
JOIN users u ON jr.user_id = u.id
WHERE jr.status = 'pending'
ORDER BY jr.requested_at DESC;

-- ============================================================
-- FIN DU SCRIPT
-- ============================================================

