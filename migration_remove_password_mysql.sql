-- Script de migration MySQL pour supprimer la colonne password
-- Compatible avec MySQL 5.7+ (sans IF EXISTS pour les colonnes)

USE pfe_db;

-- Étape 1 : Supprimer la colonne password
-- Si la colonne n'existe pas, vous aurez une erreur mais ce n'est pas grave
ALTER TABLE users DROP COLUMN password;

-- Étape 2 : Supprimer les colonnes obsolètes
ALTER TABLE users DROP COLUMN verification_code;
ALTER TABLE users DROP COLUMN enabled;

-- Étape 3 : Ajouter la colonne firebase_uid
-- Si la colonne existe déjà, cette commande échouera mais ce n'est pas grave
ALTER TABLE users ADD COLUMN firebase_uid VARCHAR(255) NOT NULL UNIQUE AFTER id;

-- Étape 4 : Vérifier la structure de la table
DESCRIBE users;
