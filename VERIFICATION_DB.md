# Vérification de la Base de Données MySQL

## 🔍 Étapes de Vérification

### 1. Dans phpMyAdmin

Exécutez le script `database/verify_database.sql` qui va vérifier :
- ✅ Que la base de données existe
- ✅ Que toutes les tables existent
- ✅ La structure de la table `chatrooms`
- ✅ Tous les noms de chatrooms avec leur encodage hexadécimal
- ✅ Si la recherche fonctionne avec différents formats

### 2. Vérifications Importantes

#### Vérifier que "wac" existe bien :
```sql
SELECT * FROM chatrooms WHERE name = 'wac';
```

#### Vérifier l'encodage du nom (pour détecter les caractères invisibles) :
```sql
SELECT id, name, HEX(name) as name_hex, LENGTH(name) as name_length 
FROM chatrooms 
WHERE name LIKE '%wac%';
```

Le nom "wac" devrait avoir :
- `name_length = 3`
- `name_hex = 776163` (sans caractères invisibles)

### 3. Vérifier la Connexion Java

Le serveur devrait afficher au démarrage :
```
========================================
INITIALISATION DATABASE MANAGER
========================================
URL: jdbc:mysql://localhost:3306/chat_room_db
User: root
Driver MySQL chargé
✓✓✓ Connexion à la base de données réussie !
Base de données: MySQL 10.4.32-MariaDB
Nombre de chatrooms dans la BD: 3
========================================
```

### 4. Problèmes Possibles

#### Si la connexion échoue :
- Vérifiez que XAMPP/MySQL est démarré
- Vérifiez que le port 3306 est libre
- Vérifiez les identifiants (root / mot de passe vide)

#### Si les tables n'existent pas :
- Exécutez `database/chat_room.sql` dans phpMyAdmin
- Exécutez `database/add_join_requests_table.sql`

#### Si les rooms ne sont pas trouvées :
- Vérifiez que `is_active = 1` (pas NULL, pas 0)
- Vérifiez qu'il n'y a pas d'espaces invisibles dans le nom
- Utilisez `HEX(name)` pour voir les caractères exacts

### 5. Test Rapide

Dans phpMyAdmin, exécutez cette requête :
```sql
SELECT id, name, LOWER(name) as lower_name, is_active 
FROM chatrooms 
WHERE name = 'wac' OR LOWER(name) = 'wac';
```

Si cette requête retourne la room "wac", alors le problème vient du code Java.
Si elle ne retourne rien, vérifiez que la room existe vraiment.

