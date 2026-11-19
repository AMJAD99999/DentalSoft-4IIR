-- Jeu de donnees fictives de demonstration (BNF-02 / RG-13).
-- A executer APRES schema.sql. INSERT IGNORE rend le script reexecutable.

INSERT IGNORE INTO `role` (id_role, code, libelle) VALUES
    (1, 'ADMINISTRATEUR', 'Administrateur du cabinet'),
    (2, 'SECRETAIRE', 'Secretaire'),
    (3, 'MEDECIN', 'Medecin');

-- Mots de passe haches en PBKDF2WithHmacSHA256 (format PBKDF2$iterations$salt$hash).
-- Aucun mot de passe en clair n'est stocke. Comptes de demo documentes dans le README.
INSERT IGNORE INTO utilisateur (id_utilisateur, login, nom, prenom, password_hash, actif) VALUES
    (1, 'admin', 'Admin', 'Principal',
     'PBKDF2$120000$oLUayj7iHk3YMQbKKnMTHg==$QVzhLG+BBw9VAC2nNu9qWUG9UAF1j1lBS3UHOwbapzI=', 1),
    (2, 'secretaire', 'Secretaire', 'Demo',
     'PBKDF2$120000$NYL4ma6boaRT+QbhhZKcsg==$vY7it13HAKFccqc5qcQcQF8b4IPCKbohkwDpNeFJ1eE=', 1),
    -- RG-02 n'est pas dupliquee ici : le compte medecin n'a que le role MEDECIN.
    (3, 'medecin', 'Medecin', 'Demo',
     'PBKDF2$120000$tN7O5OwW1pppWf709mkEWw==$xNpMrLPWEn0wIrPa/u3g5qmnLQ457CrBos00mYQznP8=', 1);

INSERT IGNORE INTO utilisateur_role (id_utilisateur, id_role) VALUES
    (1, 1),
    (2, 2),
    (3, 3);
