# 📋 Résumé : Enregistrement et Authentification

## ✅ Ce qui a été implémenté

### 🔐 **Authentification Firebase**

L'authentification est **100% gérée par Firebase** :
- ✅ Email/Password
- ✅ Google Sign-In
- ✅ (Optionnel) OTP SMS

**Le backend ne gère PAS l'authentification directement** - il vérifie uniquement les tokens Firebase.

---

### 📝 **Enregistrement (Auto-création)**

L'enregistrement est **automatique** lors de la première authentification :

1. **L'utilisateur s'authentifie via Firebase** (Flutter/Angular)
   - Crée un compte Firebase avec email/password OU
   - Se connecte avec Google

2. **Firebase retourne un ID Token**

3. **Le backend vérifie le token et crée automatiquement l'utilisateur dans MySQL**
   - Si l'utilisateur n'existe pas → **Création automatique**
   - Si l'utilisateur existe déjà → **Récupération**

**Pas besoin d'endpoint d'enregistrement séparé !** 🎉

---

## 🔄 Flux complet

```
┌─────────────┐
│   Flutter   │
│   Angular   │
└──────┬──────┘
       │
       │ 1. Authentification Firebase
       │    (signInWithEmailAndPassword / signInWithGoogle)
       │
       ▼
┌─────────────────┐
│  Firebase Auth  │
└──────┬──────────┘
       │
       │ 2. Retourne Firebase ID Token
       │
       ▼
┌─────────────┐
│   Flutter   │
│   Angular   │
└──────┬──────┘
       │
       │ 3. POST /api/auth/me
       │    Authorization: Bearer <firebase_token>
       │
       ▼
┌─────────────────┐
│  Spring Boot    │
│  Backend        │
└──────┬──────────┘
       │
       │ 4. Vérifie le token Firebase
       │    (Firebase Admin SDK)
       │
       │ 5. Cherche l'utilisateur dans MySQL
       │    - Par firebase_uid OU
       │    - Par email
       │
       │ 6. Si n'existe pas :
       │    → Crée l'utilisateur automatiquement
       │    → Rôle: CLIENT par défaut
       │
       │ 7. Retourne les infos de l'utilisateur
       │
       ▼
┌─────────────┐
│   Flutter   │
│   Angular   │
└─────────────┘
```

---

## 📡 Endpoints disponibles

### 1. **POST `/api/auth/me`** - Vérification et création/récupération

**Fonction :**
- Vérifie le token Firebase
- Crée l'utilisateur dans MySQL s'il n'existe pas
- Récupère l'utilisateur s'il existe déjà
- Retourne les informations de l'utilisateur

**Requête :**
```http
POST /api/auth/me
Authorization: Bearer <firebase_id_token>
Content-Type: application/json
```

**Réponse (succès) :**
```json
{
  "success": true,
  "message": "Authentification réussie",
  "data": {
    "user": {
      "id": 1,
      "firebaseUid": "abc123...",
      "firstName": "John",
      "lastName": "Doe",
      "email": "john@example.com",
      "phone": "+33612345678",
      "role": "CLIENT"
    },
    "message": "Utilisateur authentifié avec succès"
  }
}
```

**Quand l'utiliser :**
- ✅ Après chaque authentification Firebase (première connexion)
- ✅ Pour créer/récupérer l'utilisateur dans MySQL
- ✅ Pour obtenir les informations de l'utilisateur

---

### 2. **GET `/api/auth/profile`** - Récupérer le profil

**Fonction :**
- Retourne les informations de l'utilisateur actuellement authentifié
- Nécessite un token Firebase valide dans le header

**Requête :**
```http
GET /api/auth/profile
Authorization: Bearer <firebase_id_token>
```

**Réponse (succès) :**
```json
{
  "success": true,
  "message": "Profil récupéré avec succès",
  "data": {
    "id": 1,
    "firebaseUid": "abc123...",
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "phone": "+33612345678",
    "role": "CLIENT"
  }
}
```

**Quand l'utiliser :**
- ✅ Pour récupérer le profil de l'utilisateur connecté
- ✅ Après authentification (pour vérifier les données)

---

## 📊 Modèle de données User

```java
User {
  id: Long                    // Auto-généré
  firebaseUid: String         // Unique, depuis Firebase
  firstName: String           // Depuis Firebase (name) ou "User"
  lastName: String             // Depuis Firebase (name) ou "Name"
  email: String               // Depuis Firebase (unique)
  phone: String               // Depuis Firebase (phone_number) ou ""
  role: Role                  // CLIENT par défaut
}
```

**Champs récupérés depuis Firebase :**
- ✅ `firebase_uid` : UID unique Firebase
- ✅ `email` : Email de l'utilisateur
- ✅ `name` : Nom complet (divisé en firstName/lastName)
- ✅ `phone_number` : Téléphone (si disponible)

**Champs par défaut :**
- ✅ `role` : Toujours `CLIENT` pour le Sprint 1
- ✅ `firstName` : "User" si non disponible
- ✅ `lastName` : "Name" si non disponible
- ✅ `phone` : "" (chaîne vide) si non disponible

---

## 🔒 Sécurité

### Authentification
- ✅ **100% Firebase** - Le backend ne stocke pas de mots de passe
- ✅ **Vérification du token** à chaque requête
- ✅ **Auto-création sécurisée** - Seuls les utilisateurs authentifiés Firebase peuvent créer un compte

### Autorisation
- ✅ **Rôles** : CLIENT par défaut (peut être étendu plus tard)
- ✅ **Spring Security** : Protège les endpoints avec FirebaseTokenFilter

---

## 🎯 Cas d'usage

### Scénario 1 : Nouvel utilisateur (Première connexion)

1. **Flutter/Angular :**
   ```dart
   // Créer un compte Firebase
   UserCredential userCredential = await FirebaseAuth.instance
       .createUserWithEmailAndPassword(email: email, password: password);
   
   // Obtenir le token
   String? idToken = await userCredential.user?.getIdToken();
   ```

2. **Appeler le backend :**
   ```dart
   POST /api/auth/me
   Authorization: Bearer <idToken>
   ```

3. **Résultat :**
   - ✅ Utilisateur créé dans Firebase
   - ✅ Utilisateur créé automatiquement dans MySQL
   - ✅ Retourne les informations de l'utilisateur

---

### Scénario 2 : Utilisateur existant (Connexion)

1. **Flutter/Angular :**
   ```dart
   // Se connecter avec Firebase
   UserCredential userCredential = await FirebaseAuth.instance
       .signInWithEmailAndPassword(email: email, password: password);
   
   // Obtenir le token
   String? idToken = await userCredential.user?.getIdToken();
   ```

2. **Appeler le backend :**
   ```dart
   POST /api/auth/me
   Authorization: Bearer <idToken>
   ```

3. **Résultat :**
   - ✅ Utilisateur authentifié par Firebase
   - ✅ Utilisateur récupéré depuis MySQL (pas de création)
   - ✅ Retourne les informations de l'utilisateur

---

### Scénario 3 : Google Sign-In

1. **Flutter/Angular :**
   ```dart
   // Se connecter avec Google
   GoogleSignInAccount? googleUser = await GoogleSignIn().signIn();
   GoogleSignInAuthentication googleAuth = await googleUser!.authentication;
   
   // Créer les credentials Firebase
   OAuthCredential credential = GoogleAuthProvider.credential(
     accessToken: googleAuth.accessToken,
     idToken: googleAuth.idToken,
   );
   
   // Se connecter à Firebase
   UserCredential userCredential = await FirebaseAuth.instance
       .signInWithCredential(credential);
   
   // Obtenir le token
   String? idToken = await userCredential.user?.getIdToken();
   ```

2. **Appeler le backend :**
   ```dart
   POST /api/auth/me
   Authorization: Bearer <idToken>
   ```

3. **Résultat :**
   - ✅ Utilisateur créé/récupéré automatiquement
   - ✅ firstName/lastName extraits du nom Google
   - ✅ email récupéré depuis Google

---

## ⚠️ Points importants

### ✅ Ce qui fonctionne

- ✅ Authentification Firebase (Email/Password, Google)
- ✅ Auto-création des utilisateurs dans MySQL
- ✅ Vérification des tokens Firebase
- ✅ Récupération du profil utilisateur
- ✅ Gestion des rôles (CLIENT par défaut)

### ❌ Ce qui n'est PAS implémenté

- ❌ Endpoint d'enregistrement séparé (pas nécessaire - auto-création)
- ❌ Endpoint de login séparé (Firebase gère ça)
- ❌ Modification du profil utilisateur (à implémenter plus tard)
- ❌ Changement de mot de passe (Firebase gère ça)
- ❌ Suppression de compte (à implémenter plus tard)

### 🔮 Pour les prochains sprints

- 📝 Endpoint pour mettre à jour le profil (firstName, lastName, phone)
- 📝 Endpoint pour ajouter des informations avancées
- 📝 Gestion des rôles ARTISAN
- 📝 Upload de photo de profil

---

## 📝 Résumé en une phrase

**L'enregistrement et l'authentification sont gérés par Firebase, et le backend crée automatiquement l'utilisateur dans MySQL lors de la première authentification.**

---

## 🔑 Mot de passe oublié (Forgot Password)

Comme l'authentification est gérée par Firebase, la réinitialisation du mot de passe se fait **directement depuis le frontend** sans passer par le backend.

### Pourquoi ?
- Firebase gère l'envoi de l'email.
- Firebase fournit le lien sécurisé.
- Firebase propose une page de réinitialisation automatique.

### Comment faire ?
Il suffit d'appeler la fonction Firebase dans votre frontend (Flutter/Angular) avec l'email de l'utilisateur.
