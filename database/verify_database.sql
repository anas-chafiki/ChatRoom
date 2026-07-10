-- Script de vérification de la base de données
-- Exécuter ce script dans phpMyAdmin pour vérifier que tout est correct

USE chat_room_db;

-- 1. Vérifier que la base de données existe
SELECT DATABASE() AS 'Base de données actuelle';

-- 2. Vérifier que toutes les tables existent
SHOW TABLES;

-- 3. Vérifier la structure de la table chatrooms
DESCRIBE chatrooms;

-- 4. Vérifier toutes les chatrooms avec leurs noms exacts
SELECT 
    id, 
    name, 
    LENGTH(name) AS name_length,
    HEX(name) AS name_hex,
    LOWER(name) AS name_lower,
    description,
    creator_id, 
    is_active,
    created_at
FROM chatrooms;

-- 5. Test de recherche avec différents formats
-- Test 1: Nom exact
SELECT * FROM chatrooms WHERE name = 'wac';

-- Test 2: Insensible à la casse
SELECT * FROM chatrooms WHERE LOWER(name) = LOWER('wac');

-- Test 3: Avec LIKE
SELECT * FROM chatrooms WHERE name LIKE '%wac%';

-- 6. Vérifier les utilisateurs
SELECT id, username, email FROM users;

-- 7. Vérifier les membres des rooms
SELECT 
    uc.user_id,
    u.username,
    uc.chatroom_id,
    c.name AS chatroom_name
FROM user_chatrooms uc
JOIN users u ON uc.user_id = u.id
JOIN chatrooms c ON uc.chatroom_id = c.id;

-- 8. Vérifier les demandes d'adhésion
SELECT * FROM join_requests;

