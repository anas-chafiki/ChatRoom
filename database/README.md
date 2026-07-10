# Base de données Chat Room

## Installation

1. **Démarrer XAMPP**
   - Lancer XAMPP Control Panel
   - Démarrer Apache et MySQL

2. **Accéder à phpMyAdmin**
   - Ouvrir un navigateur
   - Aller à : http://localhost/phpmyadmin

3. **Importer la base de données**
   - Cliquer sur "Importer" dans phpMyAdmin
   - Sélectionner le fichier `chat_room.sql`
   - Cliquer sur "Exécuter"

   OU

   - Créer une nouvelle base de données nommée `chat_room_db`
   - Copier-coller le contenu de `chat_room.sql` dans l'onglet SQL
   - Exécuter

## Informations de connexion

- **Nom de la base de données** : `chat_room_db`
- **Hôte** : `localhost`
- **Port** : `3306`
- **Utilisateur** : `root` (par défaut XAMPP)
- **Mot de passe** : `` (vide par défaut XAMPP)

## Structure de la base de données

- **users** : Table des utilisateurs
- **chatrooms** : Table des chatrooms
- **user_chatrooms** : Table de liaison utilisateurs-chatrooms
- **messages** : Table des messages

## Configuration dans le code

Les informations de connexion sont dans `ChatServer.java` :
```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/chat_room_db";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "";
```

