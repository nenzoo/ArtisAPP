# 🔧 Résolution : Erreur "Field 'password' doesn't have a default value"

## Problème

La table MySQL `users` contient encore une colonne `password` avec `NOT NULL`, mais le code Java ne fournit plus de mot de passe (authentification Firebase uniquement).

---

## ✅ Solution 1 : Migration SQL (Recommandée si vous avez des données)

### Étape 1 : Connectez-vous à MySQL

```bash
mysql -u root -p
```

### Étape 2 : Exécutez le script de migration

```sql
USE pfe_db;

-- Supprimer la colonne password
ALTER TABLE users DROP COLUMN password;

-- Supprimer les colonnes obsolètes
ALTER TABLE users DROP COLUMN verification_code;
ALTER TABLE users DROP COLUMN enabled;

-- Ajouter la colonne firebase_uid si elle n'existe pas
ALTER TABLE users ADD COLUMN firebase_uid VARCHAR(255) NOT NULL UNIQUE AFTER id;
```

**⚠️ Note :** Si vous avez des utilisateurs existants, vous devrez leur assigner un `firebase_uid` manuellement ou les supprimer.

### Étape 3 : Vérifier la structure

```sql
DESCRIBE users;
```

Vous devriez voir :
- ✅ `id`
- ✅ `firebase_uid` (nouveau)
- ✅ `first_name`
- ✅ `last_name`
- ✅ `email`
- ✅ `phone`
- ✅ `role`
- ❌ `password` (supprimé)
- ❌ `verification_code` (supprimé)
- ❌ `enabled` (supprimé)

---

## ✅ Solution 2 : Supprimer et recréer la base (Si pas de données importantes)

### Étape 1 : Supprimer la base de données

```bash
mysql -u root -p
```

```sql
DROP DATABASE IF EXISTS pfe_db;
```

### Étape 2 : Modifier temporairement application.yml

Changez `ddl-auto` de `update` à `create` :

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: create  # ← Changez de 'update' à 'create'
```

### Étape 3 : Démarrer l'application

```bash
mvn spring-boot:run
```

La table sera recréée automatiquement avec la bonne structure.

### Étape 4 : Remettre ddl-auto à update

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update  # ← Remettez 'update'
```

---

## ✅ Solution 3 : Script SQL automatique (Alternative)

Si vous préférez exécuter le script depuis un fichier :

```bash
mysql -u root -p pfe_db < migration_remove_password_mysql.sql
```

---

## 🔍 Vérification après migration

### 1. Vérifier la structure de la table

```sql
USE pfe_db;
DESCRIBE users;
```

### 2. Redémarrer l'application

```bash
mvn spring-boot:run
```

### 3. Tester l'endpoint

```bash
curl -X POST http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer VOTRE_TOKEN_FIREBASE"
```

L'erreur devrait être résolue ! ✅

---

## ⚠️ Si vous avez des utilisateurs existants

Si vous avez des utilisateurs dans la table `users` sans `firebase_uid`, vous avez deux options :

### Option A : Supprimer les anciens utilisateurs

```sql
DELETE FROM users;
```

### Option B : Assigner un firebase_uid temporaire (non recommandé)

```sql
UPDATE users SET firebase_uid = CONCAT('temp_', id) WHERE firebase_uid IS NULL;
```

**Note :** Les utilisateurs devront se réinscrire via Firebase pour obtenir un vrai `firebase_uid`.

---

## 📝 Structure finale attendue

La table `users` doit avoir cette structure :

| Colonne | Type | Null | Key | Default |
|---------|------|------|-----|---------|
| id | bigint | NO | PRI | auto_increment |
| firebase_uid | varchar(255) | NO | UNI | NULL |
| first_name | varchar(255) | NO | | NULL |
| last_name | varchar(255) | NO | | NULL |
| email | varchar(255) | NO | UNI | NULL |
| phone | varchar(255) | NO | | NULL |
| role | varchar(255) | NO | | NULL |

---

## 🎯 Après la migration

Une fois la migration terminée :

1. ✅ Redémarrez l'application Spring Boot
2. ✅ Testez POST `/api/auth/me` avec un token Firebase
3. ✅ Vérifiez qu'un utilisateur est créé dans la table `users`
4. ✅ Vérifiez que la colonne `password` n'existe plus

---

## 🐛 Si l'erreur persiste

1. Vérifiez que vous avez bien exécuté le script SQL
2. Vérifiez que l'application utilise la bonne base de données
3. Vérifiez les logs Hibernate pour voir la structure de la table
4. Essayez de supprimer complètement la base et de la recréer (Solution 2)
