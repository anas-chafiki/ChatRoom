# Système de Demandes d'Adhésion aux Chatrooms

## 📋 Fonctionnalités Implémentées

### ✅ Ce qui fonctionne maintenant :

1. **Demande d'adhésion par nom de chatroom**
   - L'utilisateur entre le nom de la chatroom au lieu de sélectionner dans une liste
   - La demande est créée dans la base de données avec le statut "pending"

2. **Notification au créateur**
   - Le créateur de la chatroom reçoit une notification quand quelqu'un demande à rejoindre
   - La notification est envoyée via le serveur

3. **Gestion des demandes dans la base de données**
   - Table `join_requests` créée pour stocker les demandes
   - Statuts : `pending`, `accepted`, `rejected`

### ⚠️ À compléter :

1. **Interface pour le créateur**
   - Le créateur doit pouvoir voir les demandes en attente
   - Le créateur doit pouvoir accepter/refuser les demandes
   - Interface graphique à ajouter dans `ChatClient.java`

2. **Notification en temps réel pour le demandeur**
   - Actuellement, le demandeur doit relancer l'application après acceptation
   - Il faudrait implémenter un système d'écoute des notifications dans le thread d'écoute

## 🗄️ Base de Données

### Script SQL à exécuter :

Exécutez le fichier `database/add_join_requests_table.sql` dans phpMyAdmin pour créer la table `join_requests`.

## 🔄 Flux de Fonctionnement

### Pour l'utilisateur qui veut rejoindre :

1. Clique sur "Rejoindre une chatroom"
2. Entre le nom de la chatroom
3. Clique sur "Demander à rejoindre"
4. Reçoit un message : "Demande envoyée, en attente d'approbation"
5. **Actuellement** : Doit relancer l'application après acceptation
6. **À améliorer** : Reçoit une notification en temps réel

### Pour le créateur de la chatroom :

1. Reçoit une notification : "Nouvelle demande d'adhésion de [username] pour [chatroom]"
2. **À implémenter** : Interface pour voir toutes les demandes en attente
3. **À implémenter** : Boutons "Accepter" / "Refuser" pour chaque demande
4. Quand il accepte, l'utilisateur est ajouté à la chatroom

## 📝 Commandes Serveur

- `REQUEST_JOIN:nom_chatroom` - Demande à rejoindre une chatroom
- `GET_PENDING_REQUESTS` - Récupère les demandes en attente
- `ACCEPT_REQUEST:requestId` - Accepte une demande
- `REJECT_REQUEST:requestId` - Refuse une demande

## 🚀 Prochaines Étapes

1. **Créer l'interface pour le créateur** :
   - Ajouter un bouton "Demandes" dans l'interface de chat
   - Afficher une liste des demandes en attente
   - Permettre d'accepter/refuser

2. **Améliorer les notifications** :
   - Écouter les notifications dans le thread d'écoute du client
   - Afficher une popup quand une demande est acceptée
   - Rejoindre automatiquement la chatroom après acceptation

3. **Tester le système** :
   - Créer une chatroom avec un utilisateur
   - Demander à rejoindre avec un autre utilisateur
   - Vérifier que la notification arrive au créateur
   - Accepter la demande et vérifier que l'utilisateur peut rejoindre

