# 🐛 BUG CRITIQUE TROUVÉ ET CORRIGÉ !

## Le Problème

Dans les logs, on voit :
```
JOIN_ROOM_BY_NAME: ':wac'
Nom recherché: ':wac'
```

Le nom recherché était `':wac'` (avec les deux-points) au lieu de `'wac'` !

## Cause

Dans `ChatServer.java`, ligne 218 :
```java
String roomName = command.substring(17).trim();
```

Mais `"JOIN_ROOM_BY_NAME:"` fait **18 caractères** (indices 0-17) :
- J=0, O=1, I=2, N=3, _=4, R=5, O=6, O=7, M=8, _=9, B=10, Y=11, _=12, N=13, A=14, M=15, E=16, **:=17**

Donc :
- `substring(17)` = `":wac"` ❌ (commence à l'index 17, qui est le ':')
- `substring(18)` = `"wac"` ✓ (commence après le ':')

## Correction

✅ **Corrigé** : Changé `substring(17)` en `substring(18)` dans `ChatServer.java` ligne 220.

## Action Requise

**RELANCEZ LE SERVEUR** pour que la correction prenne effet !

Après relance, vous devriez voir :
```
JOIN_ROOM_BY_NAME reçu
Commande complète: 'JOIN_ROOM_BY_NAME:wac'
Nom extrait: 'wac' (longueur: 3)
...
✓✓✓ TROUVÉ avec requête directe: ID=3, Name='wac'
```

