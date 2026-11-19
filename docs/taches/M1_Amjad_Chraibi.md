# Fiche M1 — Amjad Chraibi — Architecture, connexion, rôles et comptes

**Source :** dossier V2.0, chapitre 4 (M1) + annexe A.  
**Branche :** `feature/M1-acces` (en cours : `feature/ac-auth-autorisation`).  
**Statut au 19/11/2026 :** socle IoC + auth + droits **terminé** (`5abc549`, 18 tests verts).

## 1. Objectif vérifiable
Un utilisateur autorisé se connecte ; un mauvais identifiant est refusé sans révéler l'existence du compte ; toute action protégée exige une session valide ; les comptes sont créés, activés et assignés à des rôles sans pouvoir supprimer le dernier administrateur.

## 2. Besoins couverts
BF-01, BF-02, BF-03, BF-04, BF-05, BF-06, BF-07 · BNF-01, BNF-02 · RG-02, RG-03.

## 3. Tâches assignées

| Tâche | Contenu | Sprint | Priorité | Co-responsable |
|---|---|---|---|---|
| T01 | Configurer Maven, JDK et structure DAO ⚠️ | S1 | M | — |
| T02 | Configurer MySQL, scripts et données fictives | S1 | M | Omar (M2) |
| T03 | Créer l'écran Login et l'authentification | S1 | M | — |
| T04 | Créer comptes, rôles et contrôle d'accès | S1 | M | — |
| T23 | Profil et paramètres du cabinet ⚠️ | S4 | S | Meryem (M6) |

## 4. Tickets S1

| Ticket | Tâche | Relecteur | Charge | Preuve |
|---|---|---|---|---|
| SB-01 | Initialiser Maven / environnement | Omar | 4 h | ✅ `mvn test`, appli démarre — fait |
| SB-02 | Compte utilisateur, login et session | Sami | 6 h | ✅ connexion/refus prouvés — fait (`5abc549`) |

## 5. Fichiers à créer / modifier

**Déjà livrés :** `domain/Session.java`, `service/api/AuthorizationService.java`, `service/impl/AuthorizationServiceImpl.java`, `config/ApplicationContext.java`, `application.properties`, `AuthServiceTest.java`, `AuthorizationServiceTest.java`.

**Reste à faire (P1) :**
- `repository/api/UserRepository.java` : `create`, `update`, `activate`, `setRoles`, `findAll`, `existsByLogin`.
- `repository/jdbc/UserRepoJdbc.java` (mode `mysql`) + `memoryDataBase/UserRepoImpl.java` enrichi.
- `service/api/UserService.java` + `service/impl/UserServiceImpl.java` : login unique, activation, protection du dernier admin.
- `ui/view/LoginPanel.java`, `ui/view/AccountPanel.java`, `ui/view/ProfilPanel.java` (T23).
- `src/main/resources/db/schema.sql` : tables `utilisateur`, `role`, `utilisateur_role` (avec Omar).
- `application-local.properties.example` (déjà présent) — ne jamais committer le fichier réel.

## 6. Critères d'acceptation à prouver

| CA | Résultat attendu |
|---|---|
| CA-01 / CA-02 | Connexion valide admise ; compte inactif refusé ; message neutre identique. |
| CA-03 | Profil consultable et modifiable par son propriétaire. |
| CA-04 / CA-05 | Login unique (insensible à la casse) ; dernière désactivation d'admin refusée. |
| CA-06 | Rôles attribuables ; RG-02 calculée une seule fois dans `Session`. |
| CA-07 | Paramètres cabinet enregistrés et rechargés après redémarrage (T23). |
| BNF-01 | Session déconnectée → `IllegalStateException` sur action protégée. |

## 7. Dépendances et relecture
- **Dépend de :** rien (fournit la configuration commune aux autres).
- **Fournit à :** M2 (config JDBC), M4 (autorisations documents), tous (`AuthorizationService`).
- **Relecteurs :** Omar (SB-01), Sami (SB-02), Meryem (T23).

## 8. ⚠️ Points d'arbitrage
- **Java :** le PDF demande JDK 25 + `release=25`. On **maintient Java 17** (guide + CI + Lombok). Ne pas modifier `pom.xml` sans validation.
- **Message :**PDF « Connexion impossible » vs notre « Identifiant ou mot de passe incorrect. ». On garde le nôtre.
- **RG-02 finance (PV-02) :** ne pas accorder l'écriture financière au médecin ; attendre l'encadrant. Ali (M5) est concerné.

## 9. Checklist avant PR
- [ ] `.\mvnw.cmd -B test` vert (nombre de tests mis à jour dans `docs/05`).
- [ ] Scénario refus générique rejoué par Sami.
- [ ] Aucun secret dans `application.properties` ; `application-local.properties` ignoré.
- [ ] `docs/02` et `docs/07` mis à jour avec le commit et la preuve.
- [ ] `git status` propre, branche poussée, PR avec 1 relecteur.
