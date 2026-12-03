# État d'avancement — DentalSoft V1.0

**Date :** 3 décembre 2026 — **Période évaluée :** 19 novembre – 3 décembre 2026  
**Équipe 4IIR — EMSI Rabat :** Amjad Chraibi, Omar Mataoui, Yassine Taimi, Sami Zinbi, Ali Oakil, Meryem Yousfi  
**Dépôt :** https://github.com/AMJAD99999/DentalSoft-4IIR (public) · **Branche de référence :** `main`  
**Coordinateur :** Amjad Chraibi · **Intégrateur S1 :** Amjad Chraibi (PR M1 relue par Omar)

---

## 1. En bref

| Indicateur | Valeur |
|---|---|
| Avancement global (moyenne des 6 modules) | **24 %** — détail par membre en §3 |
| Modules livrés | **1 / 6** — M1 (accès, rôles et comptes) |
| Tests automatisés | **46 / 46 verts** |
| Intégration continue | ✅ verte (`Java CI — DentalSoft`) |
| Pull request | **#1** — module M1 fusionné |
| Base technique | Java 17 (`--release 17`), Maven Wrapper 3.9.16, Swing, JDBC, MySQL 8 |
| Livrables de coordination | Deck 18 diapositives + rapport d'intégration + fiches M1–M6 |

Le socle et le module **M1** sont livrés et démontrables. Les modules **M2 à M6** sont planifiés par sprint (§5) et démarrent sur cette base.

👉 **Présentation pour la revue (18 diapositives) : [`docs/presentation/DentalSoft_Etat_Avancement_03_12_2026.pdf`](docs/presentation/DentalSoft_Etat_Avancement_03_12_2026.pdf)**  
👉 **Rapport d'intégration : [`docs/10_Rapport_integration.md`](docs/10_Rapport_integration.md)**  
👉 **Diagrammes : [`docs/images/`](docs/images/)**

> Les dossiers de tâches sont livrés **séparément**, un par membre (`DentalSoft_Taches.zip`) : le dépôt garde les fiches Markdown/PDF et le dépôt miroir `DentalSoft-Taches`.

---

## 2. Avancement par module

| # | Responsable | Périmètre | Avancement | État | Preuve |
|---|---|---|---:|---|---|
| M1 | **Amjad Chraibi** | Architecture Maven, connexion, rôles et comptes | **97 %** | ✅ **Livré** | commits `4dcac9d`, `25dc80d`, `2704028`, `e9eccd1`, `3137311` ; 46 tests |
| M2 | Omar Mataoui | Patients, dossier unique, recherche, archivage | **25 %** | 🔜 Socle patient, module à compléter (S1–S2) | `Patient`, `PatientRepo`, tests socle |
| M3 | Yassine Taimi | Agenda, rendez-vous, contrôle des conflits | **2 %** | ⏳ Planifié (S2) | domaine esquissé |
| M4 | Sami Zinbi | Consultations, actes et interventions | **2 %** | ⏳ Planifié (S2–S3) | domaine esquissé |
| M5 | Ali Oakil | Factures, paiements et caisse | **2 %** | ⏳ Planifié (S3) | domaine esquissé |
| M6 | Meryem Yousfi | Statistiques, charges, tableaux de bord, documentation | **16 %** | ⏳ Partiel (S3–S4) | documentation et supports |

**Lecture :** l'avancement est calculé par module comme `somme(poids × taux d'achèvement)`, avec des poids qui totalisent 100 %. L'avancement global est la moyenne simple des six modules : `(97 + 25 + 2 + 2 + 2 + 16) / 6 = 24 %`. Le détail des poids est dans chaque fiche de membre (section 10) et dans le deck (diapositives 3 à 12).

---

## 3. Détail du module M1 (livré)

### Fonctionnalités livrées

- **Connexion / déconnexion** avec message d'erreur générique (BNF-01) : le même message pour un mauvais mot de passe et un login inconnu.
- **Validation du formulaire** avant tout accès à la base : erreurs indexées par champ (`login`, `password`, `_global`) dans `AuthResult`.
- **Session** et règle **RG-02** : le médecin hérite des droits de la secrétaire, calculés une seule fois dans `Session` (jamais dupliqués en base).
- **Contrôle d'accès centralisé** (`AuthorizationService`) : toute action protégée exige une session valide (RG-03).
- **Gestion des comptes** : création, activation/désactivation, attribution des rôles, protection du **dernier administrateur**.
- **Profil** : consultation et modification du nom/prénom via un DTO, sans exposer l'entité persistée.
- **Changement de mot de passe** : vérification de l'ancien, contrôle du nouveau (8 caractères, majuscule, minuscule, chiffre, confirmation), nouveau hash PBKDF2 enregistré en base.
- **Écrans Swing** : `LoginPanel` (erreurs par champ), `AccountPanel`, `ProfilPanel`, `PasswordChangeDialog`, câblés dans `MainFrame`.
- **Tables MySQL** `utilisateur`, `role`, `utilisateur_role` + 3 comptes fictifs hachés en **PBKDF2**.
- **Deux modes de DAO** : `memory` (démo et tests sans MySQL) et `mysql` (JDBC réel).
- **Conteneur Spring Boot** : `ApplicationContext` + `SpringConfiguration` instancient les services et injectent les dépendances par constructeur ; le SQL reste uniquement dans les DAO (voir PV-13).
- **JAR exécutable** (Maven Shade) avec `application.properties` **externe**, lu à côté du JAR ou via `-Ddentalsoft.config=...`.

### Couches et classes ajoutées pour les cas d'utilisation du professeur

| Couche | Éléments |
|---|---|
| Domain | `Utilisateur`, `Role` (privileges), `Session` (RG-02), `Patient` |
| DTO | `AuthRequest`, `AuthResult`, `UserPrincipal`, `UserProfileDto`, `UserProfileUpdateRequest`, `PasswordChangeRequest` |
| Repository | `UserRepository` (+ `updatePassword`), implémentations `memory` et `MySQL` |
| Service | `AuthService` (+ `authenticate`, `changePassword`, `updateCurrentProfile`), `LoginFormValidator`, `PasswordEncoder`, `AuthorizationService`, `UserService` |
| Controller | `LoginController` + `LoginControllerImpl`, `PatientController` |
| View / UI Model | `LoginPanel`, `ProfilPanel`, `PasswordChangeDialog`, `AccountPanel`, `AccountTableModel` |
| Configuration | `AppConfig` (classpath + fichier externe + BOM UTF-8), `SpringConfiguration` (`memory`/`mysql`) |

### Preuves

| Preuve | Référence |
|---|---|
| Code source | `src/main/java/ma/dentalsoft` (domaine, DTO, service, repository, contrôleur, ui, config) |
| Tests | `.\mvnw.cmd -B clean test` → **46 tests, 0 échec, 0 erreur** |
| Intégration continue | `Java CI — DentalSoft` : success |
| JAR | `target/DentalSoft-1.0.0.jar` + `application.properties` externe |
| Guide de compréhension | `docs/pdf/08_M1_Amjad_Guide_de_comprehension.pdf` |
| Fiche de rôle | `docs/pdf/01_M1_Amjad_Chraibi.pdf` |
| Dossier de réalisation | `docs/pdf/07_M1_Amjad_Dossier_de_realisation.pdf` |
| Rapport d'intégration | `docs/10_Rapport_integration.md` |
| Diagrammes | `docs/images/use_case_authentification.png`, `use_case_patient.png`, `sequence_globale.png` |

---

## 4. Qualité et automatisation

- **46 tests JUnit** exécutables **sans base** grâce au DAO `memory`.
- **CI Maven** sur chaque push et chaque pull request (`.github/workflows/ci.yml`).
- Aucun SQL dans la vue : SQL uniquement dans les DAO.
- Aucun mot de passe en clair : PBKDF2 avec sel (BNF-02).
- Configuration locale (`application-local.properties`) ignorée par Git.
- Aucune donnée réelle : uniquement des données fictives.
- JAR testé avec un `application.properties` externe (mode `memory` puis erreur MySQL explicite).

---

## 5. Plan des sprints restants

| Sprint | Objectif démontrable | Modules | Cible |
|---|---|---|---|
| S1–S2 | Patient + dossier créés dans une transaction, recherche, vues | M2 (Omar) | 65 % |
| S2 | Agenda sans double réservation | M3 (Yassine) | 45 % |
| S2–S3 | Consultation + actes à prix figé + documents | M4 (Sami) | 40 % |
| S3 | Facture soldée par deux paiements + caisse | M5 (Ali) | 40 % |
| S3–S4 | Dashboard recettes/charges/solde + supports | M6 (Meryem) | 45 % |
| S4 | Profil/cabinet, tests croisés, README, vidéo, paquet final | Tous | 100 % |

**Prochaine étape immédiate :** Omar ouvre `feature/M2-patient-dossier` et porte le module Patient du professeur (domaine, validateur, inscription transactionnelle, DTO, vues). Amjad prépare le JAR + `application.properties` externe et la démonstration de la chaîne complète.

---

## 6. Décisions en attente de l'encadrant

| ID | Sujet | Position provisoire retenue |
|---|---|---|
| **PV-02** | Droits financiers du médecin (RG-02 vs cases N) | Non accordés avant décision écrite ; Ali (M5) concerné |
| **Tech** | JDK 27 (JAR du professeur) vs Java 17 (guide + CI) | Java 17 maintenu ; JAR testé sous JBR 25 |
| **Charte** | Navy/Teal (PDF) vs `#673AB7` / `#03A9F4` (cahier) | Charte du cahier maintenue |
| **Message** | « Connexion impossible » vs « Identifiant ou mot de passe incorrect. » | Message actuel maintenu (générique) |
| **PV-13** | Spring interdit par le guide vs conteneur IoC Spring Boot | Spring Boot 3.5.6 limité à l'IoC ; JDBC pur, sans ORM |
| **Config** | `application.properties` dans ou hors du JAR | Externe, à côté du JAR, surchargeable |

---

## 7. Pour les camarades — démarrer en 2 minutes

```powershell
git clone https://github.com/AMJAD99999/DentalSoft-4IIR.git
cd DentalSoft-4IIR
git checkout -b feature/M2-patient-dossier
.\mvnw.cmd -B clean test
```

**Mode sans MySQL** : copier `src/main/resources/application-local.properties.example` vers `application-local.properties`, puis mettre `repository.mode=memory`.

**Comptes de démonstration :** `admin/admin123`, `secretaire/sec123`, `medecin/med123`.

**JAR + configuration externe :**

```powershell
.\mvnw.cmd -B -DskipTests package
java -jar target\DentalSoft-1.0.0.jar
# application.properties doit être placé à côté du JAR
```

> Le dépôt est en **lecture publique** : le professeur et les camarades peuvent consulter l'état immédiatement. Pour **contribuer** (pousser du code), les camarades doivent accepter l'invitation **Write** : Omar (@omarmaataoui25) est invité, les 4 autres restent à ajouter dans *Settings → Collaborators*. Les pseudos d'exemple restants sont à remplacer dans `.github/CODEOWNERS`.

---

## 8. Livrables de coordination et d'intégration

| Livrable | Fichier |
|---|---|
| Deck de coordination (tâches, poids, avancement, sprint, risques) | `docs/presentation/DentalSoft_Etat_Avancement_03_12_2026.pdf` |
| Rapport d'intégration (branches, conflits, vérifications, simulation) | `docs/10_Rapport_integration.md` |
| Diagramme de cas d'utilisation — Authentification | `docs/images/use_case_authentification.png` |
| Diagramme de cas d'utilisation — Patient | `docs/images/use_case_patient.png` |
| Diagramme de séquence global | `docs/images/sequence_globale.png` |
| Fiches M1–M6 (poids et objectifs de sprint) | `docs/taches/` |
| Répartition des rôles et tableau consolidé | `docs/02_Repartition_des_roles.md` |
