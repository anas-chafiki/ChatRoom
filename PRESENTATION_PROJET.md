# Présentation du Projet : Application de Chat Room
## Système de Communication en Temps Réel

---

## 📋 Plan de la Présentation

1. **Problématique**
2. **Introduction**
3. **Objectifs**
4. **Analyse et Conception**
5. **Technologie**
6. **Réalisation**
7. **Conclusion**

---

## 1. Problématique

### Contexte Actuel
Dans un monde de plus en plus connecté, la communication en temps réel est devenue essentielle. Les applications de messagerie instantanée sont omniprésentes, mais la plupart sont centralisées et ne permettent pas une gestion personnalisée des espaces de discussion.

### Problèmes Identifiés
- **Manque de contrôle** : Les utilisateurs ne peuvent pas créer leurs propres espaces de discussion avec des règles personnalisées
- **Absence de gestion des permissions** : Pas de système de rôles (créateur, admin, membre) pour gérer les accès
- **Limitations des solutions existantes** : Les applications grand public ne permettent pas une gestion fine des membres et des demandes d'adhésion
- **Complexité technique** : Développer une application de chat nécessite de maîtriser plusieurs technologies (réseau, base de données, interface graphique)

### Question de Recherche
**Comment développer une application de chat room complète permettant :**
- La création et gestion d'espaces de discussion personnalisés ?
- Un système d'authentification et de permissions avancé ?
- La communication multimédia en temps réel ?
- La persistance des données et l'historique des conversations ?

### Enjeux
- **Technique** : Maîtriser l'architecture client-serveur, la programmation réseau et la gestion de base de données
- **Fonctionnel** : Implémenter un système de notifications en temps réel et de gestion des permissions
- **Pédagogique** : Comprendre et appliquer les concepts de programmation concurrente et de communication réseau

---

## 2. Introduction

### Présentation du Projet
Ce projet consiste à développer une **application de chat room** permettant à plusieurs utilisateurs de communiquer en temps réel dans des espaces de discussion personnalisés appelés "chatrooms".

### Contexte Technique
- **Langage** : Java
- **Interface** : Java Swing (interface graphique)
- **Architecture** : Client-Serveur
- **Base de données** : MySQL
- **Communication** : Sockets TCP/IP

### Portée du Projet
L'application permet de :
- Créer et gérer des chatrooms personnalisées
- Communiquer via messages texte, images et audio
- Gérer les membres avec un système de permissions
- Sauvegarder l'historique des conversations

### Motivation
Ce projet permet d'appliquer et de consolider les connaissances en :
- Programmation orientée objet (Java)
- Architecture logicielle (client-serveur)
- Gestion de base de données (MySQL)
- Programmation réseau (sockets)
- Interface utilisateur (Swing)
- Programmation concurrente (multi-threading)

---

## 3. Objectifs

### Objectifs Généraux
Développer une application de chat room complète et fonctionnelle permettant la communication en temps réel entre plusieurs utilisateurs dans des espaces de discussion personnalisés.

### Objectifs Spécifiques

#### 3.1 Objectifs Fonctionnels
- ✅ **Authentification** : Système de création de compte et de connexion sécurisé
- ✅ **Gestion des Chatrooms** : Création, recherche et gestion d'espaces de discussion
- ✅ **Communication Multimédia** : Envoi de messages texte, images et audio
- ✅ **Système de Permissions** : Gestion des rôles (Créateur, Admin, Membre)
- ✅ **Demandes d'Adhésion** : Système de demande et validation pour rejoindre une chatroom
- ✅ **Historique** : Sauvegarde et chargement de l'historique des conversations
- ✅ **Notifications** : Notifications en temps réel pour les événements importants

#### 3.2 Objectifs Techniques
- ✅ **Architecture Client-Serveur** : Implémentation d'un serveur centralisé gérant plusieurs clients
- ✅ **Base de Données** : Conception et implémentation d'un schéma relationnel
- ✅ **Communication Réseau** : Utilisation de sockets TCP/IP pour la communication
- ✅ **Programmation Concurrente** : Gestion de plusieurs clients simultanément
- ✅ **Interface Utilisateur** : Développement d'une interface graphique intuitive

#### 3.3 Objectifs Pédagogiques
- Maîtriser l'architecture client-serveur
- Comprendre la programmation réseau avec Java
- Apprendre la gestion de base de données relationnelle
- Appliquer les concepts de programmation concurrente
- Développer une interface utilisateur avec Swing

---

## 4. Analyse et Conception

### 4.1 Architecture Générale

#### Architecture Client-Serveur

```
┌─────────────┐         ┌─────────────┐         ┌─────────────┐
│   Client 1  │         │   Client 2  │         │   Client N  │
│  (Swing UI) │         │  (Swing UI)  │         │  (Swing UI)  │
└──────┬──────┘         └──────┬──────┘         └──────┬──────┘
       │                       │                       │
       └───────────────────────┼───────────────────────┘
                               │
                    ┌──────────▼──────────┐
                    │   ChatServer.java   │
                    │   (Port 5000)       │
                    └──────────┬───────────┘
                               │
                    ┌──────────▼───────────┐
                    │ DatabaseManager.java │
                    └──────────┬───────────┘
                               │
                    ┌──────────▼───────────┐
                    │   MySQL Database     │
                    │   (chat_room_db)     │
                    └──────────────────────┘
```

#### Composants Principaux

**Côté Serveur :**
- `ChatServer.java` : Gère les connexions clients et le routage des messages
- `DatabaseManager.java` : Interface avec la base de données MySQL
- Thread pool pour gérer plusieurs clients simultanément

**Côté Client :**
- `ChatClient.java` : Interface graphique principale
- `AuthDialog.java` : Fenêtre d'authentification
- `ChatroomDialog.java` : Gestion des chatrooms
- `ServerConnection.java` : Gestion de la connexion réseau

### 4.2 Conception de la Base de Données

### 4.1 Authentification Utilisateur

**Fonctionnalités :**
- Création de compte (username, email, password)
- Connexion avec authentification
- Hashage sécurisé des mots de passe (SHA-256)
- Vérification de l'unicité username/email

**Interface :**
- Dialog d'authentification dédié
- Validation des champs
- Messages d'erreur clairs

---

### 4.2 Gestion des Chatrooms

**Création de Chatroom :**
- Nom et description personnalisables
- Créateur automatiquement ajouté comme membre
- Sauvegarde dans la base de données

**Mes Rooms :**
- Liste de toutes les chatrooms de l'utilisateur
- Distinction Créateur / Membre
- Accès rapide pour rejoindre une room

**Rejoindre une Chatroom :**
- Recherche par nom
- Système de demandes d'adhésion
- Notifications en temps réel

---

### 4.3 Système de Demandes d'Adhésion

**Pour l'utilisateur :**
1. Recherche d'une chatroom par nom
2. Envoi d'une demande d'adhésion
3. Notification en temps réel (acceptation/refus)
4. Rejoindre automatiquement après acceptation

**Pour le créateur :**
1. Réception de notifications de nouvelles demandes
2. Consultation des demandes en attente
3. Acceptation ou refus des demandes
4. Gestion centralisée via "Mes Rooms" → "Voir Invitations"

---

### 4.4 Gestion des Membres et Permissions

**Rôles :**
- **Créateur** : Contrôle total (promouvoir admin, supprimer membres)
- **Admin** : Peut voir les membres (promu par le créateur)
- **Membre** : Accès standard à la chatroom

**Fonctionnalités :**
- Liste des membres avec leurs rôles
- Promotion d'un membre en admin (créateur uniquement)
- Suppression d'un membre (créateur uniquement)
- Vérification des permissions en temps réel

---

### 4.5 Communication Multimédia

**Types de Messages :**
1. **Texte** : Messages classiques
2. **Images** : Envoi de fichiers image (JPG, PNG, etc.)
   - Encodage Base64 pour transmission
   - Affichage dans l'interface
3. **Audio** : Enregistrement et envoi de messages vocaux
   - Enregistrement via microphone
   - Format WAV
   - Lecture automatique à la réception

**Fonctionnalités :**
- Historique des messages chargé automatiquement
- Messages en temps réel
- Formatage et affichage adaptés selon le type

---

#### Schéma de la Base de Données

**Table `users` :**
- id, username, email, password (hashé)
- created_at, last_login

**Table `chatrooms` :**
- id, name, description
- creator_id, created_at, is_active

**Table `user_chatrooms` :**
- id, user_id, chatroom_id
- joined_at, is_admin (optionnel)

**Table `messages` :**
- id, chatroom_id, user_id
- content, message_type (text/image/audio)
- sent_at

**Table `join_requests` :**
- id, chatroom_id, user_id
- status (pending/accepted/rejected)
- requested_at, responded_at

#### Relations
- Un utilisateur peut créer plusieurs chatrooms
- Un utilisateur peut être membre de plusieurs chatrooms
- Une chatroom contient plusieurs messages
- Une chatroom peut avoir plusieurs demandes d'adhésion

### 4.3 Conception de l'Interface Utilisateur

#### Design et Ergonomie

**Caractéristiques :**
- Interface moderne avec panneaux arrondis
- Couleurs personnalisées et thème cohérent
- Navigation intuitive avec onglets
- Messages formatés avec nom d'utilisateur
- Indicateurs visuels pour les différents types de messages

**Composants Principaux :**
- Zone de messages avec défilement automatique
- Liste des utilisateurs connectés
- Liste des membres (pour créateur/admin)
- Champ de saisie avec boutons d'action
- Boutons pour images et audio

### 4.4 Conception du Protocole de Communication

#### Commandes Client → Serveur

**Authentification :**
- `AUTH:LOGIN:username:password`
- `AUTH:SIGNUP:username:email:password`

**Gestion des Rooms :**
- `CREATE_ROOM:name:description`
- `JOIN_ROOM:roomId`
- `JOIN_ROOM_BY_NAME:roomName`
- `LIST_ROOMS`
- `LIST_MY_ROOMS`

**Demandes d'Adhésion :**
- `REQUEST_JOIN:roomName`
- `GET_PENDING_REQUESTS`
- `GET_ROOM_REQUESTS:roomId`
- `ACCEPT_REQUEST:requestId:roomId`
- `REJECT_REQUEST:requestId:roomId`

**Gestion des Membres :**
- `GET_MEMBERS`
- `PROMOTE_TO_ADMIN:memberUserId`
- `REMOVE_MEMBER:memberUserId`
- `CHECK_IS_CREATOR`

**Messages :**
- Message texte direct
- `[IMG]username|fileName|base64Data`
- `[AUD]username|fileName|base64Data`

#### Réponses Serveur → Client

- `AUTH:SUCCESS:username` / `AUTH:FAILED`
- `ROOM:CREATED:roomId:name`
- `ROOM:JOINED:roomId`
- `NOTIFICATION:NEW_JOIN_REQUEST:...`
- `REQUEST:ACCEPTED:roomId` / `REQUEST:REJECTED`
- `HISTORY:message` / `HISTORY:END`
- `MEMBERS:userId:username:email:role;...`

### 4.5 Diagrammes de Flux

#### Flux d'Authentification
1. Client → Serveur : `AUTH:LOGIN:username:password`
2. Serveur vérifie dans la base de données
3. Serveur → Client : `AUTH:SUCCESS` ou `AUTH:FAILED`

#### Flux de Création de Chatroom
1. Client → Serveur : `CREATE_ROOM:name:description`
2. Serveur crée la chatroom dans la BD
3. Serveur ajoute le créateur comme membre
4. Serveur → Client : `ROOM:CREATED:roomId:name`

#### Flux d'Envoi de Message
1. Client saisit un message
2. Client → Serveur : Message (texte/image/audio)
3. Serveur sauvegarde dans la BD
4. Serveur → Tous les clients de la room : Message formaté

---

## 5. Technologie

### 5.1 Technologies Backend

**Langage de Programmation :**
- **Java** : Langage principal (JDK 8+)
  - Programmation orientée objet
  - Gestion des exceptions
  - Collections et structures de données

**Base de Données :**
- **MySQL** : Base de données relationnelle
  - Stockage persistant des données
  - Relations entre tables
  - Transactions et intégrité référentielle

**Connexion Base de Données :**
- **JDBC** : API Java pour la connexion aux bases de données
- **MySQL Connector/J 8.0.33** : Driver MySQL pour Java

### 5.2 Technologies Frontend

**Interface Graphique :**
- **Java Swing** : Framework pour interfaces graphiques
  - Composants : JFrame, JPanel, JButton, JTextField, etc.
  - Gestion des événements
  - Layout managers

**Composants Graphiques :**
- **AWT** : Abstract Window Toolkit (composants de base)
- **Java 2D** : Pour les formes personnalisées (panneaux arrondis)

**Multimédia :**
- **Java Sound API** : Pour l'enregistrement et la lecture audio
- **ImageIO** : Pour le traitement des images

### 5.3 Technologies Réseau

**Communication :**
- **Java Sockets** : Communication TCP/IP
  - `ServerSocket` : Pour le serveur
  - `Socket` : Pour les clients
  - `BufferedReader` / `PrintWriter` : Pour les flux de données

**Concurrence :**
- **Thread Pool** : `ExecutorService` pour gérer plusieurs clients
- **Collections Thread-Safe** : `Collections.synchronizedSet()`
- **Synchronisation** : Blocs `synchronized` pour la sécurité des threads

### 5.4 Sécurité

**Hashage des Mots de Passe :**
- **SHA-256** : Algorithme de hachage sécurisé
- **MessageDigest** : Implémentation Java du hashage
- Stockage des mots de passe hashés (pas en clair)

### 5.5 Outils de Développement

**Environnement de Développement :**
- **IntelliJ IDEA** : IDE de développement Java
- **Git** : Contrôle de version (optionnel)

**Base de Données :**
- **XAMPP** : Serveur MySQL local
- **phpMyAdmin** : Interface web pour administrer MySQL

**Bibliothèques Externes :**
- **mysql-connector-j-8.0.33.jar** : Driver MySQL

---

## 6. Réalisation

### 6.1 Fonctionnalités Implémentées

#### 6.1.1 Authentification Utilisateur

**Fonctionnalités :**
- Création de compte (username, email, password)
- Connexion avec authentification
- Hashage sécurisé des mots de passe (SHA-256)
- Vérification de l'unicité username/email

**Interface :**
- Dialog d'authentification dédié (`AuthDialog.java`)
- Validation des champs
- Messages d'erreur clairs

#### 6.1.2 Gestion des Chatrooms

**Création de Chatroom :**
- Nom et description personnalisables
- Créateur automatiquement ajouté comme membre
- Sauvegarde dans la base de données

**Mes Rooms :**
- Liste de toutes les chatrooms de l'utilisateur
- Distinction Créateur / Membre
- Accès rapide pour rejoindre une room

**Rejoindre une Chatroom :**
- Recherche par nom
- Système de demandes d'adhésion
- Notifications en temps réel

#### 6.1.3 Système de Demandes d'Adhésion

**Pour l'utilisateur :**
1. Recherche d'une chatroom par nom
2. Envoi d'une demande d'adhésion
3. Notification en temps réel (acceptation/refus)
4. Rejoindre automatiquement après acceptation

**Pour le créateur :**
1. Réception de notifications de nouvelles demandes
2. Consultation des demandes en attente
3. Acceptation ou refus des demandes
4. Gestion centralisée via "Mes Rooms" → "Voir Invitations"

#### 6.1.4 Gestion des Membres et Permissions

**Rôles :**
- **Créateur** : Contrôle total (promouvoir admin, supprimer membres)
- **Admin** : Peut voir les membres (promu par le créateur)
- **Membre** : Accès standard à la chatroom

**Fonctionnalités :**
- Liste des membres avec leurs rôles
- Promotion d'un membre en admin (créateur uniquement)
- Suppression d'un membre (créateur uniquement)
- Vérification des permissions en temps réel

#### 6.1.5 Communication Multimédia

**Types de Messages :**
1. **Texte** : Messages classiques
2. **Images** : Envoi de fichiers image (JPG, PNG, etc.)
   - Encodage Base64 pour transmission
   - Affichage dans l'interface
3. **Audio** : Enregistrement et envoi de messages vocaux
   - Enregistrement via microphone
   - Format WAV
   - Lecture automatique à la réception

**Fonctionnalités :**
- Historique des messages chargé automatiquement
- Messages en temps réel
- Formatage et affichage adaptés selon le type

### 6.2 Structure du Code

#### Organisation des Fichiers
```
chat_room/
├── src/
│   ├── Client/
│   │   ├── ChatClient.java          (Interface principale)
│   │   ├── AuthDialog.java          (Authentification)
│   │   ├── ChatroomDialog.java      (Gestion des rooms)
│   │   └── ServerConnection.java   (Connexion réseau)
│   ├── serveur/
│   │   ├── ChatServer.java          (Serveur principal)
│   │   └── DatabaseManager.java     (Gestion BD)
│   └── Main.java
├── database/
│   ├── chat_room.sql                (Schéma de base)
│   └── add_join_requests_table.sql  (Table demandes)
└── lib/
    └── mysql-connector-j-8.0.33.jar (Driver MySQL)
```

### 6.3 Installation et Configuration

#### Prérequis
1. Java JDK 8 ou supérieur
2. XAMPP (MySQL)
3. MySQL Connector/J (driver)

### Étapes d'Installation

1. **Base de Données :**
   - Démarrer XAMPP (Apache + MySQL)
   - Importer `database/chat_room.sql` dans phpMyAdmin
   - Base de données : `chat_room_db`

2. **Configuration :**
   - Ajouter MySQL Connector/J au classpath
   - Vérifier les paramètres de connexion dans `DatabaseManager.java`

3. **Exécution :**
   - Lancer `ChatServer.java` (serveur)
   - Lancer `ChatClient.java` (client)
   - Répéter pour plusieurs clients

### 6.4 Défis Rencontrés et Solutions

#### Défi 1 : Synchronisation Multi-utilisateurs
**Problème** : Plusieurs clients accèdent simultanément aux mêmes ressources
**Solution** : Utilisation de collections thread-safe (`Collections.synchronizedSet()`) et blocs `synchronized`

#### Défi 2 : Gestion des Messages Multimédia
**Problème** : Transmission de fichiers binaires (images, audio) via sockets
**Solution** : Encodage Base64 pour convertir les données binaires en texte, formatage spécialisé `[IMG]` et `[AUD]`

#### Défi 3 : Notifications en Temps Réel
**Problème** : Notifier les utilisateurs des événements (demandes d'adhésion, acceptations)
**Solution** : Thread d'écoute dédié par client qui écoute en continu les messages du serveur

#### Défi 4 : Gestion des Connexions
**Problème** : Gérer plusieurs clients connectés simultanément sans bloquer
**Solution** : Thread pool (`ExecutorService`) pour exécuter chaque client dans un thread séparé

### 6.5 Résultats Obtenus

#### Fonctionnalités Réalisées
✅ Système d'authentification complet et sécurisé
✅ Création et gestion de chatrooms
✅ Système de demandes d'adhésion avec notifications
✅ Gestion des permissions (Créateur, Admin, Membre)
✅ Communication multimédia (texte, images, audio)
✅ Historique des messages persisté
✅ Interface graphique intuitive

#### Performance
- Support de plusieurs clients simultanés
- Messages en temps réel sans délai notable
- Chargement rapide de l'historique
- Interface réactive

---

## 7. Conclusion

### ✅ Points Techniques
- Architecture client-serveur robuste
- Gestion multi-thread pour plusieurs clients
- Persistance des données en base
- Communication en temps réel
- Gestion des erreurs et exceptions

### ✅ Points Fonctionnels
- Système d'authentification complet
- Gestion avancée des permissions
- Support multimédia (texte, images, audio)
- Notifications en temps réel
- Interface utilisateur intuitive

### ✅ Points Qualité
- Code structuré et modulaire
- Séparation des responsabilités
- Documentation dans le code
- Gestion des cas d'erreur

---

## 11. Défis et Solutions

### Défis Rencontrés

**1. Synchronisation Multi-utilisateurs**
- **Solution** : Utilisation de collections thread-safe et synchronisation

**2. Gestion des Messages Multimédia**
- **Solution** : Encodage Base64 et formatage spécialisé

**3. Notifications en Temps Réel**
- **Solution** : Thread d'écoute dédié par client

**4. Gestion des Connexions**
- **Solution** : Thread pool et gestion propre des ressources

---

## 12. Améliorations Futures

### Fonctionnalités Potentielles
- 🔄 Chat privé entre utilisateurs
- 📁 Partage de fichiers
- 🔍 Recherche dans l'historique
- 🎨 Thèmes personnalisables
- 📱 Application mobile
- 🌐 Support multi-serveurs
- 🔐 Chiffrement end-to-end
- 📊 Statistiques et analytics

### Optimisations Techniques
- Cache pour améliorer les performances
- Compression des messages
- Support de plus de formats multimédias
- Interface web en complément

---

## 13. Conclusion

### Résumé
Application de chat room complète et fonctionnelle avec :
- Architecture client-serveur robuste
- Base de données relationnelle
- Interface graphique moderne
- Fonctionnalités avancées (multimédia, permissions, notifications)

### Apprentissages
- Développement d'applications réseau
- Gestion de base de données
- Programmation concurrente
- Interface utilisateur Swing
- Architecture logicielle

### Perspectives
Projet extensible avec de nombreuses possibilités d'amélioration et d'évolution.

---

## 14. Questions & Réponses

### Merci pour votre attention !

**Contact :**
- Projet : Application Chat Room
- Technologies : Java, MySQL, Swing
- Architecture : Client-Serveur

---

## Annexes

### Structure du Projet
```
chat_room/
├── src/
│   ├── Client/
│   │   ├── ChatClient.java
│   │   ├── AuthDialog.java
│   │   ├── ChatroomDialog.java
│   │   └── ServerConnection.java
│   ├── serveur/
│   │   ├── ChatServer.java
│   │   └── DatabaseManager.java
│   └── Main.java
├── database/
│   ├── chat_room.sql
│   └── add_join_requests_table.sql
└── lib/
    └── mysql-connector-j-8.0.33.jar
```

### Commandes SQL Principales
- Création de la base de données
- Tables : users, chatrooms, user_chatrooms, messages, join_requests
- Index pour optimiser les recherches
- Relations avec clés étrangères

---

## Fin de la Présentation

