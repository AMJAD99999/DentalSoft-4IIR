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
