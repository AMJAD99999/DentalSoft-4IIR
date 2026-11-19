-- A executer une seule fois dans MySQL Workbench ou phpMyAdmin.
CREATE DATABASE IF NOT EXISTS dentalSoftBD
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE dentalSoftBD;

CREATE TABLE IF NOT EXISTS patients (
    id_patient BIGINT NOT NULL AUTO_INCREMENT,
    nom VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    CONSTRAINT pk_patients PRIMARY KEY (id_patient),
    CONSTRAINT chk_patients_age CHECK (age BETWEEN 0 AND 130)
);

-- Modules de securite (M1) : comptes, roles et affectation (BF-04 a BF-06).
CREATE TABLE IF NOT EXISTS `role` (
    id_role BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL,
    libelle VARCHAR(100) NULL,
    CONSTRAINT pk_role PRIMARY KEY (id_role),
    CONSTRAINT uq_role_code UNIQUE (code)
);

CREATE TABLE IF NOT EXISTS utilisateur (
    id_utilisateur BIGINT NOT NULL AUTO_INCREMENT,
    login VARCHAR(50) NOT NULL COLLATE utf8mb4_unicode_ci,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_utilisateur PRIMARY KEY (id_utilisateur),
    -- La collation _ci rend l'unicite insensible a la casse (BF-04).
    CONSTRAINT uq_utilisateur_login UNIQUE (login),
    CONSTRAINT chk_utilisateur_login_non_vide CHECK (CHAR_LENGTH(TRIM(login)) > 0)
);

CREATE TABLE IF NOT EXISTS utilisateur_role (
    id_utilisateur BIGINT NOT NULL,
    id_role BIGINT NOT NULL,
    CONSTRAINT pk_utilisateur_role PRIMARY KEY (id_utilisateur, id_role),
    CONSTRAINT fk_ur_utilisateur FOREIGN KEY (id_utilisateur)
        REFERENCES utilisateur (id_utilisateur) ON DELETE CASCADE,
    CONSTRAINT fk_ur_role FOREIGN KEY (id_role)
        REFERENCES `role` (id_role) ON DELETE RESTRICT
);

-- Jeu de donnees de demonstration : INSERT IGNORE evite les doublons.
INSERT IGNORE INTO patients (id_patient, nom, age) VALUES
    (1, 'Fadoua', 20),
    (2, 'Omar', 22),
    (4, 'Souhail', 23),
    (5, 'Amine', 18),
    (6, 'Tarek', 17),
    (7, 'Amina', 20),
    (8, 'Tanae', 30),
    (9, 'Ayman', 26),
    (10, 'Btihal', 27);

-- Si la table existait deja avec l'ancienne contrainte, appliquer :
-- ALTER TABLE patients DROP CHECK chk_patients_age;
-- ALTER TABLE patients ADD CONSTRAINT chk_patients_age CHECK (age BETWEEN 0 AND 130);
