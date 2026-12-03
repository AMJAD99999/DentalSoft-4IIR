# Analyse des écarts — ZIP fourni vs dossier de spécification du professeur

**Objet :** DentalSoft V1.0 — application de gestion de cabinet dentaire  
**Source analysée :** `DentalPro_IntelliJ_Pret_a_Executer.zip`  
**Référence :** *Dossier de spécification DentalSoft V1.0*, Pr. Omar El Midaoui, 26 octobre 2026  
**Date d'analyse :** 19 novembre 2026 (S2 du planning)

---

## 1. Synthèse

Le ZIP fourni est un **TP préparatoire** sain sur le plan technique : Java 17, Maven, JDBC, MySQL, injection de dépendances et couches bien identifiées. Il n'est toutefois **pas conforme en l'état** au dossier de spécification : il s'appelle `DentalPro`, utilise le package `ma.dentalPro`, propose une interface console, ne gère ni authentification, ni rôles, ni agenda, ni facturation, et son repository mémoire était non fonctionnel.

Le socle livré dans ce dossier corrige les écarts de **structure et de configuration** et pose les fondations Swing. Les écarts **fonctionnels** restent l'objet des sprints S1 à S3.

---

## 2. Points forts du ZIP initial

| Point | Appréciation |
|---|---|
| Java 17 + Maven + versions explicites dans `pom.xml` | Conforme BNF-06 et contraintes de réalisation |
| Couches `domain`, `repository`, `service`, `ui`, `config`, `shared` | Bonne base pour l'architecture en trois couches |
| `ApplicationContext` Spring Boot (injection par constructeur) | Assure le point `config` du guide ; écart assumé à valider (PV-13) |
| `JdbcConnectionFactory` et `application.properties` | Configuration JDBC externe (BNF-02) déjà présente |
| `PreparedStatement` et `RowMappers` | SQL encapsulé dans le DAO, mapping explicite |
| `RepositoryException` | Diagnostic séparé des détails JDBC |
| Jeu de données fictif | Conforme RG-13 |

---

## 3. Tableau des écarts et actions

| # | Exigence du guide | État dans le ZIP initial | Action réalisée dans le socle livré | Reste à faire | Responsable |
|---|---|---|---|---|---|
| E-01 | Identité **DentalSoft**, `groupId=ma.dentalSoft`, cabinet **YOU SMILE** | `DentalPro`, `ma.dentalPro` | Renommage complet du projet, des packages et de la classe principale | Mettre le logo dans `src/main/resources/media` | Amjad |
| E-02 | Interface graphique **Swing** | Console uniquement | `LoginView`, `MainFrame`, `PatientTableModel`, `SwingWorker` ajoutés | Généraliser à tous les écrans E-01…E-12 | Ali + Meryem |
| E-03 | Authentification, session, rôles (BF-01…06) | Absent | `AuthService`, `Session`, `Role`, comptes fictifs hachés | DAO SQL `utilisateur`/`role`, contrôle des droits dans les services | Amjad |
| E-04 | Mot de passe haché, jamais en clair (BNF-02) | Mot de passe MySQL vide en clair dans la config | `PasswordHasher` PBKDF2 + fichier local ignoré par Git | Hacher aussi les mots de passe des comptes SQL en base | Amjad |
| E-05 | Repository mémoire fonctionnel pour les essais | `findByNomLike` vide, données non persistées, update dangereux | Repository mémoire réécrit et testé | Ajouter un repository mémoire par agrégat | Meryem |
| E-06 | Modèle Patient détaillé (nom, prénom, naissance, sexe, coordonnées, assurance, archivage) | `id`, `nom`, `age` seulement | Modèle conservé tel quel pour ne pas casser le socle | Étendre `Patient`, `schema.sql`, `RowMappers`, écran E-04 | Omar |
| E-07 | Dossier médical unique créé dans la même transaction (RG-01) | Inexistant | Non impliqué | Service transactionnel + table `dossier_medical` | Omar |
| E-08 | Agende, RDV, indisponibilités, file d'attente (BF-15…19) | Inexistant | Non impliqué | Parcours complet S2 | Yassine |
| E-09 | Consultations, interventions, actes (BF-20…24) | Inexistant | Non impliqué | Parcours complet S2/S3 | Yassine + Ali |
| E-10 | Ordonnances, certificats, impression (BF-25…27, 35) | Inexistant | Non impliqué | Parcours S3 | Ali |
| E-11 | Facturation, paiements, caisse, `BigDecimal`/`DECIMAL` (BF-28…34, RG-08) | Inexistant | Non impliqué | Parcours S3 | Sami |
| E-12 | Tableau de bord et filtres paginés (BF-33, 36) | Inexistant | Non impliqué | Parcours S3/S4 | Meryem |
| E-13 | Lombok de manière raisonnée | Absent | Dépendance `provided` ajoutée dans `pom.xml` | L'utiliser seulement là où il améliore la lisibilité | Équipe |
| E-14 | Logs techniques sans données sensibles (BNF-07) | `System.out` divers | Messages utilisateurs génériques ajoutés | Introduire `java.util.logging` ou SLF4J simple | Meryem |
| E-15 | Reproductibilité : guide, script, scénario | README du TP présent | README réécrit + scénario de démonstration | Vérifier sur poste vierge en S4 | Meryem + Amjad |
| E-16 | Git/GitHub documenté (facultatif mais exigé par l'équipe) | Aucun | `CODEOWNERS`, templates, CI, guide dédiés | Créer le dépôt distant et protéger `main` | Amjad |

---

## 4. Risques identifiés

| Risque | Impact | Mitigation |
|---|---|---|
| S3 très chargé (facturation + documents + indicateurs) | Retard livrable L4 | Réserver d'abord le parcours facture/paiements ; arbitrer les US `S` avec le professeur dès la revue S2 |
| Confusion entre les trois couches logiques et trois tiers physiques | Erreur de vocabulaire à la soutenance | Voir `docs/01_Cahier_des_charges.md` §6 : deux tiers physiques seulement |
| Données médicales réelles saisies par erreur | Non-conformité pédagogique | Données fictives obligatoires (RG-13), contrôle en revue |
| Mot de passe MySQL commité | Fuite de secret | `application-local.properties` ignoré ; example sans valeur réelle |
| JDBC appelé sur l'EDT Swing | Interface bloquée (BNF-04) | Tous les appels longs passent par `SwingWorker` |
| Chacun travaille « dans son coin » | Intégration difficile | CODEOWNERS + PR obligatoire + relecteur tournant par sprint |

---

## 5. Décision importante

Le socle est **volontairement incomplet sur le plan fonctionnel** : il serait contre-productif d'écrire 36 besoins fonctionnels d'un coup sans revue. La démarche retenue est celle du guide : **S1 = socle + patient/dossier**, **S2 = agenda/clinique**, **S3 = facturation/pilotage**, **S4 = consolidation**. Chaque sprint doit produire une version commune qui compile et qui se démontre.
