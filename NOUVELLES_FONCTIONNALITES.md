# Nouvelles Fonctionnalités - Système de Demandes d'Adhésion

## ✅ Fonctionnalités Implémentées

### 1. **Mes Rooms** (Pour tous les utilisateurs)

Quand un utilisateur se connecte :
- Il voit un bouton **"Mes Rooms"** qui affiche toutes ses rooms (créées + membres)
- Chaque room affiche si l'utilisateur est "Créateur" ou "Membre"
- Il peut cliquer sur une room et choisir :
  - **"Se connecter"** : Rejoint la room directement
  - **"Voir Invitations"** : (Uniquement pour le créateur) Affiche les demandes d'adhésion

### 2. **Système de Demandes d'Adhésion**

#### Pour l'utilisateur qui veut rejoindre :
1. Clique sur **"Rejoindre une chatroom"**
2. Entre le **nom de la chatroom** (ex: "dada")
3. Clique sur **"Demander à rejoindre"**
4. Voit un message : **"Votre demande d'adhésion a été envoyée. En attente de l'approbation du créateur..."**
5. **Notification en temps réel** :
   - Si accepté : Popup "Votre demande d'adhésion a été acceptée ! Voulez-vous rejoindre la chatroom maintenant ?"
   - Si refusé : Popup "Votre demande d'adhésion a été refusée."

#### Pour le créateur de la room :
1. Reçoit une **notification** : "Nouvelle demande d'adhésion de [username] pour la chatroom : [nom]"
2. Va dans **"Mes Rooms"**
3. Sélectionne sa room
4. Clique sur **"Voir Invitations"**
5. Voit la liste des demandes d'adhésion en attente
6. Pour chaque demande, peut :
   - **"Accepter"** : L'utilisateur est ajouté à la room et reçoit une notification
   - **"Refuser"** : L'utilisateur reçoit une notification de refus

### 3. **Gestion des Rooms**

- **Créer une room** : Toujours disponible
- **Mes Rooms** : Affiche toutes les rooms où l'utilisateur est créateur ou membre
- **Se connecter à une room** : Clic sur une room → "Se connecter"
- **Persistance** : Les rooms sont sauvegardées dans la base de données

## 🔄 Flux Utilisateur

### Scénario 1 : Créer une room
1. Connexion → "Créer une chatroom"
2. Entrer nom + description
3. Room créée → Interface de chat s'ouvre

### Scénario 2 : Voir mes rooms existantes
1. Connexion → "Mes Rooms"
2. Liste de toutes ses rooms
3. Clic sur une room → "Se connecter"
4. Interface de chat s'ouvre

### Scénario 3 : Demander à rejoindre une room
1. Utilisateur A crée une room "TestRoom"
2. Utilisateur B se connecte → "Rejoindre une chatroom"
3. Entre "TestRoom" → "Demander à rejoindre"
4. Utilisateur A reçoit une notification
5. Utilisateur A va dans "Mes Rooms" → "TestRoom" → "Voir Invitations"
6. Utilisateur A accepte la demande
7. Utilisateur B reçoit une notification "Demande acceptée"
8. Utilisateur B peut rejoindre la room

## 📝 Commandes Serveur

- `LIST_MY_ROOMS` - Récupère les rooms de l'utilisateur
- `REQUEST_JOIN:nom_room` - Demande à rejoindre une room
- `GET_PENDING_REQUESTS` - Récupère toutes les demandes en attente (pour le créateur)
- `ACCEPT_REQUEST:requestId:roomId` - Accepte une demande
- `REJECT_REQUEST:requestId:roomId` - Refuse une demande
- `NOTIFICATION:NEW_JOIN_REQUEST:` - Notification au créateur
- `REQUEST:ACCEPTED:roomId` - Notification au demandeur (accepté)
- `REQUEST:REJECTED` - Notification au demandeur (refusé)

## 🗄️ Base de Données

La table `join_requests` a été créée avec :
- `id` : ID de la demande
- `chatroom_id` : ID de la chatroom
- `user_id` : ID de l'utilisateur qui demande
- `status` : 'pending', 'accepted', 'rejected'
- `requested_at` : Date de la demande
- `responded_at` : Date de la réponse

## ⚠️ Notes Importantes

1. **Pour que le système fonctionne** :
   - Exécuter le script SQL : `database/add_join_requests_table.sql`

2. **Notifications en temps réel** :
   - Les notifications fonctionnent seulement si l'utilisateur est connecté
   - Si l'utilisateur n'est pas connecté quand la demande est acceptée/refusée, il ne recevra pas la notification

3. **Prochaines améliorations possibles** :
   - Rafraîchissement automatique de la liste des demandes
   - Historique des demandes acceptées/refusées
   - Limite du nombre de demandes par utilisateur

