# Rapport d'intégration — DentalSoft V1.0

**Équipe 4IIR — EMSI Rabat — Pr. Omar El Midaoui**  
**Date :** 3 décembre 2026 · **Période évaluée :** 19 novembre – 3 décembre 2026  
**Dépôt :** <https://github.com/AMJAD99999/DentalSoft-4IIR> · **Branche de référence :** `main`

> Ce rapport couvre les exigences du guide « Consignes pour l'évaluation d'état d'avancement » : stratégie de branches et de fusion, état des modules au merge, conflits et causes, solutions et fichiers, contrôles après fusion, problèmes ouverts et responsables, diagramme de séquence global et simulation multi-modules.

---

## 1. Stratégie de branches, de fusion et de résolution des versions

| Élément | Règle appliquée |
|---|---|
| Branche stable | `main` — référence unique, protégée par Pull Request (activation à finaliser) |
| Branches de travail | `feature/M<num>-<description>` (ex. `feature/M2-patient-dossier`) |
| Synchronisation | `git fetch origin` puis `rebase` sur `main` avant d'ouvrir la PR |
| Revue | 1 relecteur au minimum, différent de l'auteur unique de la PR |
| Intégration continue | `./mvnw -B test` obligatoire sur chaque push et chaque PR |
| Fusion | **squash merge** : un commit lisible par module dans `main` |
| Conflits | résolution locale, puis PR de correction ; jamais de `force-push` sur `main` |
| Ordre de fusion | M1 → M2 → (M3, M4) → M5 → M6 |
| Contrats | DTO et interfaces de services figés avant le merge ; les modules ne dépendent jamais d'une implémentation |

**Pourquoi cet ordre ?** M1 fournit la session, les rôles et la configuration. M2 fournit le patient et le dossier, dont dépendent l'agenda (M3), les consultations (M4), la facturation (M5) et les indicateurs (M6). M3 et M4 peuvent avancer en parallèle une fois M2 fusionné.

**Résolution des versions :** une seule version de chaque dépendance est imposée par le `pom.xml` parent (Spring Boot 3.5.6 pour l'IoC, MySQL Connector/J, Lombok, JUnit 4). Les branches ne modifient pas ces versions sans accord du coordinateur.

---

## 2. Modules intégrés et état au moment du merge

| Module | Auteur | Branche | État au 03/12/2026 | Preuve |
|---|---|---|---|---|
| M1 — Architecture, connexion, rôles, comptes | Amjad Chraibi | `feature/M1-acces` | **Fusionné** dans `main` | PR #1, fusion `e9eccd1`, livrable au `3137311` |
| M2 — Patients, dossier, recherche, archivage | Omar Mataoui | `feature/M2-patient-dossier` | Socle `Patient` simplifié présent ; module à compléter | `domain/Patient.java`, `PatientRepo` |
| M3 — Agenda, rendez-vous, conflits | Yassine Taimi | à ouvrir | Planifié (S2) | — |
| M4 — Consultations, actes, documents | Sami Zinbi | à ouvrir | Planifié (S2–S3) | — |
| M5 — Factures, paiements, caisse | Ali Oakil | à ouvrir | Planifié (S3) | — |
| M6 — Statistiques, charges, dashboard | Meryem Yousfi | à ouvrir | Documentation partielle ; code planifié | `docs/` |

**Socle commun déjà dans `main` :** domaine (`Utilisateur`, `Role`, `Session`, `Patient`), DTO de sécurité, repositories mémoire et MySQL, services, contrôleurs, vues Swing, configuration Spring/JDBC, `schema.sql`, `seed.sql`, CI.

### Arborescence d'intégration (3 couches logiques, 2 tiers physiques)

```text
UI Swing (View + UI Model)
   LoginPanel · AccountPanel · ProfilPanel · PasswordChangeDialog · MainFrame
        │  appels de contrôleurs, jamais de SQL
Contrôleurs (adaptation vue ↔ service)
   LoginController · PatientController
        │  DTO
Services (cas d'utilisation, validation, transactions)
   AuthService · AuthorizationService · UserService · PatientService
        │  interfaces de repositories
Repositories (contrats + JDBC MySQL / mémoire)
   UserRepository · PatientRepo
        │  SQL préparé
MySQL 8 (utilisateur, role, utilisateur_role, patient)
```

---

## 3. Conflits et incompatibilités rencontrés

| # | Problème | Cause | Solution appliquée | Fichiers concernés | Vérification |
|---|---|---|---|---|---|
| 1 | Deux assemblages de contexte | Un conteneur maison coexistait avec Spring | Un seul `SpringConfiguration` ; injection par constructeur ; `@ConditionalOnProperty` pour `memory`/`mysql` | `config/SpringConfiguration.java`, `config/ApplicationContext.java` | Démarrage en mode `memory` réussi |
| 2 | Packages `ma.dentalPro` vs `ma.dentalsoft` | Reprise du code de référence du professeur | Adaptation des packages et imports, pas de copier-coller brut | `src/main/java/ma/dentalsoft/**` | Compilation de 52 sources |
| 3 | BCrypt (référence) vs PBKDF2 (projet) | Dépendances et choix de hachage différents | Façade `PasswordEncoder` + `Pbkdf2PasswordEncoder` ; le service ne connaît que l'interface | `service/api/PasswordEncoder.java`, `service/impl/Pbkdf2PasswordEncoder.java` | `PasswordHasherTest`, `AuthUseCaseTest` |
| 4 | `Patient` simplifié vs modèle complet | Le socle ne portait que `id, nom, age` | Conserver le socle, porter le modèle du professeur en M2 avec migration et tests | `domain/Patient.java`, `repository/api/PatientRepo.java` | `PatientMemoryRepoTest`, `PatientServiceTest` |
| 5 | Absence de DTO côté authentification | Vue couplée au domaine et au repository | `dto/security/*` + `LoginController` + erreurs par champ | `dto/security/`, `ui/controllers/api/LoginController.java` | `AuthUseCaseTest` (11 tests) |
| 6 | `application.properties` dans le JAR | Configuration non modifiable après livraison | `AppConfig` lit le classpath puis un fichier à côté du JAR, puis `-Ddentalsoft.config=...` | `config/AppConfig.java`, `pom.xml` | Smoke test du JAR avec properties externe |
| 7 | Java 17 vs JDK 27 du professeur | Le JAR de référence est compilé en *major* 71 (Java 27) | Projet compilé `--release 17`, CI JDK 17 ; JAR testé sous JBR 25 | `pom.xml`, `.github/workflows/ci.yml` | `mvnw -B test` vert ; JAR démarre |
| 8 | Spring interdit par le guide | Choix du responsable du projet | Spring Boot limité à l'IoC : pas de Spring MVC, pas de Spring Data, pas d'ORM (PV-13) | `pom.xml`, `config/SpringConfiguration.java` | Revue des dépendances |
| 9 | Deux gestionnaires de mots de passe | Ancien code et nouvelle façade | Un seul bean `PasswordEncoder`, injecté dans `AuthServiceImpl` | `service/impl/AuthServiceImpl.java` | Tests de changement de mot de passe |

**Aucun conflit Git non résolu** n'est présent dans `main` au 3 décembre 2026. Les points ci-dessus sont des incompatibilités de conception, traitées avant ou pendant la fusion.

---

## 4. Contrôles effectués après la fusion

| Contrôle | Commande / moyen | Résultat |
|---|---|---|
| Compilation et tests unitaires | `.\mvnw.cmd -B clean test` | ✅ **46 tests**, 0 échec, 0 erreur |
| Intégration continue | GitHub Actions `Java CI — DentalSoft` | ✅ verte sur `main` |
| Démarrage sans base | `repository.mode=memory` | ✅ contexte Spring initialisé, écrans Swing disponibles |
| JAR exécutable | `java -jar target/DentalSoft-1.0.0.jar` | ✅ `Main-Class` présent, dépendances embarquées (shade) |
| Configuration externe | `application.properties` à côté du JAR | ✅ valeurs lues et surchargeables |
| Connexion MySQL | `repository.mode=mysql` + identifiants locaux | ⚠️ dépend du poste ; erreur explicite si MySQL est arrêté |
| Absence de secret | `git grep` sur les fichiers suivis | ✅ aucun mot de passe réel, `application-local.properties` ignoré |
| Cohérence des couches | revue de code | ✅ aucun SQL dans les vues ; SQL uniquement dans les repositories |

**Jeu de tests (46) :** `UserServiceTest` (9), `AuthServiceTest` (5), `AuthorizationServiceTest` (4), `PatientMemoryRepoTest` (3), `AuthUseCaseTest` (11), `LoginFormValidatorTest` (6), `AppTest` (2), `PasswordHasherTest` (2), `PatientServiceTest` (2), `AccountTableModelTest` (1), `SeedSqlTest` (1).

---

## 5. Simulation globale multi-modules

### 5.1 Diagramme de séquence global

![Diagramme de séquence global — connexion puis création/recherche patient](images/sequence_globale.png)

*Acteurs : Utilisateur, LoginPanel, LoginController, AuthService, UserRepository, MySQL, PatientController, PatientService/Repository. Le diagramme montre l'ordre des appels, la vérification du hash, le calcul RG-02, la création de session, puis la chaîne patient avec transaction et retour d'erreur.*

### 5.2 Scénario nominal exécuté

1. L'utilisateur saisit `admin / admin123` dans `LoginPanel`.
2. `LoginController` transmet un `AuthRequest` à `AuthService.authenticate`.
3. `AuthService` valide le formulaire (`LoginFormValidator`), interroge `UserRepository.findByLogin`, vérifie le hash PBKDF2, applique RG-02 et crée la `Session`.
4. `AuthResult.success(UserPrincipal)` remonte les rôles et privilèges ; `MainFrame` ouvre l'espace correspondant.
5. L'utilisateur crée ou recherche un patient via `PatientController`.
6. `PatientService` appelle les repositories patient/dossier dans une transaction : `commit` si tout réussit, `rollback` sinon.
7. Un autre module (consultation, facture, dashboard) consomme le patient par son DTO sans dupliquer sa persistance.

### 5.3 Cas d'erreur vérifiés

| Cas | Résultat attendu | Résultat observé |
|---|---|---|
| Login inconnu ou mauvais mot de passe | Message générique unique (BNF-01), pas de session | ✅ `Identifiant ou mot de passe incorrect.` |
| Champ login ou mot de passe vide | Erreurs indexées par champ dans `AuthResult` | ✅ `LoginFormValidatorTest` |
| Changement de mot de passe : ancien faux | Refus explicite, hash inchangé | ✅ `AuthUseCaseTest` |
| Changement de mot de passe : confirmation différente | Refus explicite | ✅ `AuthUseCaseTest` |
| Échec de création du dossier | Rollback : aucun patient partiel | ✅ test de transaction (M2) |
| Action protégée sans session | `IllegalStateException` | ✅ `AuthorizationServiceTest` |
| MySQL arrêté | Message d'erreur explicite, pas de fuite de stack dans l'UI | ✅ test manuel du JAR |

### 5.4 Ce que la simulation prouve

- **Adaptabilité des contrats :** les contrôleurs n'utilisent que les interfaces de services ; les DTO traversent les couches sans exposer les entités persistées.
- **Compatibilité des DTO :** `AuthRequest`, `AuthResult`, `UserPrincipal`, `UserProfileDto`, `PasswordChangeRequest` sont stables entre la vue, le contrôleur et le service.
- **Cohérence des données :** la création patient + dossier est atomique (commit/rollback).
- **Navigation :** `LoginView` → `MainFrame` → `ProfilPanel` / `AccountPanel` → retour à `LoginView` après déconnexion.
- **Droits :** RG-02 (médecin hérite de secrétaire) et RG-03 (session valide) sont vérifiés avant l'action.

---

## 6. Problèmes encore ouverts et responsables

| # | Problème | Impact | Responsable | Échéance |
|---|---|---|---|---|
| 1 | Module Patient du professeur non encore porté | M2, puis M3–M6 | Omar Mataoui | S2 |
| 2 | Branches M3–M6 non ouvertes | Intégration partielle | Yassine, Sami, Ali, Meryem | S2–S3 |
| 3 | Protection de `main` non activée sur GitHub | Risque de push direct | Amjad Chraibi | immédiat |
| 4 | Identifiants GitHub manquants pour 4 membres | Contributions bloquées | Amjad Chraibi | immédiat |
| 5 | PV-02 (droits finance du médecin) non tranché | M5 | Encadrant / Ali | avant S3 |
| 6 | JDK 27 vs Java 17 | Reproductibilité du JAR | Encadrant / Amjad | avant livraison |
| 7 | PV-13 (Spring comme IoC) à valider | Conformité au guide | Encadrant | avant livraison |
| 8 | Configuration MySQL propre à chaque poste | Démo | Chaque membre | avant démo |

---

## 7. Conclusion d'intégration

Le socle et le module M1 sont fusionnés, testés et configurables hors JAR. Les contrats de services et les DTO sont posés pour les cinq modules restants. Le principal risque d'intégration n'est plus technique mais **de séquencement** : tant que M2 n'est pas fusionné, M3–M6 ne peuvent pas produire de données réelles. La prochaine revue d'intégration doit donc vérifier en priorité la fusion de M2, puis la chaîne patient → agenda → consultation → facture → dashboard.
