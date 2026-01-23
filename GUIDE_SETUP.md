# Guide de Configuration - Firebase Authentication Backend

## 📋 Prérequis

- Java 17 installé
- Maven installé
- MySQL installé et démarré
- Un compte Google (pour Firebase Console)

---

## 🔥 ÉTAPE 1 : Configuration Firebase

### 1.1 Créer un projet Firebase

1. Allez sur [Firebase Console](https://console.firebase.google.com/)
2. Cliquez sur **"Ajouter un projet"** ou **"Add project"**
3. Entrez le nom du projet (ex: `artisanlink`)
4. Suivez les étapes pour créer le projet

### 1.2 Activer Firebase Authentication

1. Dans votre projet Firebase, allez dans **Authentication**
2. Cliquez sur **"Get started"** ou **"Commencer"**
3. Activez les méthodes d'authentification :
   - ✅ **Email/Password** (obligatoire)
   - ✅ **Google** (recommandé)
   - ✅ **Phone** (optionnel pour OTP SMS)

### 1.3 Télécharger le fichier de clé de service

1. Dans Firebase Console, allez dans **Paramètres du projet** (icône ⚙️)
2. Allez dans l'onglet **"Comptes de service"** ou **"Service accounts"**
3. Cliquez sur **"Générer une nouvelle clé privée"** ou **"Generate new private key"**
4. Un fichier JSON sera téléchargé (ex: `artisanlink-firebase-adminsdk-xxxxx.json`)

### 1.4 Placer le fichier dans le projet

1. Renommez le fichier téléchargé en `serviceAccountKey.json`
2. Placez-le dans : `src/main/resources/serviceAccountKey.json`

**⚠️ IMPORTANT :**
- Ne commitez JAMAIS ce fichier dans Git (il contient des clés secrètes)
- Vérifiez qu'il est dans `.gitignore`

---

## 🗄️ ÉTAPE 2 : Configuration MySQL

### 2.1 Vérifier MySQL

1. Assurez-vous que MySQL est installé et démarré
2. Vérifiez que vous pouvez vous connecter avec :
   ```bash
   mysql -u root -p
   ```

### 2.2 Configurer les identifiants

Ouvrez `src/main/resources/application.yml` et modifiez si nécessaire :

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/pfe_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root          # ← Modifiez si différent
    password: ""            # ← Modifiez si vous avez un mot de passe
```

**Note :** La base de données `pfe_db` sera créée automatiquement au premier démarrage.

---

## 🔧 ÉTAPE 3 : Configuration de l'application

### 3.1 Vérifier le chemin du fichier Firebase

Dans `src/main/resources/application.yml`, vérifiez :

```yaml
firebase:
  config-path: serviceAccountKey.json
```

Si vous placez le fichier ailleurs, modifiez le chemin (ex: `config/firebase/serviceAccountKey.json`)

### 3.2 Nettoyer et compiler le projet

```bash
# Nettoyer le projet
mvn clean

# Compiler le projet
mvn compile

# Installer les dépendances
mvn install
```

---

## 🚀 ÉTAPE 4 : Démarrer l'application

### 4.1 Démarrer Spring Boot

```bash
mvn spring-boot:run
```

Ou depuis votre IDE (IntelliJ IDEA, Eclipse, VS Code) :
- Exécutez la classe `ArtisanLinkApplication.java`

### 4.2 Vérifier que l'application démarre

Vous devriez voir dans les logs :
```
Started ArtisanLinkApplication in X.XXX seconds
```

Si vous voyez une erreur concernant Firebase :
- Vérifiez que `serviceAccountKey.json` est bien dans `src/main/resources/`
- Vérifiez que le fichier JSON est valide

---

## 🧪 ÉTAPE 5 : Tester les endpoints

### 5.1 Obtenir un token Firebase

**Option A : Depuis Flutter/Angular (recommandé)**
- Utilisez votre application frontend pour vous authentifier
- Récupérez le token Firebase ID Token

**Option B : Depuis Firebase Console (pour test)**
1. Allez dans Authentication > Users
2. Créez un utilisateur de test
3. Utilisez l'API Firebase pour obtenir un token (voir section 5.2)

### 5.2 Tester POST /api/auth/me

**Avec cURL :**
```bash
curl -X POST http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer VOTRE_FIREBASE_TOKEN_ICI" \
  -H "Content-Type: application/json"
```

**Avec Postman :**
1. Méthode : `POST`
2. URL : `http://localhost:8080/api/auth/me`
3. Headers :
   - `Authorization: Bearer VOTRE_FIREBASE_TOKEN_ICI`
   - `Content-Type: application/json`

**Réponse attendue :**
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
      "email": "john.doe@example.com",
      "phone": "+33612345678",
      "role": "CLIENT"
    },
    "message": "Utilisateur authentifié avec succès"
  }
}
```

### 5.3 Tester GET /api/auth/profile

**Avec cURL :**
```bash
curl -X GET http://localhost:8080/api/auth/profile \
  -H "Authorization: Bearer VOTRE_FIREBASE_TOKEN_ICI"
```

**Avec Postman :**
1. Méthode : `GET`
2. URL : `http://localhost:8080/api/auth/profile`
3. Headers :
   - `Authorization: Bearer VOTRE_FIREBASE_TOKEN_ICI`

**Réponse attendue :**
```json
{
  "success": true,
  "message": "Profil récupéré avec succès",
  "data": {
    "id": 1,
    "firebaseUid": "abc123...",
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phone": "+33612345678",
    "role": "CLIENT"
  }
}
```

---

## ✅ ÉTAPE 6 : Vérifications finales

### 6.1 Vérifier la base de données

Connectez-vous à MySQL :
```bash
mysql -u root -p
```

Vérifiez que la table `users` existe :
```sql
USE pfe_db;
SHOW TABLES;
DESCRIBE users;
```

Vérifiez qu'un utilisateur a été créé :
```sql
SELECT * FROM users;
```

### 6.2 Vérifier les logs

Dans les logs de l'application, vous devriez voir :
- ✅ Connexion à MySQL réussie
- ✅ Firebase initialisé
- ✅ Tables créées/mises à jour

---

## 🐛 Résolution des problèmes courants

### Erreur : "FirebaseApp not initialized"

**Solution :**
- Vérifiez que `serviceAccountKey.json` est dans `src/main/resources/`
- Vérifiez que le chemin dans `application.yml` est correct
- Redémarrez l'application

### Erreur : "Token Firebase invalide"

**Solution :**
- Vérifiez que le token n'est pas expiré (les tokens Firebase expirent après 1 heure)
- Vérifiez que vous utilisez un Firebase ID Token (pas un custom token)
- Vérifiez que le token est bien préfixé par "Bearer " dans le header

### Erreur : "Cannot connect to MySQL"

**Solution :**
- Vérifiez que MySQL est démarré
- Vérifiez les identifiants dans `application.yml`
- Vérifiez que le port 3306 est accessible

### Erreur : "Email already exists"

**Solution :**
- C'est normal si l'utilisateur existe déjà
- L'utilisateur sera récupéré au lieu d'être créé

---

## 📝 Notes importantes

1. **Sécurité :**
   - Ne commitez JAMAIS `serviceAccountKey.json` dans Git
   - Utilisez des variables d'environnement pour la production
   - Limitez les accès Firebase aux IPs autorisées en production

2. **Performance :**
   - Les tokens Firebase sont vérifiés à chaque requête
   - Firebase met en cache les clés publiques (pas de problème de performance)

3. **Évolution future :**
   - La structure est prête pour les prochains sprints
   - Les utilisateurs sont créés automatiquement lors de la première authentification
   - Le rôle par défaut est CLIENT (peut être modifié plus tard)

---

## 🎯 Prochaines étapes

Une fois que tout fonctionne :

1. ✅ Intégrer avec votre application Flutter
2. ✅ Intégrer avec votre application Angular
3. ✅ Tester les différents scénarios (Email/Password, Google Sign-In)
4. ✅ Préparer l'environnement de production

---

## 📞 Support

Si vous rencontrez des problèmes :
1. Vérifiez les logs de l'application
2. Vérifiez les logs Firebase Console
3. Vérifiez la connexion MySQL
4. Consultez la documentation Firebase : https://firebase.google.com/docs/auth
