# 🔑 Comment obtenir un Firebase ID Token pour tester

## ⚠️ Problème courant

L'erreur **"Failed to parse Firebase ID Token"** signifie que vous n'envoyez pas un **vrai Firebase ID Token**.

Un Firebase ID Token est différent d'un :
- ❌ Custom Token
- ❌ Access Token
- ❌ Refresh Token
- ❌ API Key

---

## ✅ Solution : Obtenir un vrai Firebase ID Token

### Méthode 1 : Depuis Flutter (Recommandé)

```dart
import 'package:firebase_auth/firebase_auth.dart';

// Après authentification Firebase
User? user = FirebaseAuth.instance.currentUser;

if (user != null) {
  // Obtenir le Firebase ID Token
  String? idToken = await user.getIdToken();
  
  print('Firebase ID Token: $idToken');
  
  // Utiliser ce token pour appeler votre backend
  // Authorization: Bearer $idToken
}
```

**Exemple complet :**
```dart
Future<void> loginWithEmail(String email, String password) async {
  try {
    UserCredential userCredential = await FirebaseAuth.instance.signInWithEmailAndPassword(
      email: email,
      password: password,
    );
    
    // Obtenir le Firebase ID Token
    String? idToken = await userCredential.user?.getIdToken();
    
    if (idToken != null) {
      // Appeler votre backend
      final response = await http.post(
        Uri.parse('http://localhost:8080/api/auth/me'),
        headers: {
          'Authorization': 'Bearer $idToken',
          'Content-Type': 'application/json',
        },
      );
      
      print('Response: ${response.body}');
    }
  } catch (e) {
    print('Error: $e');
  }
}
```

---

### Méthode 2 : Depuis Angular (Recommandé)

```typescript
import { AngularFireAuth } from '@angular/fire/auth';
import { getAuth, signInWithEmailAndPassword, getIdToken } from 'firebase/auth';

async loginWithEmail(email: string, password: string) {
  const auth = getAuth();
  
  try {
    const userCredential = await signInWithEmailAndPassword(auth, email, password);
    const user = userCredential.user;
    
    // Obtenir le Firebase ID Token
    const idToken = await getIdToken(user);
    
    console.log('Firebase ID Token:', idToken);
    
    // Appeler votre backend
    const response = await fetch('http://localhost:8080/api/auth/me', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${idToken}`,
        'Content-Type': 'application/json',
      },
    });
    
    const data = await response.json();
    console.log('Response:', data);
  } catch (error) {
    console.error('Error:', error);
  }
}
```

---

### Méthode 3 : Depuis Firebase Console (Pour test uniquement)

⚠️ **Cette méthode nécessite l'utilisation de l'API REST Firebase directement.**

1. **Créer un utilisateur de test dans Firebase Console :**
   - Allez dans Authentication > Users
   - Cliquez sur "Add user"
   - Créez un utilisateur avec email/password

2. **Obtenir un token via l'API REST Firebase :**

```bash
# Récupérez votre API Key depuis Firebase Console > Project Settings > General
API_KEY="VOTRE_API_KEY"

# Obtenir un token (remplacez email et password)
curl -X POST "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=${API_KEY}" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "testpassword123",
    "returnSecureToken": true
  }'
```

La réponse contiendra un `idToken` - c'est votre Firebase ID Token !

---

### Méthode 4 : Script Node.js pour tester

Créez un fichier `test-firebase-token.js` :

```javascript
const admin = require('firebase-admin');
const serviceAccount = require('./serviceAccountKey.json');

// Initialiser Firebase Admin
admin.initializeApp({
  credential: admin.credential.cert(serviceAccount)
});

// Créer un custom token (pour tester)
const uid = 'test-user-123';
admin.auth().createCustomToken(uid)
  .then((customToken) => {
    console.log('Custom Token:', customToken);
    console.log('\n⚠️ ATTENTION: Ceci est un CUSTOM TOKEN, pas un ID TOKEN!');
    console.log('Pour obtenir un ID TOKEN, vous devez:');
    console.log('1. Utiliser ce custom token dans votre app Flutter/Angular');
    console.log('2. Appeler signInWithCustomToken()');
    console.log('3. Récupérer l\'ID Token avec getIdToken()');
  })
  .catch((error) => {
    console.error('Error:', error);
  });
```

---

## 🔍 Vérifier que vous avez un vrai Firebase ID Token

Un Firebase ID Token est un **JWT** (JSON Web Token) avec cette structure :

```
eyJhbGciOiJSUzI1NiIsImtpZCI6Ij...  ← Header (base64)
.eyJhdWQiOiJwcm9qZWN0LWlkIiw...  ← Payload (base64)
.SflKxwRJSMeKKF2QT4fwpMeJf...  ← Signature (base64)
```

**Caractéristiques :**
- ✅ 3 parties séparées par des points (.)
- ✅ Très long (généralement 1000+ caractères)
- ✅ Commence par `eyJ` (base64 de `{"`)

**Pour décoder le token (juste pour vérifier) :**
```bash
# Extraire le payload (partie du milieu)
echo "VOTRE_TOKEN" | cut -d. -f2 | base64 -d | jq
```

Vous devriez voir quelque chose comme :
```json
{
  "iss": "https://securetoken.google.com/...",
  "aud": "votre-project-id",
  "auth_time": 1234567890,
  "user_id": "abc123...",
  "email": "user@example.com",
  ...
}
```

---

## 🧪 Tester avec Postman

1. **Obtenez un Firebase ID Token** depuis votre app Flutter/Angular
2. **Dans Postman :**
   - Méthode : `POST`
   - URL : `http://localhost:8080/api/auth/me`
   - Headers :
     - `Authorization: Bearer VOTRE_FIREBASE_ID_TOKEN`
     - `Content-Type: application/json`

**⚠️ Important :**
- Le token doit être collé **directement** après "Bearer " (avec un espace)
- Pas de guillemets autour du token
- Le token ne doit pas être tronqué

---

## 🐛 Erreurs courantes

### Erreur : "Failed to parse Firebase ID token"

**Causes possibles :**
1. ❌ Vous utilisez un Custom Token au lieu d'un ID Token
2. ❌ Le token est expiré (les ID Tokens expirent après 1 heure)
3. ❌ Le token est tronqué ou mal formaté
4. ❌ Vous utilisez un Access Token ou autre type de token

**Solution :**
- Obtenez un **nouveau** Firebase ID Token depuis votre app Flutter/Angular
- Utilisez `getIdToken()` ou `getIdToken(true)` pour forcer un refresh

### Erreur : "Token expired"

**Solution :**
```dart
// Flutter - Forcer un nouveau token
String? idToken = await user.getIdToken(true); // true = force refresh
```

```typescript
// Angular - Forcer un nouveau token
const idToken = await getIdToken(user, true); // true = force refresh
```

---

## 📝 Checklist

Avant d'appeler votre backend, vérifiez :

- [ ] J'ai un Firebase ID Token (pas un custom token)
- [ ] Le token n'est pas expiré (obtenu il y a moins d'1 heure)
- [ ] Le token est complet (3 parties séparées par des points)
- [ ] Le header Authorization est au format : `Bearer <token>` (avec un espace)
- [ ] Le token n'a pas d'espaces ou de retours à la ligne

---

## 🎯 Exemple de requête complète

**cURL :**
```bash
curl -X POST http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer eyJhbGciOiJSUzI1NiIsImtpZCI6Ij..." \
  -H "Content-Type: application/json"
```

**JavaScript (fetch) :**
```javascript
const idToken = await user.getIdToken();

const response = await fetch('http://localhost:8080/api/auth/me', {
  method: 'POST',
  headers: {
    'Authorization': `Bearer ${idToken}`,
    'Content-Type': 'application/json',
  },
});

const data = await response.json();
console.log(data);
```

---

## 💡 Astuce

Pour déboguer, ajoutez un log dans votre code Flutter/Angular :

```dart
// Flutter
String? idToken = await user.getIdToken();
print('Token length: ${idToken?.length}'); // Devrait être > 1000
print('Token parts: ${idToken?.split('.').length}'); // Devrait être 3
```

Si le token a moins de 1000 caractères ou n'a pas 3 parties, ce n'est **pas** un Firebase ID Token valide.
