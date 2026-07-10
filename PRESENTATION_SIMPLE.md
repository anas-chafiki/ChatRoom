# Présentation du Projet : Application de Chat Room

---

## 1. Problématique

### Contexte
Dans un monde connecté, la communication en temps réel est essentielle. Les applications existantes ne permettent pas toujours une gestion personnalisée des espaces de discussion.

### Question
Comment développer une application de chat room permettant :
- La création d'espaces de discussion personnalisés ?
- Un système d'authentification et de permissions ?
- La communication multimédia en temps réel ?
- La persistance des données ?

---

## 2. Introduction

### Présentation
Application de chat room permettant à plusieurs utilisateurs de communiquer en temps réel dans des espaces de discussion personnalisés.

### Technologies
- **Java** : Langage de programmation
- **Swing** : Interface graphique
- **MySQL** : Base de données
- **Sockets TCP/IP** : Communication réseau

---

## 3. Objectifs

### Objectifs Principaux
- Développer une application de chat complète
- Implémenter un système d'authentification sécurisé
- Permettre la communication multimédia (texte, images, audio)
- Gérer les permissions (Créateur, Admin, Membre)
- Sauvegarder l'historique des conversations

---

## 4. Analyse et Conception

### Architecture Client-Serveur
```
Clients (Swing) → Serveur (Java) → Base de Données (MySQL)
```

### Composants
**Serveur :**
- `ChatServer.java` : Gère les connexions
- `DatabaseManager.java` : Gère la base de données

**Client :**
- `ChatClient.java` : Interface principale
- `AuthDialog.java` : Authentification

### Base de Données
**Tables principales :**
- `users` : Utilisateurs
- `chatrooms` : Chatrooms
- `messages` : Messages
- `join_requests` : Demandes d'adhésion

---

## 5. Technologie

### Stack Technologique
- **Backend** : Java, MySQL, JDBC
- **Frontend** : Java Swing, AWT
- **Réseau** : Java Sockets, Thread Pool
- **Sécurité** : SHA-256 (hashage des mots de passe)
- **Outils** : IntelliJ IDEA, XAMPP

---

## 6. Réalisation

### Fonctionnalités Implémentées
✅ Authentification utilisateur (création de compte, connexion)
✅ Création et gestion de chatrooms
✅ Système de demandes d'adhésion
✅ Gestion des permissions (Créateur, Admin, Membre)
✅ Communication multimédia (texte, images, audio)
✅ Historique des messages persisté
✅ Notifications en temps réel

### Défis Rencontrés
- **Synchronisation multi-utilisateurs** → Collections thread-safe
- **Messages multimédia** → Encodage Base64
- **Notifications temps réel** → Thread d'écoute dédié

---

## 7. Conclusion

### Résultats
Application complète et fonctionnelle avec :
- Architecture client-serveur robuste
- Base de données relationnelle
- Interface graphique intuitive
- Fonctionnalités avancées

### Apprentissages
- Développement d'applications réseau
- Gestion de base de données
- Programmation concurrente
- Interface utilisateur Swing

### Perspectives
- Chat privé
- Partage de fichiers
- Interface web
- Application mobile

---

## Questions & Réponses

**Merci pour votre attention !**


