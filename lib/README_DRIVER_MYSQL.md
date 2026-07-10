# Installation du Driver MySQL

## Option 1 : Téléchargement manuel (RECOMMANDÉ)

1. **Télécharger le driver MySQL** :
   - Aller sur : https://dev.mysql.com/downloads/connector/j/
   - Cliquer sur "No thanks, just start my download"
   - Télécharger le fichier ZIP (ex: `mysql-connector-j-8.0.33.zip`)

2. **Extraire le fichier** :
   - Extraire le ZIP téléchargé
   - Trouver le fichier JAR : `mysql-connector-j-8.0.33.jar` (ou version similaire)

3. **Copier le JAR dans le projet** :
   - Copier le fichier JAR dans le dossier `lib/` de ce projet
   - Le chemin final devrait être : `lib/mysql-connector-j-8.0.33.jar`

4. **Ajouter le JAR au projet dans IntelliJ IDEA** :
   - Clic droit sur le fichier JAR dans IntelliJ → "Add as Library..."
   - OU : File → Project Structure → Libraries → + → Java → Sélectionner le JAR
   - OU : File → Project Structure → Modules → chat_room → Dependencies → + → JARs → Sélectionner le JAR

5. **Vérifier** :
   - Le JAR devrait apparaître sous "External Libraries" dans l'explorateur de projet

## Option 2 : Avec Maven (si vous convertissez le projet)

Ajouter dans `pom.xml` :
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.0.33</version>
</dependency>
```

## Option 3 : Téléchargement direct via curl (si disponible)

Si vous avez `curl` installé, vous pouvez télécharger directement :
```bash
curl -L -o lib/mysql-connector-j-8.0.33.jar https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar
```

## Vérification

Après avoir ajouté le driver, relancez le serveur. Vous devriez voir :
```
Connexion à la base de données réussie !
```

Au lieu de :
```
ClassNotFoundException: com.mysql.cj.jdbc.Driver
```

