# Debug - Problème de Recherche de Room

## Problème
La room "hamidRoom" n'est pas trouvée (REQUEST:NOT_FOUND)

## Solutions Apportées

### 1. Requête SQL Simplifiée
- Changé `LOWER(TRIM(name)) = LOWER(?)` en `LOWER(name) = ?`
- Le trim est fait en Java avant la requête
- Conversion en minuscule faite en Java pour plus de fiabilité

### 2. Logs de Debug Améliorés
La méthode `debugListAllChatrooms()` affiche maintenant :
- Le nom exact de chaque room
- Le nom en minuscules (pour comparaison)
- Le statut `is_active`
- L'ID du créateur

### 3. Gestion de `is_active`
- La requête accepte `is_active = TRUE` ou `is_active IS NULL`
- Évite les erreurs si la colonne n'existe pas

## Comment Debugger

Quand vous essayez de rejoindre "hamidRoom", regardez les logs du serveur :

```
Recherche de room avec le nom: 'hamidRoom'
Recherche chatroom avec le nom: 'hamidRoom'
Exécution requête SQL: SELECT id, name, description, creator_id FROM chatrooms WHERE LOWER(name) = ? AND (is_active = TRUE OR is_active IS NULL)
Recherche avec nom (lowercase): 'hamidroom'
✗ Aucune chatroom trouvée avec le nom: 'hamidRoom'
--- Chatrooms disponibles dans la BD ---
  ID: 1, Name: 'hamidRoom' (lowercase: 'hamidroom'), Active: true, Creator ID: 2
----------------------------------------
```

## Causes Possibles

1. **La room n'existe pas** : Vérifiez dans phpMyAdmin que la room existe
2. **Nom différent** : Le nom dans la BD peut être différent (espaces, majuscules)
3. **Room inactive** : Vérifiez que `is_active = TRUE` dans la BD
4. **Problème de casse** : Le nom pourrait être "HamidRoom" ou "HAMIDROOM"

## Solution Immédiate

1. **Vérifier dans phpMyAdmin** :
   ```sql
   SELECT id, name, LOWER(name) as name_lower, is_active FROM chatrooms;
   ```

2. **Créer une room de test** :
   - Utilisez l'application pour créer une room
   - Notez le nom exact
   - Essayez de la rejoindre

3. **Utiliser le nom exact** :
   - Le nom doit correspondre exactement (insensible à la casse)
   - Pas d'espaces supplémentaires

## Test

Après avoir relancé le serveur, essayez de nouveau et regardez les logs. Les logs vous diront exactement :
- Ce qui est recherché
- Ce qui existe dans la BD
- Pourquoi ça ne correspond pas

