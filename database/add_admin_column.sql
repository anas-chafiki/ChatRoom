-- Ajouter la colonne is_admin à la table user_chatrooms
USE chat_room_db;

ALTER TABLE user_chatrooms 
ADD COLUMN is_admin BOOLEAN DEFAULT FALSE AFTER chatroom_id;

-- Mettre à jour les index si nécessaire
-- Les créateurs sont automatiquement considérés comme admins, mais on peut les marquer explicitement
-- (Le créateur est déjà identifié par creator_id dans la table chatrooms)
