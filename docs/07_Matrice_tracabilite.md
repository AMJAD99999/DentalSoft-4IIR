# Matrice de traçabilité — DentalSoft V1.0

Exigence → User Story → écran → données → responsable → preuve de test.  
Légende responsables : **AC** Amjad, **OM** Omar, **YT** Yassine, **SZ** Sami, **AO** Ali, **MY** Meryem.

| BF / CA | US | Écran | Tables principales | Resp. | Test / preuve |
|---|---|---|---|---|---|
| BF-01 | US-01 | E-07 | `utilisateur`, `utilisateur_role` | AC | `AuthServiceTest`, `SeedSqlTest`, SC-01 |
| BF-02 | US-01 | E-07, E-01 | session en mémoire | AC | `AuthServiceTest`, SC-02 |
| BF-03 | US-17 | E-02 | `utilisateur` | AC | `UserServiceTest.modifierSonPropreProfilEstAutorise` |
| BF-04 | US-01 | Admin comptes | `utilisateur` | AC | `UserServiceTest.creerCompteRefuseUnDoublonQuelleQueSoitLaCasse` |
| BF-05 | US-01 | Admin comptes | `utilisateur.actif` | AC | `UserServiceTest.dernierAdministrateurNePeutPasEtreDesactive`, SC-02 |
| BF-06 | US-01 | Admin rôles | `role`, `utilisateur_role` | AC | `UserServiceTest.attributionDuRoleMedecinDeclencheRG02ALaConnexion`, SC-03 |
| BF-07 | US-01 | E-12 | `cabinet` | AC + MY | Paramètres persistants (T23, S4) |
| BF-08 | US-02 | E-04 | `patient` | OM | SC-04 |
| BF-09 | US-03, US-20 | E-04 | `patient`, DTO secrétaire | OM | SC-05 |
| BF-10 | US-03 | E-04 | `patient.archive` | OM | SC-06 |
| BF-11 | US-02 | E-04, E-05 | `patient`, `dossier_medical` | OM | SC-04 |
| BF-12 | US-03 | E-05 | `dossier_medical`, `consultation`, `rdv` | SZ | SC-05 |
| BF-13 | US-06 | E-09 | `antecedent`, `dossier_antecedent` | SZ + YT | SC-05 / commentaires distincts |
| BF-14 | US-07 | E-05 | `consultation.observation` | SZ | SC-05 |
| BF-15 | US-04 | E-08 | `rdv`, `utilisateur` | YT | Agenda filtré médecin/période |
| BF-16 | US-05 | E-08 | `indisponibilite`, `rdv` | YT | SC-08 |
| BF-17 | US-05 | E-08 | `rdv` | YT | SC-07 |
| BF-18 | US-05 | E-08 | `rdv` | YT | SC-07 |
| BF-19 | US-05 | E-01, E-08 | `rdv.statut`, `rdv.arrivee_at` | YT | SC-09 |
| BF-20 | US-07 | E-05 | `consultation`, `rdv` | SZ | SC-10 |
| BF-21 | US-07 | E-05 | `consultation.statut` | SZ | SC-10 |
| BF-22 | US-08 | Référentiel actes | `acte` | SZ | Tarif modifié sans impact historique |
| BF-23 | US-09 | E-05 | `intervention` | SZ | SC-11 |
| BF-24 | US-09 | E-05 | `intervention.dent` | SZ | SC-11 |
| BF-25 | US-10 | Référentiel médicaments | `medicament.actif` | SZ + MY | Médicament inactif refusé |
| BF-26 | US-10 | E-10 | `ordonnance`, `prescription` | SZ + MY | SC-14 |
| BF-27 | US-11 | E-11 | `certificat` | SZ + MY | SC-14 |
| BF-28 | US-12 | E-06 | `facture`, `intervention` | AO | SC-12 (400 + 450 = 850) |
| BF-29 | US-12 | E-06 | `facture.total`, `intervention.prix_unitaire` | AO | SC-12 (total figé) |
| BF-30 | US-13 | E-03, E-06 | `paiement` | AO | SC-13 |
| BF-31 | US-14 | E-06 | `facture`, `paiement` | AO | SC-13 |
| BF-32 | US-15 | E-03, E-12 | `charge` | MY | SC-15 |
| BF-33 | US-16 | E-01 | `rdv`, `consultation`, `paiement`, `charge` | MY | SC-16 |
| BF-34 | US-16 | E-01, E-03 | `paiement`, `charge` | MY | SC-15 |
| BF-35 | US-19 | E-03, E-06, E-10, E-11 | documents + `facture`, `paiement` | AO + SZ | SC-17 |
| BF-36 | US-18, US-20 | Toutes les listes | filtres SQL `ORDER BY` + `LIMIT` | MY | SC-16 |

---

## Traçabilité des contraintes non fonctionnelles

| BNF | Mesure concrète | Responsable | Preuve |
|---|---|---|---|
| BNF-01 | Contrôle des droits dans chaque service | AC | SC-01, SC-03 |
| BNF-02 | PBKDF2 + config locale ignorée + données fictives | AC | `PasswordHasherTest`, `SeedSqlTest`, revue du dépôt |
| BNF-03 | FK + CHECK + transactions | OM, YT, SZ | SC-04, tests d'échec injecté |
| BNF-04 | `SwingWorker` sur tous les appels longs | AO | SC-19 |
| BNF-05 | 3 mesures, jeu d'essai, poste documenté | MY | Rapport final §7 |
| BNF-06 | SQL uniquement dans DAO, services sans Swing | Équipe | Revue de code PR |
| BNF-07 | Messages clairs, logs sans secret, bouton Réessayer | MY | SC-18 |
| BNF-08 | README, scripts, config d'exemple, scénario | MY | SC-20 |

---

## Règles métier tracées

| RG | Implémentation attendue | Vérification |
|---|---|---|
| RG-01 | Transaction patient + dossier | SC-04 |
| RG-02 | Médecin hérite de Secrétaire | `AuthorizationServiceTest`, `UserServiceTest`, SC-03 |
| RG-03 | Session obligatoire | SC-02 |
| RG-04 | Archivage sans suppression | SC-06 |
| RG-05 | RDV sans chevauchement | SC-07 |
| RG-06 | Un RDV → une consultation | SC-10 |
| RG-07 | Intervention complète | SC-11 |
| RG-08 | `BigDecimal` / `DECIMAL(12,2)` | Revue code + SC-12 |
| RG-09 | Facture figée | SC-12 |
| RG-10 | Paiement ≤ reste, référence unique | SC-13 |
| RG-11 | Ordonnance non vide, certificat valide | SC-14 |
| RG-12 | Solde = recettes − charges | SC-15 |
| RG-13 | Données fictives | Revue du `seed.sql` |
