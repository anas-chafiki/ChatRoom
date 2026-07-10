# ⚠️ URGENT : Ajouter le Driver MySQL au Projet

## ✅ Étape 1 : Le driver est maintenant téléchargé

Le fichier `lib/mysql-connector-j-8.0.33.jar` a été téléchargé avec succès.

## 📋 Étape 2 : Ajouter le JAR au projet IntelliJ IDEA

### Méthode 1 (LA PLUS SIMPLE - RECOMMANDÉE) :

1. **Dans IntelliJ IDEA**, ouvrez l'explorateur de projet (panneau de gauche)
2. Naviguez vers le dossier `lib`
3. **Clic droit** sur `mysql-connector-j-8.0.33.jar`
4. Cliquez sur **"Add as Library..."**
5. Dans la fenêtre qui s'ouvre :
   - **Level**: Project Library
   - **Add to module**: chat_room (devrait être coché automatiquement)
6. Cliquez sur **OK**

✅ **C'est tout !** Le driver est maintenant dans le classpath.

---

### Méthode 2 (Alternative) :

1. **File** → **Project Structure** (ou appuyez sur `Ctrl+Alt+Shift+S`)
2. Dans la fenêtre, cliquez sur **Libraries** (dans la liste de gauche)
3. Cliquez sur le bouton **+** (en haut de la fenêtre)
4. Sélectionnez **Java**
5. Naviguez vers : `C:\Users\pc\IdeaProjects\chat_room\lib\`
6. Sélectionnez `mysql-connector-j-8.0.33.jar`
7. Cliquez sur **OK**
8. Vérifiez que "Add to Module: chat_room" est coché
9. Cliquez sur **Apply** puis **OK**

---

### Méthode 3 (Via Modules) :

1. **File** → **Project Structure** (`Ctrl+Alt+Shift+S`)
2. Cliquez sur **Modules** (dans la liste de gauche)
3. Sélectionnez **chat_room**
4. Cliquez sur l'onglet **Dependencies**
5. Cliquez sur le bouton **+** (en haut)
6. Sélectionnez **JARs or directories...**
7. Naviguez vers `C:\Users\pc\IdeaProjects\chat_room\lib\mysql-connector-j-8.0.33.jar`
8. Sélectionnez le fichier et cliquez sur **OK**
9. Cliquez sur **Apply** puis **OK**

---

## ✅ Étape 3 : Vérifier

Après avoir ajouté le driver :

1. Dans l'explorateur de projet (à gauche), cherchez **External Libraries**
2. Vous devriez voir `mysql-connector-j-8.0.33.jar` sous External Libraries

Si vous le voyez → ✅ **Le driver est correctement ajouté !**

---

## 🚀 Étape 4 : Tester

1. **Relancer le serveur** (`ChatServer.java`)
2. Dans la console, vous devriez voir :
   ```
   Connexion à la base de données réussie !
   Chat server starting on port 5000 ...
   ```

Si vous voyez toujours l'erreur `ClassNotFoundException` :
- Vérifiez que le JAR apparaît bien sous External Libraries
- Faites **Build** → **Rebuild Project**
- Redémarrez IntelliJ IDEA si nécessaire

---

## 📁 Emplacement du fichier

Le driver est ici : `C:\Users\pc\IdeaProjects\chat_room\lib\mysql-connector-j-8.0.33.jar`

Si vous ne voyez pas ce fichier :
1. Vérifiez que le téléchargement s'est bien passé
2. Cherchez dans l'explorateur Windows si le fichier existe
3. Si non, téléchargez manuellement depuis : https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar

---

## ❓ Problème persistant ?

Si après avoir ajouté le driver vous avez toujours l'erreur :

1. **Vérifiez le fichier .iml** :
   - Ouvrez `chat_room.iml`
   - Vérifiez qu'il y a une ligne avec `<orderEntry type="library" .../>` qui référence mysql-connector

2. **Nettoyer le projet** :
   - Build → **Clean Project**
   - Build → **Rebuild Project**

3. **Redémarrer IntelliJ IDEA**

4. **Vérifier la configuration Java** :
   - File → Project Structure → Project
   - Vérifier que "Project SDK" est configuré (Java 8+)

