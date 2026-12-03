# État d'avancement — DentalSoft V1.0

**Date :** 3 décembre 2026  
**Équipe 4IIR — EMSI Rabat :** Amjad Chraibi, Omar Mataoui, Yassine Taimi, Sami Zinbi, Ali Oakil, Meryem Yousfi  
**Dépôt :** https://github.com/AMJAD99999/DentalSoft-4IIR (public) · **Branche de référence :** `main`

---

## 1. En bref

| Indicateur | Valeur |
|---|---|
| Modules terminés | **1 / 6** — M1 (accès, rôles et comptes) |
| Tests automatisés | **29 / 29 verts** |
| Intégration continue | ✅ verte (`Java CI — DentalSoft`) |
| Pull request | **#1** — module M1 |
| Base technique | Java 17, Maven Wrapper 3.9.16, Swing, JDBC, MySQL 8 |

Le socle et le module **M1** sont livrés et démontrables. Les modules **M2 à M6** sont planifiés par sprint (§5) et démarrent sur cette base.

👉 **Présentation pour la revue (11 diapositives) : [`docs/presentation/DentalSoft_Etat_Avancement_03_12_2026.pdf`](docs/presentation/DentalSoft_Etat_Avancement_03_12_2026.pdf)**

> Les dossiers de tâches sont livrés **séparément**, un par membre (`DentalSoft_Taches.zip`) : le dépôt ne garde que les PDF des livrables.

---

## 2. Avancement par module

| # | Responsable | Périmètre | État | Preuve |
|---|---|---|---|---|
| M1 | **Amjad Chraibi** | Architecture Maven, connexion, rôles et comptes | ✅ **Terminé** | commits `4dcac9d`, `25dc80d`, `2704028` ; 29 tests |
| M2 | Omar Mataoui | Patients, dossier unique, recherche, archivage | 🔜 Socle patient existant, module à compléter (S1) | — |
| M3 | Yassine Taimi | Agenda, rendez-vous, contrôle des conflits | ⏳ Planifié (S2) | — |
| M4 | Sami Zinbi | Consultations, actes et interventions | ⏳ Planifié (S2) | — |
| M5 | Ali Oakil | Factures, paiements et caisse | ⏳ Planifié (S3) | — |
| M6 | Meryem Yousfi | Statistiques, charges, tableaux de bord, documentation | ⏳ Planifié (S3) | — |

---

## 3. Détail du module M1 (terminé)

### Fonctionnalités livrées

- **Connexion / déconnexion** avec message d'erreur générique (BNF-01) : le même message pour un mauvais mot de passe et un login inconnu.
- **Session** et règle **RG-02** : le médecin hérite des droits de la secrétaire, calculés une seule fois dans `Session` (jamais dupliqués en base).
- **Contrôle d'accès centralisé** (`AuthorizationService`) : toute action protégée exige une session valide (RG-03).
- **Gestion des comptes** : création, activation/désactivation, attribution des rôles, protection du **dernier administrateur**.
- **Écrans Swing** : `LoginPanel`, `AccountPanel`, `ProfilPanel`, câblés dans `MainFrame`.
- **Tables MySQL** `utilisateur`, `role`, `utilisateur_role` + 3 comptes fictifs hachés en **PBKDF2**.
- **Deux modes de DAO** : `memory` (démo et tests sans MySQL) et `mysql` (JDBC réel).
- **Conteneur Spring Boot** : `ApplicationContext` + `SpringConfiguration` instancient les services et injectent les dépendances par constructeur ; le SQL reste uniquement dans les DAO (voir PV-13).

### Preuves

| Preuve | Référence |
|---|---|
| Code source | `src/main/java/ma/dentalsoft` (domaine, service, repository, ui, config) |
| Tests | `.\mvnw.cmd -B clean test` → `Tests run: 29, Failures: 0, Errors: 0` |
| Intégration continue | `Java CI — DentalSoft` : success |
| Guide de compréhension | `docs/pdf/08_M1_Amjad_Guide_de_comprehension.pdf` |
| Fiche de rôle | `docs/pdf/01_M1_Amjad_Chraibi.pdf` |
| Dossier de réalisation | `docs/pdf/07_M1_Amjad_Dossier_de_realisation.pdf` |
| Dossiers de tâches par membre | `docs/taches/` (M1 à M6) et dépôt `DentalSoft-Taches` |

---

## 4. Qualité et automatisation

- **29 tests JUnit** exécutables **sans base** grâce au DAO `memory`.
- **CI Maven** sur chaque push et chaque pull request (`.github/workflows/ci.yml`).
- Aucun SQL dans la vue : SQL uniquement dans les DAO.
- Aucun mot de passe en clair : PBKDF2 avec sel (BNF-02).
- Configuration locale (`application-local.properties`) ignorée par Git.
- Aucune donnée réelle : uniquement des données fictives.

---

## 5. Plan des sprints restants

| Sprint | Objectif démontrable | Modules |
|---|---|---|
| S1 | Patient + dossier créés dans une transaction, recherche | M2 (Omar) |
| S2 | Agenda + consultations/actes | M3 (Yassine), M4 (Sami) |
| S3 | Facturation/caisse + tableaux de bord | M5 (Ali), M6 (Meryem) |
| S4 | Profil/cabinet, tests croisés, README, vidéo, paquet final | Tous |

---

## 6. Décisions en attente de l'encadrant

| ID | Sujet | Position provisoire retenue |
|---|---|---|
| **PV-02** | Droits financiers du médecin (RG-02 vs cases N) | Non accordés avant décision écrite ; Ali (M5) concerné |
| **Tech** | JDK 25 (PDF V2.0) vs Java 17 (guide + CI) | Java 17 maintenu, `pom.xml` inchangé |
| **Charte** | Navy/Teal (PDF) vs `#673AB7` / `#03A9F4` (cahier) | Charte du cahier maintenue |
| **Message** | « Connexion impossible » vs « Identifiant ou mot de passe incorrect. » | Message actuel maintenu (générique) |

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

> Le dépôt est en **lecture publique** : le professeur et les camarades peuvent consulter l'état immédiatement. Pour **contribuer** (pousser du code), les camarades doivent accepter l'invitation **Write** : Omar (@omarmaataoui25) est invité, les 4 autres restent à ajouter dans *Settings → Collaborators*. Les pseudos d'exemple restants sont à remplacer dans `.github/CODEOWNERS`.
