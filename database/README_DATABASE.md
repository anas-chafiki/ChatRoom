# Base de Données - Système de Chat Room

Ce dossier contient tous les scripts SQL nécessaires pour créer et configurer la base de données du système de chat.

## 📁 Fichiers disponibles

### 1. `chat_room_complete.sql` ⭐ **RECOMMANDÉ**
**Script principal complet** - Crée toute la structure de la base de données en une seule fois.

**Contenu :**
- Création de la base de données `chat_room_db`
- Toutes les tables avec leurs contraintes et index
- Commentaires détaillés sur chaque table
- Requêtes de vérification

**Utilisation :**
```sql
-- Exécuter dans MySQL ou phpMyAdmin
SOURCE chat_room_complete.sql;
```

### 2. `chat_room.sql`
Script original pour créer les tables de base (sans la table `join_requests`).

### 3. `add_join_requests_table.sql`
Script pour ajouter uniquement la table `join_requests` (si vous avez déjà créé les autres tables).

### 4. `insert_test_data.sql`
Script pour insérer des données de test dans la base de données.

**Contient :**
- 4 utilisateurs de test (admin, alice, bob, charlie)
- 3 chatrooms de test
- Adhésions aux chatrooms
- Messages de test
- Demandes d'adhésion de test

**Utilisation :**
```sql
-- Exécuter après avoir créé la structure
SOURCE insert_test_data.sql;
```

### 5. `verify_database.sql`
Script de vérification pour tester que tout fonctionne correctement.

**Utilisation :**
```sql
SOURCE verify_database.sql;
```

### 6. `generate_password_hash.java`
Script Java pour générer le hash SHA-256 d'un mot de passe.

**Utilisation :**
```bash
javac generate_password_hash.java
java generate_password_hash
```

## 🚀 Installation rapide

### Option 1 : Installation complète (recommandée)

1. **Créer la structure complète :**
   ```sql
   SOURCE chat_room_complete.sql;
   ```

2. **Optionnel : Ajouter des données de test :**
   ```sql
   SOURCE insert_test_data.sql;
   ```

### Option 2 : Installation progressive

1. **Créer les tables de base :**
   ```sql
   SOURCE chat_room.sql;
   ```

2. **Ajouter la table des demandes d'adhésion :**
   ```sql
   SOURCE add_join_requests_table.sql;
   ```

3. **Optionnel : Ajouter des données de test :**
   ```sql
   SOURCE insert_test_data.sql;
   ```

## 📊 Structure de la base de données

### Tables principales

1. **`users`** - Utilisateurs du système
   - `id`, `username`, `email`, `password`, `created_at`, `last_login`

2. **`chatrooms`** - Chatrooms disponibles
   - `id`, `name`, `description`, `creator_id`, `created_at`, `is_active`

3. **`user_chatrooms`** - Liaison utilisateurs-chatrooms
   - `id`, `user_id`, `chatroom_id`, `joined_at`

4. **`messages`** - Messages envoyés
   - `id`, `chatroom_id`, `user_id`, `message_type`, `content`, `created_at`

5. **`join_requests`** - Demandes d'adhésion
   - `id`, `chatroom_id`, `user_id`, `status`, `requested_at`, `responded_at`

## 🔐 Sécurité des mots de passe

Les mots de passe sont hashés avec **SHA-256** dans le système.

Pour générer un hash de mot de passe :

1. **Utiliser le script Java :**
   ```bash
   javac generate_password_hash.java
   java generate_password_hash
   ```

2. **Ou utiliser MySQL directement :**
   ```sql
   SELECT SHA2('votre_mot_de_passe', 256);
   ```

3. **Ou utiliser un outil en ligne :**
   - Rechercher "SHA-256 hash generator" sur Google

## ✅ Vérification de l'installation

Après avoir créé la base de données, exécutez :

```sql
SOURCE verify_database.sql;
```

Cela affichera :
- La liste de toutes les tables
- La structure de chaque table
- Les données existantes
- Des tests de recherche

## 🔧 Configuration dans le code Java

Assurez-vous que les paramètres de connexion dans `DatabaseManager.java` correspondent à votre configuration MySQL :

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/chat_room_db";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "";
```

## 📝 Notes importantes

1. **Charset :** La base de données utilise `utf8mb4` pour supporter tous les caractères Unicode (émojis, etc.)

2. **Moteur :** Toutes les tables utilisent `InnoDB` pour le support des transactions et clés étrangères

3. **Cascade :** Les suppressions en cascade sont activées :
   - Supprimer un utilisateur supprime ses chatrooms, messages, etc.
   - Supprimer une chatroom supprime ses messages et adhésions

4. **Index :** Des index sont créés sur les colonnes fréquemment utilisées pour améliorer les performances

5. **Contraintes d'unicité :**
   - `username` et `email` sont uniques dans `users`
   - Un utilisateur ne peut être qu'une fois dans une chatroom (`user_chatrooms`)
   - Une seule demande en attente par utilisateur et chatroom (`join_requests`)

## 🐛 Dépannage

### Erreur : "Table already exists"
Si une table existe déjà, vous pouvez :
- La supprimer : `DROP TABLE nom_table;`
- Ou utiliser `CREATE TABLE IF NOT EXISTS` (déjà inclus dans les scripts)

### Erreur : "Foreign key constraint fails"
Assurez-vous de créer les tables dans l'ordre :
1. `users`
2. `chatrooms`
3. `user_chatrooms`
4. `messages`
5. `join_requests`

### Erreur de connexion dans Java
Vérifiez :
- MySQL est démarré
- Le port 3306 est accessible
- Les identifiants dans `DatabaseManager.java` sont corrects
- Le driver MySQL est dans le classpath

## 📚 Requêtes utiles

### Compter les utilisateurs
```sql
SELECT COUNT(*) AS total_users FROM users;
```

### Lister toutes les chatrooms avec leur créateur
```sql
SELECT 
    c.id,
    c.name,
    c.description,
    u.username AS creator,
    c.created_at
FROM chatrooms c
JOIN users u ON c.creator_id = u.id
ORDER BY c.created_at DESC;
```

### Voir les membres d'une chatroom
```sql
SELECT 
    u.username,
    uc.joined_at
FROM user_chatrooms uc
JOIN users u ON uc.user_id = u.id
WHERE uc.chatroom_id = 1
ORDER BY uc.joined_at;
```

### Voir les messages récents d'une chatroom
```sql
SELECT 
    u.username,
    m.message_type,
    LEFT(m.content, 100) AS content_preview,
    m.created_at
FROM messages m
JOIN users u ON m.user_id = u.id
WHERE m.chatroom_id = 1
ORDER BY m.created_at DESC
LIMIT 50;
```

### Voir les demandes en attente
```sql
SELECT 
    jr.id,
    c.name AS chatroom,
    u.username AS requester,
    jr.requested_at
FROM join_requests jr
JOIN chatrooms c ON jr.chatroom_id = c.id
JOIN users u ON jr.user_id = u.id
WHERE jr.status = 'pending'
ORDER BY jr.requested_at DESC;
```

## 🎯 Prochaines étapes

1. ✅ Créer la base de données avec `chat_room_complete.sql`
2. ✅ Optionnel : Insérer des données de test avec `insert_test_data.sql`
3. ✅ Vérifier avec `verify_database.sql`
4. ✅ Configurer les paramètres dans `DatabaseManager.java`
5. ✅ Lancer le serveur et tester !

---

**Besoin d'aide ?** Consultez les commentaires dans les fichiers SQL ou le rapport LaTeX du projet.

