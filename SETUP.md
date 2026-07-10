# Configuration du Projet Chat Room

## 1. Base de données MySQL

### Installation de XAMPP
1. Télécharger et installer XAMPP depuis https://www.apachefriends.org/
2. Démarrer XAMPP Control Panel
3. Démarrer Apache et MySQL

### Création de la base de données
1. Ouvrir phpMyAdmin : http://localhost/phpmyadmin
2. Importer le fichier `database/chat_room.sql`
   - Cliquer sur "Importer"
   - Sélectionner `database/chat_room.sql`
   - Cliquer sur "Exécuter"

**Nom de la base de données** : `chat_room_db`

## 2. Driver MySQL pour Java

### Option 1 : Téléchargement manuel
1. Télécharger MySQL Connector/J depuis : https://dev.mysql.com/downloads/connector/j/
2. Extraire le fichier JAR (ex: `mysql-connector-java-8.0.33.jar`)
3. Ajouter le JAR au projet :
   - Dans IntelliJ IDEA : File → Project Structure → Libraries → + → Java → Sélectionner le JAR
   - Ou copier le JAR dans un dossier `lib/` du projet

### Option 2 : Avec Maven (si vous utilisez Maven)
Ajouter dans `pom.xml` :
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.0.33</version>
</dependency>
```

### Option 3 : Avec Gradle (si vous utilisez Gradle)
Ajouter dans `build.gradle` :
```gradle
dependencies {
    implementation 'com.mysql:mysql-connector-j:8.0.33'
}
```

## 3. Configuration

### Informations de connexion (dans `DatabaseManager.java`)
- **URL** : `jdbc:mysql://localhost:3306/chat_room_db`
- **Utilisateur** : `root` (par défaut XAMPP)
- **Mot de passe** : `` (vide par défaut XAMPP)

Si votre configuration XAMPP est différente, modifiez ces valeurs dans `src/serveur/DatabaseManager.java`.

## 4. Exécution

1. **Démarrer le serveur** :
   - Exécuter `ChatServer.java`
   - Vérifier que la connexion à la base de données est réussie

2. **Démarrer le client** :
   - Exécuter `ChatClient.java`
   - Suivre les étapes :
     - Authentification (créer compte ou se connecter)
     - Choisir une chatroom (créer ou rejoindre)
     - Commencer à chatter !

## 5. Structure de la base de données

- **users** : Utilisateurs du système
- **chatrooms** : Chatrooms créées
- **user_chatrooms** : Liaison utilisateurs-chatrooms
- **messages** : Messages sauvegardés

## Dépannage

### Erreur "ClassNotFoundException: com.mysql.cj.jdbc.Driver"
→ Le driver MySQL n'est pas dans le classpath. Voir section 2.

### Erreur de connexion à la base de données
→ Vérifier que MySQL est démarré dans XAMPP
→ Vérifier les identifiants dans `DatabaseManager.java`

### Erreur "Access denied"
→ Vérifier le mot de passe MySQL dans XAMPP
→ Modifier les identifiants dans `DatabaseManager.java`

