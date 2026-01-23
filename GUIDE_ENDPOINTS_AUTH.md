# 📚 Guide des Endpoints d'Authentification

## 🎯 Vue d'ensemble

Vous avez maintenant **3 endpoints d'authentification** :

1. **POST `/api/auth/register`** - Enregistrement avec email/password
2. **POST `/api/auth/login`** - Connexion avec email/password
3. **POST `/api/auth/google`** - Enregistrement/Connexion avec Google

---

## 1️⃣ POST `/api/auth/register` - Enregistrement

### Description
Enregistre un nouvel utilisateur avec email/password. Le frontend doit d'abord créer le compte Firebase, puis envoyer les informations au backend.

### Flux complet

```
1. Frontend : Créer le compte Firebase
   → createUserWithEmailAndPassword(email, password)

2. Frontend : Obtenir le token Firebase
   → user.getIdToken()

3. Frontend : Appeler le backend
   → POST /api/auth/register
   → Body: { firstName, lastName, email, phone, password }
   → Header: Authorization: Bearer <firebase_token>
```

### Exemple Flutter

```dart
Future<void> register(String firstName, String lastName, String email, String phone, String password) async {
  try {
    // 1. Créer le compte Firebase
    UserCredential userCredential = await FirebaseAuth.instance
        .createUserWithEmailAndPassword(email: email, password: password);
    
    // 2. Obtenir le token Firebase
    String? idToken = await userCredential.user?.getIdToken();
    
    if (idToken == null) {
      throw Exception("Impossible d'obtenir le token Firebase");
    }
    
    // 3. Appeler le backend
    final response = await http.post(
      Uri.parse('http://localhost:8080/api/auth/register'),
      headers: {
        'Authorization': 'Bearer $idToken',
        'Content-Type': 'application/json',
      },
      body: jsonEncode({
        'firstName': firstName,
        'lastName': lastName,
        'email': email,
        'phone': phone,
        'password': password, // Le backend ne l'utilise pas, mais requis pour validation
      }),
    );
    
    if (response.statusCode == 200) {
      final data = jsonDecode(response.body);
      print('Inscription réussie: ${data['data']['user']}');
    } else {
      final error = jsonDecode(response.body);
      print('Erreur: ${error['message']}');
    }
  } catch (e) {
    print('Erreur: $e');
  }
}
```

### Exemple Angular

```typescript
async register(firstName: string, lastName: string, email: string, phone: string, password: string) {
  try {
    // 1. Créer le compte Firebase
    const userCredential = await signInWithEmailAndPassword(this.auth, email, password);
    
    // 2. Obtenir le token Firebase
    const idToken = await getIdToken(userCredential.user);
    
    // 3. Appeler le backend
    const response = await fetch('http://localhost:8080/api/auth/register', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${idToken}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        firstName,
        lastName,
        email,
        phone,
        password, // Le backend ne l'utilise pas, mais requis pour validation
      }),
    });
    
    const data = await response.json();
    if (response.ok) {
      console.log('Inscription réussie:', data.data.user);
    } else {
      console.error('Erreur:', data.message);
    }
  } catch (error) {
    console.error('Erreur:', error);
  }
}
```

### Requête

**URL:** `POST http://localhost:8080/api/auth/register`

**Headers:**
```
Authorization: Bearer <firebase_id_token>
Content-Type: application/json
```

**Body:**
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "+33612345678",
  "password": "password123"
}
```

### Réponse (succès)

```json
{
  "success": true,
  "message": "Inscription réussie",
  "data": {
    "user": {
      "id": 1,
      "firebaseUid": "abc123...",
      "firstName": "John",
      "lastName": "Doe",
      "email": "john.doe@example.com",
      "phone": "+33612345678",
      "role": "CLIENT"
    },
    "message": "Inscription réussie",
    "firebaseToken": "eyJhbGciOiJSUzI1NiIs..."
  }
}
```

### Erreurs possibles

- **400** : Email déjà utilisé
- **401** : Token Firebase invalide
- **400** : Validation échouée (champs manquants/invalides)

---

## 2️⃣ POST `/api/auth/login` - Connexion

### Description
Connecte un utilisateur avec email/password. Le frontend doit d'abord se connecter à Firebase, puis envoyer les informations au backend.

### Flux complet

```
1. Frontend : Se connecter à Firebase
   → signInWithEmailAndPassword(email, password)

2. Frontend : Obtenir le token Firebase
   → user.getIdToken()

3. Frontend : Appeler le backend
   → POST /api/auth/login
   → Body: { email, password }
   → Header: Authorization: Bearer <firebase_token>
```

### Exemple Flutter

```dart
Future<void> login(String email, String password) async {
  try {
    // 1. Se connecter à Firebase
    UserCredential userCredential = await FirebaseAuth.instance
        .signInWithEmailAndPassword(email: email, password: password);
    
    // 2. Obtenir le token Firebase
    String? idToken = await userCredential.user?.getIdToken();
    
    if (idToken == null) {
      throw Exception("Impossible d'obtenir le token Firebase");
    }
    
    // 3. Appeler le backend
    final response = await http.post(
      Uri.parse('http://localhost:8080/api/auth/login'),
      headers: {
        'Authorization': 'Bearer $idToken',
        'Content-Type': 'application/json',
      },
      body: jsonEncode({
        'email': email,
        'password': password, // Le backend ne l'utilise pas, mais requis pour validation
      }),
    );
    
    if (response.statusCode == 200) {
      final data = jsonDecode(response.body);
      print('Connexion réussie: ${data['data']['user']}');
    } else {
      final error = jsonDecode(response.body);
      print('Erreur: ${error['message']}');
    }
  } catch (e) {
    print('Erreur: $e');
  }
}
```

### Exemple Angular

```typescript
async login(email: string, password: string) {
  try {
    // 1. Se connecter à Firebase
    const userCredential = await signInWithEmailAndPassword(this.auth, email, password);
    
    // 2. Obtenir le token Firebase
    const idToken = await getIdToken(userCredential.user);
    
    // 3. Appeler le backend
    const response = await fetch('http://localhost:8080/api/auth/login', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${idToken}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        email,
        password, // Le backend ne l'utilise pas, mais requis pour validation
      }),
    });
    
    const data = await response.json();
    if (response.ok) {
      console.log('Connexion réussie:', data.data.user);
    } else {
      console.error('Erreur:', data.message);
    }
  } catch (error) {
    console.error('Erreur:', error);
  }
}
```

### Requête

**URL:** `POST http://localhost:8080/api/auth/login`

**Headers:**
```
Authorization: Bearer <firebase_id_token>
Content-Type: application/json
```

**Body:**
```json
{
  "email": "john.doe@example.com",
  "password": "password123"
}
```

### Réponse (succès)

```json
{
  "success": true,
  "message": "Connexion réussie",
  "data": {
    "user": {
      "id": 1,
      "firebaseUid": "abc123...",
      "firstName": "John",
      "lastName": "Doe",
      "email": "john.doe@example.com",
      "phone": "+33612345678",
      "role": "CLIENT"
    },
    "message": "Connexion réussie",
    "firebaseToken": "eyJhbGciOiJSUzI1NiIs..."
  }
}
```

### Erreurs possibles

- **401** : Email ou mot de passe incorrect (géré par Firebase)
- **401** : Token Firebase invalide
- **400** : Validation échouée

---

## 3️⃣ POST `/api/auth/google` - Authentification Google

### Description
Enregistre ou connecte un utilisateur avec Google. Le frontend doit d'abord se connecter avec Google via Firebase, puis envoyer les informations au backend.

### Flux complet

```
1. Frontend : Se connecter avec Google
   → signInWithGoogle()

2. Frontend : Obtenir le token Firebase
   → user.getIdToken()

3. Frontend : Appeler le backend
   → POST /api/auth/google
   → Body: { firebaseToken, firstName, lastName, phone }
```

### Exemple Flutter

```dart
Future<void> loginWithGoogle() async {
  try {
    // 1. Se connecter avec Google
    final GoogleSignInAccount? googleUser = await GoogleSignIn().signIn();
    final GoogleSignInAuthentication googleAuth = await googleUser!.authentication;
    
    final credential = GoogleAuthProvider.credential(
      accessToken: googleAuth.accessToken,
      idToken: googleAuth.idToken,
    );
    
    UserCredential userCredential = await FirebaseAuth.instance
        .signInWithCredential(credential);
    
    // 2. Obtenir le token Firebase
    String? idToken = await userCredential.user?.getIdToken();
    
    if (idToken == null) {
      throw Exception("Impossible d'obtenir le token Firebase");
    }
    
    // 3. Extraire les informations depuis Google
    String firstName = googleUser.displayName?.split(' ').first ?? "User";
    String lastName = googleUser.displayName?.split(' ').skip(1).join(' ') ?? "Name";
    String phone = ""; // Google ne fournit pas le téléphone par défaut
    
    // 4. Appeler le backend
    final response = await http.post(
      Uri.parse('http://localhost:8080/api/auth/google'),
      headers: {
        'Content-Type': 'application/json',
      },
      body: jsonEncode({
        'firebaseToken': idToken,
        'firstName': firstName,
        'lastName': lastName,
        'phone': phone,
      }),
    );
    
    if (response.statusCode == 200) {
      final data = jsonDecode(response.body);
      print('Authentification Google réussie: ${data['data']['user']}');
    } else {
      final error = jsonDecode(response.body);
      print('Erreur: ${error['message']}');
    }
  } catch (e) {
    print('Erreur: $e');
  }
}
```

### Exemple Angular

```typescript
async loginWithGoogle() {
  try {
    // 1. Se connecter avec Google
    const provider = new GoogleAuthProvider();
    const userCredential = await signInWithPopup(this.auth, provider);
    
    // 2. Obtenir le token Firebase
    const idToken = await getIdToken(userCredential.user);
    
    // 3. Extraire les informations depuis Google
    const displayName = userCredential.user.displayName || '';
    const nameParts = displayName.split(' ');
    const firstName = nameParts[0] || 'User';
    const lastName = nameParts.slice(1).join(' ') || 'Name';
    const phone = ''; // Google ne fournit pas le téléphone par défaut
    
    // 4. Appeler le backend
    const response = await fetch('http://localhost:8080/api/auth/google', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        firebaseToken: idToken,
        firstName,
        lastName,
        phone,
      }),
    });
    
    const data = await response.json();
    if (response.ok) {
      console.log('Authentification Google réussie:', data.data.user);
    } else {
      console.error('Erreur:', data.message);
    }
  } catch (error) {
    console.error('Erreur:', error);
  }
}
```

### Requête

**URL:** `POST http://localhost:8080/api/auth/google`

**Headers:**
```
Content-Type: application/json
```

**Body:**
```json
{
  "firebaseToken": "eyJhbGciOiJSUzI1NiIs...",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+33612345678"
}
```

### Réponse (succès)

```json
{
  "success": true,
  "message": "Authentification Google réussie",
  "data": {
    "user": {
      "id": 1,
      "firebaseUid": "abc123...",
      "firstName": "John",
      "lastName": "Doe",
      "email": "john.doe@gmail.com",
      "phone": "+33612345678",
      "role": "CLIENT"
    },
    "message": "Authentification Google réussie",
    "firebaseToken": "eyJhbGciOiJSUzI1NiIs..."
  }
}
```

### Erreurs possibles

- **401** : Token Firebase invalide
- **400** : Validation échouée (champs manquants/invalides)

---

## 📝 Notes importantes

### 1. Ordre des opérations

**Toujours :**
1. Authentifier avec Firebase d'abord
2. Obtenir le token Firebase
3. Appeler le backend avec le token

### 2. Gestion des erreurs Firebase

Si Firebase retourne une erreur (email déjà utilisé, mot de passe incorrect, etc.), le backend ne sera jamais appelé. Gérez ces erreurs côté frontend.

### 3. Token Firebase

- Les tokens expirent après **1 heure**
- Utilisez `getIdToken(true)` pour forcer un refresh
- Stockez le token pour les requêtes suivantes

### 4. Validation

Le backend valide :
- ✅ Format email
- ✅ Longueur des champs
- ✅ Champs obligatoires
- ✅ Email unique (pour register)

---

## 🎯 Résumé des endpoints

| Endpoint | Méthode | Authentification Firebase | Body |
|----------|---------|---------------------------|------|
| `/api/auth/register` | POST | Créer compte Firebase d'abord | firstName, lastName, email, phone, password |
| `/api/auth/login` | POST | Se connecter à Firebase d'abord | email, password |
| `/api/auth/google` | POST | Se connecter avec Google d'abord | firebaseToken, firstName, lastName, phone |
| `/api/auth/me` | POST | Token dans header | - |
| `/api/auth/profile` | GET | Token dans header | - |

---

## ✅ Checklist d'implémentation

Pour chaque endpoint dans votre frontend :

- [ ] Créer/se connecter avec Firebase d'abord
- [ ] Obtenir le token Firebase avec `getIdToken()`
- [ ] Envoyer le token dans le header `Authorization: Bearer <token>`
- [ ] Gérer les erreurs Firebase (email déjà utilisé, etc.)
- [ ] Gérer les erreurs backend (validation, etc.)
- [ ] Stocker le token pour les requêtes suivantes
- [ ] Rafraîchir le token si expiré

---

---

## 🔑 Mot de passe oublié (Forgot Password)

Pour réinitialiser le mot de passe, vous n'avez pas besoin du backend. Vous devez utiliser directement le SDK Firebase dans votre application.

### Exemple Flutter
```dart
Future<void> resetPassword(String email) async {
  try {
    await FirebaseAuth.instance.sendPasswordResetEmail(email: email);
    print("Email de réinitialisation envoyé !");
  } catch (e) {
    print("Erreur: $e");
  }
}
```

### Exemple Angular
```typescript
import { getAuth, sendPasswordResetEmail } from "firebase/auth";

async resetPassword(email: string) {
  const auth = getAuth();
  try {
    await sendPasswordResetEmail(auth, email);
    console.log("Email de réinitialisation envoyé !");
  } catch (error) {
    console.error("Erreur:", error);
  }
}
```

---

Bon développement ! 🚀
