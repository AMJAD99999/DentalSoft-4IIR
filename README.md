# DentalSoft V1.0 — Application de gestion de cabinet dentaire (YOU SMILE)

Projet de module **Java avancée** — EMSI Rabat — Pr. Omar El Midaoui.  
Équipe 4IIR : Amjad Chraibi, Omar Mataoui, Yassine Taimi, Sami Zinbi, Ali Oakil, Meryem Yousfi.

> Ce dossier est le **socle de départ** livré aux six étudiants. Il reprend le ZIP `DentalPro_IntelliJ_Pret_a_Executer.zip`, l'aligne sur le dossier de spécification du professeur et ajoute toute la documentation académique. Il ne prétend pas livrer les 36 besoins fonctionnels : il fournit l'architecture, la configuration, un squelette Swing et le plan de réalisation jusqu'au 27 décembre 2026.

---

## État d'avancement (16 décembre 2026)

| Indicateur | Valeur |
|---|---|
| Avancement global (moyenne des 6 modules) | **25 %** (M1 clôturé à 100 %) |
| Modules terminés | **1 / 6** — M1 clôturé (accès, rôles, comptes, JAR) |
| Tests automatisés | **46 / 46 verts** |
| Intégration continue | ✅ verte (`Java CI — DentalSoft`) |
| Dépôt | https://github.com/AMJAD99999/DentalSoft-4IIR |

Le socle et le module **M1** sont livrés et démontrables ; les modules **M2 à M6** sont planifiés par sprint.

👉 **Détail complet de l'avancement : [`ETAT_AVANCEMENT.md`](ETAT_AVANCEMENT.md)**  
👉 **Présentation pour l'encadrant (PDF, 18 diapositives) : [`docs/presentation/DentalSoft_Etat_Avancement_16_12_2026.pdf`](docs/presentation/DentalSoft_Etat_Avancement_16_12_2026.pdf)**  
👉 **Rapport d'intégration : [`docs/10_Rapport_integration.md`](docs/10_Rapport_integration.md)**

---

## 1. Ce qui est déjà en place

| Élément | État |
|---|---|
| Projet Maven Java 17, `groupId=ma.dentalsoft`, `artifactId=DentalSoft` | ✅ |
| Séparation en couches `ui` / `service` / `repository` / `domain` / `config` / `shared` | ✅ |
| Conteneur Spring Boot (`ApplicationContext` + injection par constructeur) | ✅ |
| Configuration externe (`application.properties` + surcharge locale ignorée par Git) | ✅ |
| DAO JDBC MySQL avec `PreparedStatement` et `RowMapper` explicite | ✅ |
| Mode `memory` permettant de démarrer et tester **sans MySQL** | ✅ |
| Socle Swing : connexion, fenêtre principale, `JTable`, `SwingWorker` | ✅ |
| Comptes fictifs avec mots de passe hachés PBKDF2 (aucun mot de passe en clair) | ✅ |
| Règle RG-02 : le médecin hérite des droits de la secrétaire | ✅ centralisée dans `Session` |
| Tests JUnit exécutables sans base : 46 tests verts | ✅ |
| GitHub : `CODEOWNERS`, modèles d'issues/PR, CI Maven | ✅ |
| Modèle Patient complet (nom, prénom, date de naissance, etc.) | ❌ à faire en S1 — voir cahier des charges |
| Agenda, consultations, facturation, caisse, tableau de bord | ❌ à faire en S2/S3 — voir backlog |

> ⚠️ **Écart assumé — Spring Boot.** Le guide du professeur interdit les frameworks applicatifs. À la demande du responsable du projet, **Spring Boot 3.5.6** sert uniquement de **conteneur IoC** (pas de Spring MVC, pas de Spring Data, pas d'ORM) ; la persistance reste **JDBC/MySQL**, et le SQL reste dans les DAO. Cet écart est consigné en **PV-13** (`docs/08_Decisions_a_valider_PV.md`) et doit être validé par l'enseignant. Le code compile en **Java 17** (`--release 17`).

---

## 2. Prérequis

- JDK 17 ou supérieur
- **Aucune installation de Maven n'est nécessaire** : le projet fournit le Maven Wrapper (Maven 3.9.16 téléchargé automatiquement au premier lancement). Maven intégré d'IntelliJ fonctionne aussi.
- MySQL 8.0+ uniquement pour le mode `mysql`
- IntelliJ IDEA (dernière version)
- Git + compte GitHub

---

## 3. Démarrage en 3 minutes

### 3.1 Ouvrir le projet

1. Décompresser le dossier si besoin.
2. IntelliJ → **File > Open** → sélectionner le dossier contenant `pom.xml`.
3. Accepter **Load Maven Project**.
4. **File > Project Structure > Project** → SDK = 17 ou plus.
5. Mettre l'encodage des fichiers en **UTF-8**.

### 3.2 Choisir le mode

Copier `src/main/resources/application-local.properties.example` vers un fichier **`application-local.properties`** à la racine du projet.  
Ce fichier est ignoré par Git : chaque étudiant garde ses réglages.

```properties
# Pour démarrer sans MySQL :
repository.mode=memory
```

ou

```properties
# Pour travailler avec votre MySQL local :
repository.mode=mysql
dataSource.user=root
dataSource.pass=VotreMotDePasseLocal
```

⚠️ Écrire ce fichier en **UTF-8 sans BOM** (IntelliJ : `*n`, pas `UTF-8 with BOM`). Un BOM empêcherait la surcharge de `repository.mode`.

### 3.3 Créer la base (mode mysql uniquement)

Exécuter `src/main/resources/db/schema.sql` dans MySQL Workbench.  
Une migration optionnelle est commentée en fin de fichier si la table existait déjà.

### 3.4 Lancer

| Classe principale | Rôle |
|---|---|
| `ma.dentalsoft.DentalSoftApplication` | Interface Swing (à utiliser pour la démonstration) |
| `ma.dentalsoft.ConsoleApp` | Menu console de diagnostic rapide |

### 3.5 Construire et tester avec Maven (Wrapper inclus)

Le dépôt contient `mvnw`, `mvnw.cmd` et `.mvn/wrapper/maven-wrapper.properties`. Ils garantissent à toute l'équipe et à la CI la **même version de Maven**, sans installation locale.

```powershell
# Windows (PowerShell)
.\mvnw.cmd -B clean test
```

```bash
# Linux / macOS
./mvnw -B clean test
```

Au premier appel, le script télécharge Maven 3.9.16 dans `~/.m2/wrapper/dists`, puis utilise ce Maven pour résoudre les dépendances et exécuter les 46 tests JUnit. Résultat attendu : `BUILD SUCCESS`.

Dans IntelliJ : **Maven tool window > Reload All Maven Projects**. Le wrapper peut aussi être sélectionné dans **Settings > Build Tools > Maven > Maven home path** si vous préférez qu'IntelliJ l'utilise.

### 3.6 Construire et lancer le JAR avec une configuration externe

Le JAR est construit par `maven-shade-plugin` (dépendances embarquées, `Main-Class` = `ma.dentalsoft.DentalSoftApplication`).

```powershell
.\mvnw.cmd -B -DskipTests package
# produits : target\DentalSoft-1.0.0.jar
```

Placer **`application.properties` à côté du JAR** (obligatoire pour le mode `mysql`) :

```properties
repository.mode=mysql
dataSource.driver=com.mysql.cj.jdbc.Driver
dataSource.url=jdbc:mysql://localhost:3306/dentalSoftBD
dataSource.user=root
dataSource.pass=VotreMotDePasseLocal
```

Puis lancer :

```powershell
java -jar DentalSoft-1.0.0.jar
# ou, si le fichier est ailleurs :
java -Ddentalsoft.config=C:\chemin\application.properties -jar DentalSoft-1.0.0.jar
```

`AppConfig` charge dans cet ordre : classpath, puis fichier à côté du JAR, puis `application-local.properties`, puis le fichier désigné par `-Ddentalsoft.config`. Le JAR reste donc configurable **sans recompilation**.

### 3.7 Comptes fictifs de démonstration

| Identifiant | Mot de passe | Rôles |
|---|---|---|
| `admin` | `admin123` | ADMINISTRATEUR |
| `secretaire` | `sec123` | SECRETAIRE |
| `medecin` | `med123` | MEDECIN + SECRETAIRE (RG-02) |

Les mots de passe sont stockés sous forme d'empreintes PBKDF2 générées au démarrage. Aucun mot de passe en clair n'est écrit dans la base, les logs ou le dépôt.

---

## 4. Structure du code

```text
.mvn/wrapper/maven-wrapper.properties   Version Maven 3.9.16 utilisee par le wrapper
mvnw                                   Script Maven pour Linux/macOS
mvnw.cmd                               Script Maven pour Windows
pom.xml                                Dependances et configuration de build
src/main/java/ma/dentalsoft
├── DentalSoftApplication.java   Point d'entrée Swing
├── ConsoleApp.java              Mode diagnostic console
├── config/                      AppConfig, ApplicationContext, SpringConfiguration, JdbcConnectionFactory
├── domain/                      Patient, Utilisateur, Role, Session
├── dto/                         AuthRequest, AuthResult, UserPrincipal, UserProfileDto, PasswordChangeRequest
├── repository/
│   ├── api/                     PatientRepo, UserRepository (+ updatePassword), CrudRepo
│   ├── jdbc/                    JdbcUtil, RowMappers
│   ├── mySql/                   PatientRepoImpl, UserRepoImpl (JDBC/MySQL)
│   └── memoryDataBase/          PatientRepoImpl, UserRepoImpl, VirtualDataBase
├── service/
│   ├── api/                     PatientService, AuthService, AuthorizationService, UserService,
│   │                            LoginFormValidator, PasswordEncoder
│   └── impl/                    PatientServiceImpl, AuthServiceImpl, AuthorizationServiceImpl,
│                                UserServiceImpl, LoginFormValidatorImpl, Pbkdf2PasswordEncoder
├── shared/                      RepositoryException, PasswordHasher
└── ui/
    ├── controllers/             LoginController, PatientController (+ implémentations)
    ├── model/                   PatientTableModel, AccountTableModel
    └── view/                    LoginView, LoginPanel, MainFrame, AccountPanel, ProfilPanel,
                                 PasswordChangeDialog
```

---

## 5. Documentation du projet

| Fichier | Contenu |
|---|---|
| `ETAT_AVANCEMENT.md` | **État d'avancement daté** pour l'encadrant et l'équipe |
| `docs/taches/` | **Un dossier de tâches par membre** (M1 à M6) : fiche `.md` + PDF |
| `docs/presentation/` | Présentation PDF/HTML de la revue du 3 décembre 2026 (18 diapositives) |
| `docs/10_Rapport_integration.md` | **Rapport d'intégration** : branches, merge, conflits, contrôles, simulation |
| `docs/images/` | Diagrammes de cas d'utilisation (auth, patient) et séquence globale |
| `docs/pdf/` | PDF des livrables M1 (fiche, guide, dossier de réalisation, répartition et synthèse) |
| `docs/00_Analyse_ecarts_guide_professeur.md` | Écart entre le ZIP reçu et le guide du professeur |
| `docs/01_Cahier_des_charges.md` | Cahier des charges académique (BF, BNF, RG, architecture) |
| `docs/02_Repartition_des_roles.md` | Rôles des 6 étudiants, revues tournantes, preuves |
| `docs/03_Backlog_Sprints_Issues.md` | Backlog, sprints S0–S4, issues GitHub prêtes à copier |
| `docs/04_Guide_IntelliJ_GitHub.md` | Procédure IntelliJ + Git/GitHub pas à pas |
| `docs/05_Strategie_Tests_et_Acceptation.md` | Stratégie de test et scénarios d'acceptation |
| `docs/06_Rapport_final.md` | Rapport final à compléter |
| `docs/07_Matrice_tracabilite.md` | Traçabilité BF → US → écran → table → test |
| `docs/08_Decisions_a_valider_PV.md` | Décisions à valider avec l'enseignant |
| `docs/09_Scenario_demonstration.md` | Scénario de démonstration reproductible |

---

## 6. Git en bref

```powershell
git switch -c feature/amjad-config-ioC
git add .
git commit -m "feat(config): ajout du contexte IoC et du mode memory"
git push -u origin feature/amjad-config-ioC
```

Ensuite : ouvrir une **Pull Request** vers `main`, attendre au moins une revue d'un autre membre, puis fusionner.

---

## 7. Limites connues du socle

- Le modèle `Patient` reste simplifié (`id`, `nom`, `age`) : l'étendre selon BF-08 et le dictionnaire de données du professeur.
- L'authentification utilise des comptes fictifs en mémoire : migrer vers les tables `utilisateur`, `role` et `utilisateur_role` en S1.
- Les parcours cliniques, agende, facturation et indicateurs ne sont pas encore implémentés : voir le backlog.
- Aucune donnée réelle de patient ne doit être utilisée (RG-13).
