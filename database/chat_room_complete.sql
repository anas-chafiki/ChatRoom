-- ============================================================
-- BASE DE DONNÉES COMPLÈTE POUR LE SYSTÈME DE CHAT ROOM
-- ============================================================
-- Ce script crée toute la structure de la base de données
-- nécessaire pour le fonctionnement du système de chat.
-- ============================================================

-- Création de la base de données
CREATE DATABASE IF NOT EXISTS chat_room_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE chat_room_db;

-- ============================================================
-- TABLE: users
-- Description: Stocke les informations des utilisateurs
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL COMMENT 'Nom d''utilisateur unique',
    email VARCHAR(100) UNIQUE NOT NULL COMMENT 'Adresse email unique',
    password VARCHAR(255) NOT NULL COMMENT 'Mot de passe hashé (SHA-256)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Date de création du compte',
    last_login TIMESTAMP NULL COMMENT 'Date de dernière connexion',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_last_login (last_login)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Table des utilisateurs du système';

-- ============================================================
-- TABLE: chatrooms
-- Description: Stocke les informations des chatrooms
-- ============================================================
CREATE TABLE IF NOT EXISTS chatrooms (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT 'Nom de la chatroom',
    description TEXT COMMENT 'Description de la chatroom',
    creator_id INT NOT NULL COMMENT 'ID du créateur de la chatroom',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Date de création',
    is_active BOOLEAN DEFAULT TRUE COMMENT 'Statut actif/inactif de la chatroom',
    FOREIGN KEY (creator_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_name (name),
    INDEX idx_creator (creator_id),
    INDEX idx_is_active (is_active),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Table des chatrooms';

-- ============================================================
-- TABLE: user_chatrooms
-- Description: Table de liaison entre utilisateurs et chatrooms
-- Permet de savoir quels utilisateurs sont membres de quelles chatrooms
-- ============================================================
CREATE TABLE IF NOT EXISTS user_chatrooms (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL COMMENT 'ID de l''utilisateur',
    chatroom_id INT NOT NULL COMMENT 'ID de la chatroom',
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Date d''adhésion à la chatroom',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (chatroom_id) REFERENCES chatrooms(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_chatroom (user_id, chatroom_id) COMMENT 'Un utilisateur ne peut être qu''une fois dans une chatroom',
    INDEX idx_user (user_id),
    INDEX idx_chatroom (chatroom_id),
    INDEX idx_joined_at (joined_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Table de liaison utilisateurs-chatrooms';

-- ============================================================
-- TABLE: messages
-- Description: Stocke tous les messages envoyés dans les chatrooms
-- Supporte les messages texte, image et audio
-- ============================================================
CREATE TABLE IF NOT EXISTS messages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    chatroom_id INT NOT NULL COMMENT 'ID de la chatroom où le message a été envoyé',
    user_id INT NOT NULL COMMENT 'ID de l''utilisateur qui a envoyé le message',
    message_type ENUM('text', 'image', 'audio') DEFAULT 'text' COMMENT 'Type de message',
    content TEXT NOT NULL COMMENT 'Contenu du message (texte ou Base64 pour images/audio)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Date et heure d''envoi',
    FOREIGN KEY (chatroom_id) REFERENCES chatrooms(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_chatroom (chatroom_id),
    INDEX idx_user (user_id),
    INDEX idx_message_type (message_type),
    INDEX idx_created_at (created_at),
    INDEX idx_chatroom_created (chatroom_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Table des messages';

-- ============================================================
-- TABLE: join_requests
-- Description: Gère les demandes d'adhésion aux chatrooms
-- Permet aux utilisateurs de demander à rejoindre une chatroom
-- et aux créateurs d'accepter ou refuser ces demandes
-- ============================================================
CREATE TABLE IF NOT EXISTS join_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    chatroom_id INT NOT NULL COMMENT 'ID de la chatroom concernée',
    user_id INT NOT NULL COMMENT 'ID de l''utilisateur qui fait la demande',
    status ENUM('pending', 'accepted', 'rejected') DEFAULT 'pending' COMMENT 'Statut de la demande',
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Date de la demande',
    responded_at TIMESTAMP NULL COMMENT 'Date de la réponse (acceptation/refus)',
    FOREIGN KEY (chatroom_id) REFERENCES chatrooms(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_pending_request (chatroom_id, user_id, status) COMMENT 'Une seule demande en attente par utilisateur et chatroom',
    INDEX idx_chatroom (chatroom_id),
    INDEX idx_user (user_id),
    INDEX idx_status (status),
    INDEX idx_requested_at (requested_at),
    INDEX idx_chatroom_status (chatroom_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Table des demandes d''adhésion aux chatrooms';

-- ============================================================
-- DONNÉES DE TEST (OPTIONNEL)
-- ============================================================

-- Insérer un utilisateur de test
-- Note: Le mot de passe doit être hashé avec SHA-256
-- Pour "test123", le hash SHA-256 est: 
-- ecd71870d1963316a97e3ac3408c9835ad8cf0f3c1bc703527c30265534f75ae
-- Mais le système utilise SHA-256, donc vous devrez générer le hash vous-même
-- ou utiliser la méthode hashPassword() de DatabaseManager

-- Exemple d'insertion (décommentez si nécessaire):
-- INSERT INTO users (username, email, password) VALUES 
-- ('admin', 'admin@test.com', 'hash_sha256_du_mot_de_passe')
-- ON DUPLICATE KEY UPDATE username=username;

-- ============================================================
-- VÉRIFICATIONS
-- ============================================================

-- Vérifier que toutes les tables ont été créées
SELECT 
    TABLE_NAME AS 'Table',
    TABLE_ROWS AS 'Nombre de lignes',
    CREATE_TIME AS 'Date de création'
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'chat_room_db'
ORDER BY TABLE_NAME;

-- Afficher la structure de chaque table
SHOW TABLES;

-- ============================================================
-- REQUÊTES UTILES POUR LA MAINTENANCE
-- ============================================================

-- Compter le nombre d'utilisateurs
-- SELECT COUNT(*) AS total_users FROM users;

-- Compter le nombre de chatrooms
-- SELECT COUNT(*) AS total_chatrooms FROM chatrooms;

-- Compter le nombre de messages
-- SELECT COUNT(*) AS total_messages FROM messages;

-- Compter les demandes en attente
-- SELECT COUNT(*) AS pending_requests FROM join_requests WHERE status = 'pending';

-- Lister toutes les chatrooms avec leur créateur
-- SELECT 
--     c.id,
--     c.name,
--     c.description,
--     u.username AS creator,
--     c.created_at,
--     c.is_active
-- FROM chatrooms c
-- JOIN users u ON c.creator_id = u.id
-- ORDER BY c.created_at DESC;

-- Lister les membres d'une chatroom spécifique (remplacer X par l'ID)
-- SELECT 
--     u.id,
--     u.username,
--     u.email,
--     uc.joined_at
-- FROM user_chatrooms uc
-- JOIN users u ON uc.user_id = u.id
-- WHERE uc.chatroom_id = X
-- ORDER BY uc.joined_at;

-- Lister les messages récents d'une chatroom (remplacer X par l'ID)
-- SELECT 
--     m.id,
--     u.username,
--     m.message_type,
--     LEFT(m.content, 100) AS content_preview,
--     m.created_at
-- FROM messages m
-- JOIN users u ON m.user_id = u.id
-- WHERE m.chatroom_id = X
-- ORDER BY m.created_at DESC
-- LIMIT 50;

-- ============================================================
-- FIN DU SCRIPT
-- ============================================================

