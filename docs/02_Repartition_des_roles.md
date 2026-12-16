# Répartition des rôles et responsabilités — Équipe DentalSoft

**Source d'autorité :** `DentalSoft_Dossier_Specification_Professionnel_YOU_SMILE.pdf` (V2.0, 19 novembre 2026), chapitre 4, backlog T01–T28, sprint backlog SB-01–SB-08 et annexes A/B/C/D/F. Ce dossier est une **proposition à valider** par l'encadrant ; les points marqués ⚠️ restent arbitrables.

**Principe du professeur :** chaque membre réalise un parcours complet **vue + service + DAO + preuve de test**, puis relit un autre module. M5 et M6 ne sont pas limités au rapport : ils ont une contribution métier démontrable.

> **Correction importante :** l'ancienne version de ce document attribuait la facturation à Sami et les ordonnances à Ali. L'affectation officielle du PDF est **l'inverse** : Sami = consultations/actes, Ali = facturation/caisse. Le code n'étant pas encore écrit sur ces modules, le changement n'a aucun impact technique.

---

## 1. Carte d'équipe — affectation officielle (PDF chapitre 4)

| # | Membre | Module de réalisation proposé | Livrables vérifiables | Fiche détaillée |
|---|---|---|---|---|
| M1 | **Amjad CHRAIBI** | Architecture Maven, connexion, rôles et comptes | `LoginPanel`, `AuthService`, `UtilisateurDAO`, contrôle d'accès | [M1 (PDF)](pdf/01_M1_Amjad_Chraibi.pdf) |
| M2 | **Omar MATAOUI** | Patients, dossier unique, recherche et archivage | `PatientPanel`, `PatientService`, `PatientDAO`, transaction | À produire par M2 |
| M3 | **Yassine TAIMI** | Agenda, rendez-vous, contrôle des conflits | `AgendaPanel`, `RdvService`, `RdvDAO`, tests créneaux | À produire par M3 |
| M4 | **Sami ZINBI** | Consultations, actes et interventions | `DossierPanel`, `ConsultationService`, `InterventionDAO` | À produire par M4 |
| M5 | **Ali OAKIL** | Factures, paiements et caisse | `CaissePanel`, `FactureDAO`, `PaiementDAO`, soldes | À produire par M5 |
| M6 | **Meryem YOUSFI** | Statistiques, charges, tableaux de bord et documentation | `DashboardPanel`, `ChargeDAO`, tests d'intégration | À produire par M6 |

**Compléments S (documents cliniques, référentiels) :** M4 + M6 en binôme, avec appui de M1 pour les autorisations. Les tickets restent identifiés et attribués individuellement (T21, T22, T23, T24).

**Règle d'appui :** un membre peut aider un autre, mais le ticket garde son responsable officiel dans la matrice de contribution.

---

## 2. Backlog réparti — T01 à T28 (qui fait quoi)

Légende : **M** =Must, **S** = Should. Les codes T restent les codes internes du PDF ; aucune dépendance Jira n'est imposée (GitHub suffit).

| Epic | Tâche | Contenu attendu | Resp. | Prio | Sprint |
|---|---|---|---|---|---|
| EP-A Accès | T01 | Configurer l'environnement Maven et la structure DAO ⚠️ | M1 | M | S1 |
| EP-A Accès | T02 | Configurer MySQL, scripts et données fictives | M1 + M2 | M | S1 |
| EP-A Accès | T03 | Créer l'écran Login et l'authentification | M1 | M | S1 |
| EP-A Accès | T04 | Créer comptes, rôles et contrôle d'accès | M1 | M | S1 |
| EP-B Patients | T05 | Coder `Patient` et `PatientDAO` | M2 | M | S1 |
| EP-B Patients | T06 | Créer patient + dossier dans une transaction | M2 | M | S1 |
| EP-B Patients | T07 | UI patient : ajout, édition, archivage | M2 | M | S1 |
| EP-C Agenda | T08 | Coder le modèle RDV et la contrainte calendrier | M3 | M | S2 |
| EP-C Agenda | T09 | Service RDV + contrôle de conflit | M3 | M | S2 |
| EP-C Agenda | T10 | Agenda Swing filtré par médecin/date | M3 | M | S2 |
| EP-D Clinique | T11 | Dossier clinique autorisé par rôle | M4 | M | S2 |
| EP-D Clinique | T12 | DAO consultations liées au dossier/RDV | M4 | M | S2 |
| EP-D Clinique | T13 | Actes et interventions avec prix figés | M4 | M | S2 |
| EP-E Finance | T14 | Générer et valider une facture unique ⚠️ | M5 | M | S3 |
| EP-E Finance | T15 | Paiements partiels / idempotence | M5 | M | S3 |
| EP-E Finance | T16 | Vue caisse et situation financière ⚠️ | M5 | M | S3 |
| EP-F Pilotage | T17 | Requêtes des indicateurs de base | M6 | S | S3 |
| EP-F Pilotage | T18 | Charges du cabinet | M6 | S | S3 |
| EP-D Clinique | T19 | Antécédents et indisponibilités | M3 + M4 | S | S3 |
| EP-C Agenda | T20 | File d'attente des arrivées | M3 | S | S3 |
| EP-G Docs | T21 | Ordonnances / médicaments | M4 + M6 | S | S3 |
| EP-G Docs | T22 | Certificats médicaux | M4 + M6 | S | S3 |
| EP-A Accès | T23 | Profil et paramètres du cabinet ⚠️ | M1 + M6 | S | S4 |
| EP-G Docs | T24 | Prévisualiser / imprimer documents | M5 + M4 | S | S4 |
| EP-H Livraison | T25 | Filtres / pagination sur listes | M2 + M6 | M | S4 |
| EP-H Livraison | T26 | Tests droits et erreurs métiers | Tous | M | S4 |
| EP-H Livraison | T27 | README, scripts, guide et vidéo | Tous | M | S4 |
| EP-H Livraison | T28 | Stabilisation, revue et paquet final | Tous | M | Clôture |

---

## 3. Sprint backlog de référence — S1 (SB-01 à SB-08)

Objectif démontrable de S1 : *un utilisateur autorisé se connecte, crée un patient et son dossier, puis les retrouve après redémarrage.*

| Ticket | Tâche | Responsable | Relecteur | Charge | Définition vérifiable | État réel au 19/11 |
|---|---|---|---|---|---|---|
| SB-01 | Initialiser Maven et l'environnement ⚠️ | Amjad | Omar | 4 h | `mvn test`, appli démarre | ✅ fait (wrapper 3.9.16 ; 46 tests au total au 03/12/2026) |
| SB-02 | Compte utilisateur, login et session | Amjad | Sami | 6 h | connexion / refus prouvés | ✅ fait (commit `4dcac9d`) |
| SB-03 | Créer script patient/dossier | Omar | Ali | 4 h | FK et UQ contrôlées | à faire |
| SB-04 | Service création patient atomique | Omar | Amjad | 6 h | rollback testé | à faire |
| SB-05 | Écran de saisie et recherche patient | Omar + Meryem | Yassine | 6 h | Swing et rechargement | à faire |
| SB-06 | Contrôle DTO selon rôle | Sami | Amjad | 3 h | notes masquées côté requête | à faire |
| SB-07 | Jeu de données et tests intégrés | Ali + Yassine | Meryem | 4 h | scénario bout en bout | à faire |
| SB-08 | README et bilan sprint | Meryem | Tous | 3 h | installation reproduite | en cours |

> Les dates de référence du PDF ont commencé avant sa rédaction. On met à jour l'état réel **sans modifier rétroactivement les preuves** (PV-09).

---

## 4. Responsabilités transversales et garde-fous (PDF chapitre 4)

| Rôle | Mission | Règle de fonctionnement |
|---|---|---|
| Coordinateur | Prépare le sprint, anime les points, arbitre avec l'encadrant | Ne développe pas seul les fonctionnalités centrales |
| Intégrateur GitHub | Contrôle la compilation commune et les Pull Requests | Fusion après revue et tests, sans écraser `main` |
| Collecteur des livrables | Regroupe captures, scripts, diagrammes, résultats de tests | Conserve la version et l'auteur de chaque preuve |
| Relecteur / testeur | Exécute le scénario, vérifie droits et critères | L'auteur d'une tâche ne la valide pas seul |
| Rédacteur / rapporteur | Maintient README, dossier et comptes rendus | Contributions de tous, pas d'une seule personne |

### Rotation prévisionnelle

| Sprint | Coordinateur | Intégrateur GitHub | Collecteur | Relecteur critères | Rédacteur |
|---|---|---|---|---|---|
| S1 | Amjad | Amjad | Meryem | Omar / Sami | Meryem |
| S2 | Omar | Omar | Ali | Yassine / M4 | Meryem |
| S3 | Yassine | Meryem | Meryem | Sami / Ali | Meryem |
| S4 | Meryem | Amjad | Meryem | Tous | Meryem |

Règle d'or : **l'intégrateur n'est jamais l'auteur unique de la PR qu'il fusionne.**

---

## 5. Décisions en attente d'arbitrage (⚠️)

| ID | Sujet | Position retenue provisoirement | À valider par |
|---|---|---|---|
| PV-02 | Droits financiers du médecin (RG-02 vs cases N) | Contrôle de droits centralisé ; **ne pas accorder l'écriture finance au médecin** avant décision | Encadrant |
| Tech | JDK 25 (PDF) vs Java 17 (guide + notre `pom.xml` + CI) | **Java 17 maintenu** ; pas de changement du `pom.xml` | Encadrant si changement souhaité |
| Charte | Navy `#152B3D` / Teal `#047E73` (PDF) vs `#673AB7` / `#03A9F4` (notre cahier) | **Charte du cahier maintenue** pour tous les `JPanel` | Encadrant |
| Paths | `src/main/resources/sql` + `application.properties.example` (PDF) vs `db/` + `application-local.properties.example` (notre code) | **Chemins actuels maintenus** | Encadrant |
| Message | « Connexion impossible » (PDF) vs « Identifiant ou mot de passe incorrect. » (notre code) | **Message actuel maintenu**, générique et conforme BNF-01 | Encadrant |

---

## 6. Définition commune du travail terminé (DoD)

- Les critères d'acceptation du ticket sont vérifiés et rejoués par une autre personne.
- Le parcours traverse **vue → service → DAO** ; aucun SQL dans la vue.
- Les autorisations passent par `AuthorizationService`, jamais par un test de rôle dans un `JPanel`.
- Les cas d'erreur sont testés, y compris le message générique.
- `.\mvnw.cmd -B test` est vert ; la fonctionnalité tourne dans la branche commune.
- Scripts SQL, README et matrice de traçabilité évoluent avec le code.
- Aucun secret ni donnée réelle n'est poussé.

**Convention de branche :** `feature/M<num>-<description>` (ex. `feature/M2-patient-dossier`). Le préfixe `DENT-xx` du PDF n'est pas imposé : on utilise GitHub, pas Jira.

---

## 7. Tableau de coordination consolidé au 16/12/2026

**Méthode de calcul :** chaque module est découpé en tâches vérifiables. Chaque tâche reçoit un **poids** (la somme des poids d'un module vaut 100 %) et un **taux d'achèvement** réel. La contribution d'une tâche est `poids × taux`. L'avancement du module est la somme des contributions ; l'avancement global du groupe est la moyenne simple des six modules.

### 7.1 Vue consolidée

| Membre | Module | Sprint | Avancement réel | Objectif du sprint à venir | Travail restant / dépendances / risques |
|---|---|---:|---:|---|---|
| **Amjad Chraibi** | Architecture, authentification, rôles et comptes | S0–S1 | **100 %** | Support intégration M2, relecture PR, démo finale | Clôturé · dépendance : arbitrage PV-13/JDK · risque : properties externe mal placée |
| **Omar Mataoui** | Patients, dossier unique, recherche, archivage | S1–S2 | **25 %** | Porter le module Patient du professeur, transaction et vues | Cœur du module · dépend de M1 (prêt) · risque : `Patient` simplifié vs complet |
| **Yassine Taimi** | Agenda, rendez-vous, conflits de créneaux | S2 | **2 %** | Domaine agenda, DAO + index, service anti-conflit, écran | Tout le module · dépend de M2 · risque : double réservation |
| **Sami Zinbi** | Consultations, actes, interventions, documents | S2–S3 | **2 %** | Domaine clinique, DAO, prix figés, vues | Tout le module · dépend de M2 et M3 · risque : tarif et droits |
| **Ali Oakil** | Factures, paiements, caisse | S3 | **2 %** | Facture, paiements partiels, caisse, idempotence | Tout le module · dépend de M4 et PV-02 · risque : arrondis et double paiement |
| **Meryem Yousfi** | Statistiques, charges, tableaux de bord, documentation | S3–S4 | **16 %** | Agrégats SQL, dashboard, consolidation des supports | Agrégats et dashboard · dépend de M2–M5 · risque : données absentes |

**Avancement global : 25 %** (24,5 % arrondi) — moyenne de (100 + 25 + 2 + 2 + 2 + 16) / 6. M1 est clôturé. Les six modules ont le même poids dans le livrable final ; ce chiffre mesure l'état du groupe, pas la charge déjà investie.

### 7.2 Détail des poids par membre

Le détail complet (tâche, poids, taux, contribution) est maintenu dans chaque fiche de membre, section 10 :

| Membre | Fiche détaillée | Poids total |
|---|---|---:|
| Amjad Chraibi | [`taches/M1_Amjad_Chraibi/M1_Amjad_Chraibi.md`](taches/M1_Amjad_Chraibi/M1_Amjad_Chraibi.md) | 100 % |
| Omar Mataoui | [`taches/M2_Omar_Mataoui/M2_Omar_Mataoui.md`](taches/M2_Omar_Mataoui/M2_Omar_Mataoui.md) | 100 % |
| Yassine Taimi | [`taches/M3_Yassine_Taimi/M3_Yassine_Taimi.md`](taches/M3_Yassine_Taimi/M3_Yassine_Taimi.md) | 100 % |
| Sami Zinbi | [`taches/M4_Sami_Zinbi/M4_Sami_Zinbi.md`](taches/M4_Sami_Zinbi/M4_Sami_Zinbi.md) | 100 % |
| Ali Oakil | [`taches/M5_Ali_Oakil/M5_Ali_Oakil.md`](taches/M5_Ali_Oakil/M5_Ali_Oakil.md) | 100 % |
| Meryem Yousfi | [`taches/M6_Meryem_Yousfi/M6_Meryem_Yousfi.md`](taches/M6_Meryem_Yousfi/M6_Meryem_Yousfi.md) | 100 % |

> Les tableaux ci-dessus sont la source du deck de coordination `docs/presentation/DentalSoft_Etat_Avancement_16_12_2026.pdf` (diapositives 3 à 12). Les chiffres sont datés du 16 décembre 2026 ; M1 a été clôturé, les autres modules restent en attente de livraison.

### 7.3 Tableau de contribution à tenir à jour

| Membre | US / tâche | Résultat | Preuve (commit, scénario) | Relecteur | Difficulté résolue |
|---|---|---|---|---|---|
| Amjad | US-01 / T01–T04 | Conteneur Spring Boot + authentification + contrôle des droits centralisé + comptes + DTO/contrôleur de connexion + changement de mot de passe + JAR configurable | `4dcac9d`, `25dc80d`, `2704028`, `e9eccd1`, `3137311` + `.\mvnw.cmd -B test` : 46 tests verts + démarrage mode `memory` | Omar | RG-02 dupliquée dans les données fictives, déplacée dans le domaine ; login unique insensible à la casse ; aucun test de rôle dans la vue |
| Omar | T05–T07 | … | … | … | … |
| Yassine | T08–T10, T20 | … | … | … | … |
| Sami | T11–T13, T19, T21 | … | … | … | … |
| Ali | T14–T16, T24 | … | … | … | … |
| Meryem | T17, T18, T21–T23, T25 | … | … | … | … |

> Les nombres de commits et les volumes de lignes **ne remplacent pas** cette vérification. À chaque revue, chaque membre explique une contribution, ses choix et son interaction avec un autre module.
