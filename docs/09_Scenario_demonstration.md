# Scénario de démonstration de référence — DentalSoft V1.0

**Objectif :** permettre à n'importe quel membre — ou au professeur — de vérifier le parcours complet sans connaître le code.  
**Données :** exclusivement fictives (RG-13).  
**Durée estimée :** 6 à 8 minutes.

---

## 0. Préparation

1. Démarrer MySQL et exécuter `src/main/resources/db/schema.sql`.
2. Vérifier `application-local.properties` :
   - `repository.mode=mysql` pour la démo complète ;
   - `repository.mode=memory` pour une démo rapide sans base (parcours patient uniquement).
3. Lancer `ma.dentalsoft.DentalSoftApplication`.

---

## 1. Connexion et rôles (1 min)

1. Saisir `secretaire` / `sec123` → tableau de bord secrétaire.
2. Se déconnecter, puis saisir `medecin` / `med123` → tableau de bord médecin.
3. Tenter `medecin` / `mauvais` → message générique unique.
4. Avec la secrétaire, tenter une action clinique → refus sans écriture.

**Preuve :** capture du message de refus et vérification qu'aucune ligne n'a été ajoutée.

---

## 2. Patient et dossier (2 min)

1. Ouvrir **Patients** → **Nouveau**.
2. Saisir : nom `Test`, prénom `Fictif`, naissance `01/01/2000`, téléphone `0600000000`.
3. Enregistrer → un identifiant est attribué.
4. Vérifier en base qu'un seul `dossier_medical` existe pour ce patient.
5. Rechercher le patient par nom puis par identifiant.
6. Archiver le patient → il reste consultable mais n'accepte plus de RDV.

**Preuve :** requête SQL `SELECT COUNT(*) FROM dossier_medical WHERE patient_id = …` → 1.

---

## 3. Agenda et consultation (2 min)

1. Ouvrir **Agenda** avec le médecin, choisir une date fictive.
2. Planifier un RDV pour le patient créé.
3. Tenter de réserver le même créneau depuis une seconde session → refus.
4. Marquer l'arrivée du patient → il apparaît dans la file d'attente.
5. Faire passer en `EN_COURS` → il quitte la file.
6. Créer une consultation liée au RDV, ajouter deux interventions :
   - acte A : 400,00 MAD, quantité 1 ;
   - acte B : 450,00 MAD, quantité 1.
7. Clôturer la consultation.

**Preuve :** capture de la consultation avec ses deux interventions et du total calculé 850,00 MAD.

---

## 4. Facturation et paiements (2 min)

1. Depuis la situation financière, générer la facture de la consultation validée.
2. Vérifier le total : **850,00 MAD**, aucun montant saisi manuellement.
3. Valider la facture.
4. Enregistrer un paiement de **300,00 MAD** → reste **550,00 MAD**.
5. Enregistrer un paiement de **550,00 MAD** → reste **0,00 MAD**.
6. Tenter un troisième paiement → refus.
7. Modifier le tarif catalogue de l'acte A puis réafficher la facture → total inchangé.

**Preuve :** capture de l'historique des paiements et du total figé.

---

## 5. Pilotage et clôture (1 min)

1. Saisir une charge de **200,00 MAD**.
2. Ouvrir le tableau de bord : recettes = 850,00 ; charges = 200,00 ; solde = 650,00 MAD.
3. Filtrer sur la période du jour : mêmes chiffres.
4. Réimprimer le reçu : aucune nouvelle facture ni aucun nouveau paiement.
5. Se déconnecter : retour à l'écran E-07.

**Preuve :** capture du tableau de bord + requête SQL de contrôle.

---

## 6. Variante rapide sans MySQL

Avec `repository.mode=memory`, seuls les écrans reposant sur le repository Patient sont disponibles dans le socle livré : connexion, liste et recherche des patients fictifs, création d'un patient. Le parcours clinique et financier nécessite le mode `mysql` et les DAO à développer en S2/S3.
