# Backlog, sprints et Issues GitHub — DentalSoft V1.0

**Période :** 26 octobre au 27 décembre 2026 — S0 à S4 + clôture.  
**Outil :** GitHub Issues + GitHub Projects (ou tableau partagé). Chaque tâche indique responsable, relecteur, US et preuve.

---

## 1. Product Backlog (US)

| US | Titre | Sprint | Responsable | Relecteur | Dépendances |
|---|---|---|---|---|---|
| US-01 | S'authentifier, se déconnecter et vérifier les droits | S1 | Amjad | Omar | — |
| US-02 | Créer un patient et son dossier dans une transaction | S1 | Omar | Meryem | US-01 |
| US-03 | Rechercher/consulter un patient et ouvrir le dossier selon le rôle | S1 | Omar | Amjad | US-01, US-02 |
| US-04 | Consulter l'agenda d'un médecin sur une période | S2 | Yassine | Sami | US-02 |
| US-05 | Planifier, déplacer et annuler un RDV sans chevauchement | S2 | Yassine | Omar | US-02, US-04 |
| US-06 | Gérer les antécédents du dossier (médecin uniquement) | S2 | Yassine | Meryem | US-01, US-02, US-03 |
| US-07 | Créer et clôturer une consultation liée au dossier/RDV | S2 | Yassine | Sami | US-05 |
| US-08 | Gérer le référentiel des actes et tarifs | S2 | Ali | Yassine | US-02 |
| US-09 | Ajouter des interventions avec prix appliqué et dent/zone | S2 | Yassine | Ali | US-07, US-08 |
| US-10 | Créer et émettre une ordonnance | S3 | Ali | Meryem | US-07 |
| US-11 | Créer et émettre un certificat médical | S3 | Ali | Meryem | US-07 |
| US-12 | Générer et valider une facture depuis une consultation validée | S3 | Sami | Ali | US-07, US-09 |
| US-13 | Enregistrer des paiements avec référence unique | S3 | Sami | Meryem | US-12 |
| US-14 | Consulter la situation financière d'un patient | S3 | Sami | Omar | US-12, US-13 |
| US-15 | Saisir des charges du cabinet | S3 | Meryem | Sami | US-01 |
| US-16 | Afficher les indicateurs du tableau de bord | S3 | Meryem | Sami | US-05, US-13, US-15 |
| US-17 | Modifier son profil personnel | S1 | Amjad | Meryem | US-01 |
| US-18 | Filtrer et paginer les listes avec ordre déterministe | S4 | Meryem | Ali | Toutes |
| US-19 | Prévisualiser, imprimer et réimprimer les documents | S3 | Ali | Sami | US-10, US-11, US-12, US-13 |
| US-20 | Recherche patient paginée et comptage cohérent | S1 | Omar | Meryem | US-02 |

> Mapping proposé à partir du guide ; à confirmer avec l'enseignant lors de la revue S2 si nécessaire.

---

## 2. Sprint Backlog S1 (2 – 15 novembre) — socle, session, patient

**Objectif :** un utilisateur habilité se connecte, crée un patient et son dossier, les retrouve et modifie ses coordonnées.

| Tâche | US | Responsable | Relecteur | Est. | Résultat attendu / preuve |
|---|---|---|---|---|---|
| T01 | US-01 | Amjad | Omar | 4 h | Maven, configuration, comptes fictifs : build et démarrage documentés. |
| T02 | US-01 | Amjad | Meryem | 5 h | Session, vérification du compte, refus d'une action non autorisée sans écriture. |
| T03 | US-02 | Omar | Meryem | 4 h | Scripts patient/dossier, FK et unicité vérifiées. |
| T04 | US-02 | Omar | Amjad | 5 h | Service et DAO de création atomique : erreur simulée → aucun patient partiel. |
| T05 | US-02, US-20 | Ali | Omar | 5 h | Vue Patients, formulaire, `TableModel`, enregistrement via `SwingWorker`. |
| T06 | US-03 | Omar | Meryem | 3 h | DTO secrétaire sans notes cliniques. |
| T07 | US-17 | Amjad | Meryem | 3 h | Profil personnel persistant, sans changement de rôle. |
| T08 | US-20 | Omar | Ali | 3 h | Recherche paginée, total filtré vérifié. |
| T09 | Toutes | **Intégrateur : Omar** | Croisée | 4 h | Version unique : redémarrage et création complète sur un autre poste. |
| T10 | Toutes | Meryem | Amjad | 2 h | Bilan, preuves, documentation actualisée. |

Charge indicative totale : 38 h groupe, hors réunions.

---

## 3. Sprint Backlog S2 (16 – 29 novembre) — agenda et clinique

**Objectif :** patient, RDV et consultation reliés ; créneau concurrent refusé ; deux interventions persistées.

| Tâche | US | Responsable | Relecteur | Preuve |
|---|---|---|---|---|
| T11 | US-04, US-05 | Yassine | Sami | Agenda filtré ; deux réservations simultanées → une seule acceptée. |
| T12 | US-05 | Yassine | Omar | Déplacement/annulation ; patient archivé refusé. |
| T13 | US-06 | Yassine | Meryem | Antécédents propres à un dossier ; accès refusé à la secrétaire. |
| T14 | US-07 | Yassine | Sami | Consultation liée au bon dossier ; un RDV ne produit qu'une consultation. |
| T15 | US-08 | Ali | Yassine | Tarif catalogue modifiable sans altérer l'historique. |
| T16 | US-09 | Yassine | Ali | Interventions avec quantité > 0, prix figé, dent facultative. |
| T17 | Toutes | **Intégrateur : Yassine** | Sami | Scénario S2 rejoué sur la version commune. |

---

## 4. Sprint Backlog S3 (30 novembre – 13 décembre) — facturation et pilotage

**Objectif :** parcours facture → paiements → situation financière → charges → indicateurs. **S3 est le sprint le plus chargé : réserver d'abord US-12 à US-14.**

| Tâche | US | Responsable | Relecteur | Preuve |
|---|---|---|---|---|
| T18 | US-12 | Sami | Ali | 400 + 450 = 850 MAD calculés, total figé à la validation. |
| T19 | US-13 | Sami | Meryem | 300 + 550 soldent ; troisième paiement refusé ; référence unique. |
| T20 | US-14 | Sami | Omar | Reste à payer = 550 après rechargement. |
| T21 | US-10, US-11 | Ali | Meryem | Ordonnance non vide, certificat `fin >= début`. |
| T22 | US-19 | Ali | Sami | Réimpression sans nouvel encaissement. |
| T23 | US-15, US-16 | Meryem | Sami | Solde = recettes − charges, recalculé après opération. |
| T24 | Toutes | **Intégrateur : Sami** | Ali | Chiffres vérifiés par requête SQL et capture du tableau de bord. |

---

## 5. Sprint S4 et clôture (14 – 27 décembre)

- US-18 : filtres et pagination déterministes (Meryem).
- Aucun grand module nouveau.
- Corrections bloquantes, trois mesures de performance, installation sur environnement propre.
- Gel de la version, support, vidéo de simulation, tableau des contributions.
- Un seul membre effectue le dépôt sur Google Classroom.

---

## 6. Modèles d'Issues à copier dans GitHub

### Issue de tâche

```markdown
**Titre :** [T14][US-07] Créer une consultation liée au dossier et au RDV

**Responsable :** @yassine  
**Relecteur :** @sami  
**Sprint :** S2  
**Estimation :** 5 h  
**Labels :** `sprint:S2`, `role:clinique`, `type:feature`, `US-07`

**Objectif**
Permettre au médecin de créer une consultation rattachée au bon dossier et au plus à un RDV.

**Critères d'acceptation**
- [ ] CA-20 : la consultation est retrouvée dans le bon dossier.
- [ ] Un RDV ne produit pas deux consultations.
- [ ] Un RDV clôturé ne peut pas être réutilisé.

**Preuve attendue**
Capture d'écran + requête SQL + identifiant du commit.

**Dépendances**
Bloquée par #T13 (antécédents) et #T15 (actes).
```

### Issue de bug

```markdown
**Titre :** [BUG][US-13] Troisième paiement accepté sur une facture soldée

**Comportement observé**
Le montant supérieur au reste est accepté après deux paiements valides.

**Comportement attendu**
CA-30 : tout paiement supplémentaire est refusé ; la référence doit être unique.

**Étapes de reproduction**
1. Créer une facture de 850,00 MAD.
2. Enregistrer 300,00 puis 550,00 MAD.
3. Tenter un paiement de 10,00 MAD.

**Environnement**
JDK 17 / MySQL 8.4 / mode memory pour la reproduction.

**Responsable :** @sami — **Relecteur :** @meryem
```

### Pull Request

```markdown
**Ce que fait cette PR**
Implémente #T14 (US-07).

**Vérifications**
- [ ] `./mvnw -B test` vert (Windows : `.\mvnw.cmd -B test`)
- [ ] Critères d'acceptation rejoués par le relecteur
- [ ] Scripts SQL et documentation mis à jour si nécessaire
- [ ] Aucun secret ni donnée réelle ajouté

**Preuve**
Scénario, capture, identifiant de version.
```

---

## 7. Labels GitHub recommandés

`type:feature`, `type:bug`, `type:docs`, `type:test`, `sprint:S0`…`sprint:S4`, `role:admin`, `role:patient`, `role:agenda`, `role:clinique`, `role:facturation`, `role:qualite`, `US-01`…`US-20`, `priority:M`, `priority:S`, `blocked`, `ready-for-review`.
