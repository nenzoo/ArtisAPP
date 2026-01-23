-- Script de migration pour supprimer la colonne password
-- et ajouter la colonne firebase_uid si elle n'existe pas

-- Étape 1 : Vérifier et supprimer la colonne password si elle existe
ALTER TABLE users DROP COLUMN IF EXISTS password;

-- Étape 2 : Supprimer les colonnes obsolètes (verificationCode, enabled) si elles existent
ALTER TABLE users DROP COLUMN IF EXISTS verification_code;
ALTER TABLE users DROP COLUMN IF EXISTS enabled;

-- Étape 3 : Ajouter la colonne firebase_uid si elle n'existe pas
-- Note: Si la colonne existe déjà, cette commande échouera mais ce n'est pas grave
ALTER TABLE users ADD COLUMN IF NOT EXISTS firebase_uid VARCHAR(255) NOT NULL UNIQUE AFTER id;

-- Étape 4 : Vérifier la structure de la table
DESCRIBE users;
