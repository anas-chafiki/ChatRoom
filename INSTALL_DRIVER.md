# GUIDE D'INSTALLATION DU DRIVER MYSQL - URGENT

## Problème actuel
```
ClassNotFoundException: com.mysql.cj.jdbc.Driver
```

Cela signifie que le driver MySQL n'est pas dans le classpath du projet.

## Solution rapide (5 minutes)

### Étape 1 : Télécharger le driver
1. Ouvrir votre navigateur
2. Aller sur : **https://dev.mysql.com/downloads/connector/j/**
3. Dans la section "General Availability (GA) Releases"
4. Chercher "Platform Independent" 
5. Cliquer sur "Download" à côté de `mysql-connector-j-8.0.xx.zip`
6. Cliquer sur "No thanks, just start my download"
7. Télécharger le fichier ZIP

### Étape 2 : Extraire et copier
1. Extraire le fichier ZIP téléchargé
2. Ouvrir le dossier extrait
3. Trouver le fichier `mysql-connector-j-8.0.xx.jar` (il est dans le dossier principal)
4. **Copier** ce fichier JAR
5. Aller dans votre projet : `C:\Users\pc\IdeaProjects\chat_room\`
6. **Coller** le JAR dans le dossier `lib/` (ou créer ce dossier s'il n'existe pas)

### Étape 3 : Ajouter au projet IntelliJ IDEA

**Méthode 1 (RECOMMANDÉE) :**
1. Dans IntelliJ IDEA, dans l'explorateur de projet (à gauche)
2. Cliquer **droit** sur le fichier `mysql-connector-j-8.0.xx.jar` (dans le dossier `lib/`)
3. Sélectionner **"Add as Library..."**
4. Cliquer sur **OK**

**Méthode 2 (alternative) :**
1. File → **Project Structure** (ou Ctrl+Alt+Shift+S)
2. Dans la fenêtre, aller à **Libraries**
3. Cliquer sur le **+** (en haut)
4. Sélectionner **Java**
5. Naviguer vers votre fichier JAR : `C:\Users\pc\IdeaProjects\chat_room\lib\mysql-connector-j-8.0.xx.jar`
6. Sélectionner le fichier
7. Cliquer sur **OK**
8. Cliquer sur **Apply** puis **OK**

**Méthode 3 (via Modules) :**
1. File → **Project Structure** (ou Ctrl+Alt+Shift+S)
2. Dans la fenêtre, aller à **Modules**
3. Sélectionner **chat_room**
4. Onglet **Dependencies**
5. Cliquer sur le **+** 
6. Sélectionner **JARs or directories...**
7. Naviguer vers `lib/mysql-connector-j-8.0.xx.jar`
8. Sélectionner le fichier
9. Cliquer sur **OK**
10. Cliquer sur **Apply** puis **OK**

### Étape 4 : Vérifier
1. Dans l'explorateur de projet (à gauche dans IntelliJ)
2. Regarder sous **External Libraries**
3. Vous devriez voir `mysql-connector-j-8.0.xx.jar`

### Étape 5 : Tester
1. Relancer le serveur (`ChatServer.java`)
2. Vous devriez voir dans la console :
   ```
   Connexion à la base de données réussie !
   Chat server starting on port 5000 ...
   ```

## Si ça ne fonctionne pas

1. **Vérifier que le fichier est bien copié** :
   - Le chemin devrait être : `C:\Users\pc\IdeaProjects\chat_room\lib\mysql-connector-j-8.0.xx.jar`

2. **Nettoyer et recompiler** :
   - Build → **Rebuild Project**

3. **Redémarrer IntelliJ IDEA** :
   - Parfois nécessaire pour que les changements soient pris en compte

4. **Vérifier la version de Java** :
   - File → Project Structure → Project
   - S'assurer que "Project SDK" est configuré (Java 8 ou supérieur)

## Lien direct pour télécharger (version récente)
- https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar
- Télécharger directement le JAR (pas besoin d'extraire)
- Le nommer `mysql-connector-j-8.0.33.jar` et le mettre dans `lib/`

## Après installation réussie

Une fois le driver installé et le serveur démarré correctement, vous pourrez :
1. Créer un compte utilisateur
2. Vous connecter
3. Créer/rejoindre une chatroom
4. Commencer à chatter !

