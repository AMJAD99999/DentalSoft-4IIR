# Rapport final de projet — DentalSoft V1.0

**Application de gestion de cabinet dentaire — YOU SMILE**  
Module Java avancée — 4IIR, EMSI Rabat  
Encadrement : Pr. Omar El Midaoui  

**Équipe :**
- Amjad CHRAIBI — Administration, session, droits, intégration
- Omar MATAOUI — Patients, dossier médical, modèle de données
- Yassine TAIMI — Agenda, rendez-vous, consultations, interventions
- Sami ZINBI — Facturation, paiements, caisse
- Ali OAKIL — Référentiels, documents cliniques, interface Swing
- Meryem YOUSFI — Pilotage, tests, documentation, reproductibilité

**Version du rapport :** 0.1 — socle livré le 19 novembre 2026  
**Date de soutenance :** `[À compléter selon le créneau confirmé]`

> Ce document est un **rapport prêt à être complété**. Les parties analysées à partir du dossier de spécification et du ZIP fourni sont rédigées. Les résultats d'exécution, les mesures et les bilans individuels doivent être renseignés par l'équipe aux jalons S2, S3 et S4. Ne pas annoncer comme terminé ce qui ne l'est pas.

---

## Résumé

DentalSoft V1.0 est une application de bureau développée en Java 17 pour la gestion d'un cabinet dentaire unique. Elle couvre trois parcours : administratif (comptes, rôles, patients), clinique (dossier médical, agenda, consultations, documents) et financier (facturation, paiements, charges, indicateurs). L'application repose sur une architecture logique en trois couches, une interface Swing, un accès JDBC à MySQL 8 et un contrôle des droits situé dans les services métier.

Le travail réalisé à ce jour a consisté à aligner le TP préparatoire `DentalPro` sur le dossier de spécification du professeur : renommage du projet, mise en place d'un conteneur IoC configurable, ajout d'un mode d'exécution sans base pour les tests, création d'un squelette Swing avec `SwingWorker`, hachage PBKDF2 des mots de passe fictifs et rédaction complète des livrables académiques. Les parcours cliniques et financiers restent à implémenter selon le planning S2–S3.

**Mots-clés :** Java 17, Swing, JDBC, MySQL, Maven, IoC, architecture en couches, Git/GitHub, ingénierie des exigences.

---

## Liste des sigles et acronymes

| Sigle | Signification |
|---|---|
| BF / BNF | Besoin fonctionnel / besoin non fonctionnel |
| CA | Critère d'acceptation |
| RG | Règle de gestion |
| US | User story |
| DAO | Data Access Object |
| DTO | Data Transfer Object |
| EDT | Event Dispatch Thread (Swing) |
| IoC | Inversion of Control |
| MLD / MCD | Modèle logique / conceptuel de données |
| PV | Procès-verbal de décision |

---

## Introduction

Le cabinet YOU SMILE doit assurer le suivi des patients et de leurs dossiers médicaux, la planification des rendez-vous, la documentation des consultations et le suivi financier. Le projet DentalSoft répond à ce besoin par une application graphique réunissant ces opérations dans un seul outil.

Le présent rapport retrace le cadrage, la conception, la réalisation, l'organisation et la vérification du projet. Il s'appuie sur le dossier de spécification V1.0 du 26 octobre 2026 et sur le socle de code livré à l'équipe.

---

## Chapitre 1 — Cadrage du projet

### 1.1 Problématique

Les informations du cabinet sont aujourd'hui dispersées : le secrétariat gère les fiches et les rendez-vous, le médecin les observations cliniques, et la caisse les encaissements. Cette dispersion entraîne des doubles saisies, des difficultés de recherche et un risque d'incohérence entre les chiffres affichés et les données enregistrées.

### 1.2 Objectifs

Les objectifs sont développés dans `docs/01_Cahier_des_charges.md` §2. En résumé : unifier le parcours de soin, maîtriser les droits, garantir l'intégrité des données et produire un livrable reproductible.

### 1.3 Périmètre

Noyau prioritaire (M) : authentification, patients et dossier, agenda, consultations, facturation, paiements, indicateurs minimaux. Compléments (S) : antécédents détaillés, indisponibilités, file d'attente, documents imprimés, tableau de bord complet. Hors périmètre : IA, espace patient, stocks, paie, multi-cabinets, paiement en ligne.

### 1.4 Hypothèses et décisions

Les douze points à valider sont consignés dans `docs/08_Decisions_a_valider_PV.md`. `[À compléter : décisions effectivement prises et date de validation]`.

---

## Chapitre 2 — Choix techniques et état de l'art

### 2.1 Technologies retenues

| Technologie | Version | Justification |
|---|---|---|
| Java | 17 | Compatibilité JDK 17+, `switch` expression, `record`, `var` |
| Swing | JDK standard | Interface de bureau exigée, sans dépendance externe |
| Maven | 3.9.16 via Maven Wrapper | Gestion explicite des dépendances ; wrapper fourni (`mvnw`, `mvnw.cmd`) pour garantir la même version sur tous les postes et la CI, sans installation locale |
| MySQL | 8.0+ | SGBD relationnel exigé, contraintes `CHECK`, InnoDB |
| MySQL Connector/J | 8.4.0 | Pilote JDBC officiel |
| JUnit | 4.13.2 | Tests unitaires simples et stables |
| Lombok | 1.18.36 (`provided`) | Réduction du code répétitif, sans masquer le domaine |
| Git / GitHub | — | Collaboration, revue, traçabilité des versions |

Spring, Spring Boot, Hibernate et tout ORM sont exclus par le cahier des charges.

### 2.2 Pourquoi une architecture en couches

La séparation Présentation / Métier / Données permet de changer l'implémentation de persistance sans modifier les vues, et de tester le service sans interface graphique. Le SQL reste confiné aux DAO ; les services ne connaissent pas Swing. Il s'agit de **trois couches logiques**, déployées sur **deux tiers physiques** : le poste client et le serveur MySQL.

### 2.3 Inversion de contrôle

`ApplicationContext` lit la configuration, charge les classes par `Class.forName` et les instancie par réflexion avec injection par constructeur. Le mode `memory` permet de remplacer le DAO MySQL par un DAO en mémoire sans changer le service ni l'interface.

---

## Chapitre 3 — Analyse et conception

### 3.1 Acteurs et droits

Administrateur, secrétaire, médecin ; le patient n'a pas de compte en V1.0. La matrice complète est dans le cahier des charges §5. La règle RG-02 (médecin hérite des droits de la secrétaire) est déjà appliquée dans le jeu de comptes fictif.

### 3.2 Besoins fonctionnels

36 besoins BF-01 à BF-36, chacun associé à un critère CA. La matrice de traçabilité (`docs/07_Matrice_tracabilite.md`) relie chaque besoin à une US, un écran, des tables et un scénario de test.

### 3.3 Modèle de données

Vingt tables sont prévues, de `cabinet` à `charge`. Les montants utilisent `DECIMAL(12,2)` et `BigDecimal` (RG-08). Les suppressions physiques de patients, consultations, factures et paiements sont interdites.

### 3.4 Interface

Douze écrans E-01 à E-12 sont spécifiés. Le socle livré réalise E-07 (connexion) et un premier état de E-01 avec la liste patients. `[À compléter : captures des écrans réalisés en S2/S3]`.

---

## Chapitre 4 — Réalisation

### 4.1 Structure du projet

La structure Maven est décrite dans `README.md` §4. Les packages suivent strictement les responsabilités du guide.

### 4.2 Socle livré au 19 novembre 2026

| Élément | Fichier / classe | État |
|---|---|---|
| Configuration externe + surcharge locale | `config/AppConfig` | Réalisé |
| Conteneur IoC paresseux et thread-safe | `config/ApplicationContext` | Réalisé |
| Fabrique de connexion JDBC | `config/JdbcConnectionFactory` | Réalisé |
| DAO MySQL et mapping explicite | `repository/mySql`, `repository/jdbc` | Réalisé |
| Repository mémoire corrigé | `repository/memoryDataBase` | Réalisé |
| Authentification fictive hachée | `AuthService`, `PasswordHasher`, `UserRepoImpl` | Réalisé |
| Interface Swing et SwingWorker | `ui/view`, `ui/model`, `DentalSoftApplication` | Réalisé (socle) |
| Tests sans base | `src/test` | 46 tests verts (au 03/12/2026) |
| CI et revue GitHub | `.github/` | Réalisé |

### 4.3 Avancement par parcours

| Parcours | Responsable | S1 | S2 | S3 | S4 |
|---|---|---|---|---|---|
| Administration / droits | Amjad | `[À compléter]` | | | |
| Patients / dossier | Omar | `[À compléter]` | | | |
| Agenda / consultations | Yassine | — | `[À compléter]` | | |
| Facturation / caisse | Sami | — | — | `[À compléter]` | |
| Documents / UI | Ali | `[À compléter]` | `[À compléter]` | `[À compléter]` | |
| Pilotage / qualité | Meryem | `[À compléter]` | `[À compléter]` | `[À compléter]` | `[À compléter]` |

---

## Chapitre 5 — Organisation et suivi du projet

### 5.1 Répartition des rôles

Chaque membre possède un parcours complet avec vue, service, DAO et vérification. La répartition détaillée est dans `docs/02_Repartition_des_roles.md`. Les responsabilités de coordinateur, intégrateur et relecteur tournent à chaque sprint.

### 5.2 Outils et preuves

GitHub Issues + Projects, branches courtes, PR avec au moins une revue, CI Maven, tags par jalon. Deux points hebdomadaires, revue et rétrospective en fin de sprint.

### 5.3 Contributions individuelles

| Membre | Contribution démontrée | Preuve | Relecteur | Difficulté résolue |
|---|---|---|---|---|
| Amjad Chraibi | Socle IoC, configuration, GitHub | `[À compléter]` | | |
| Omar Mataoui | Modèle patient, SQL, transaction | `[À compléter]` | | |
| Yassine Taimi | Agenda et consultations | `[À compléter]` | | |
| Sami Zinbi | Facture et paiements | `[À compléter]` | | |
| Ali Oakil | Documents et composants Swing | `[À compléter]` | | |
| Meryem Yousfi | Tests, tableau de bord, doc | `[À compléter]` | | |

---

## Chapitre 6 — Tests et résultats

### 6.1 Stratégie

Quatre niveaux : unitaires, intégration DAO, fonctionnels, non fonctionnels. Vingt scénarios SC-01 à SC-20 sont définis dans `docs/05_Strategie_Tests_et_Acceptation.md`.

### 6.2 Résultats des tests automatisés

| Élément | Valeur au 19/11 | Valeur finale `[À compléter]` |
|---|---|---|
| Tests JUnit | 29 | |
| Tests verts | 29 | |
| Tests rouges | 0 | |
| Scénarios SC exécutés | 1 (SC-01 partiel via socle) | / 20 |
| Défauts bloquants | 0 | |

### 6.3 Mesures de performance

| Mesure | Jeu d'essai | 1 | 2 | 3 | Moyenne |
|---|---|---|---|---|---|
| Recherche patient (< 2 s) | 1 000 patients | | | | |
| Tableau de bord (< 3 s) | 10 000 factures | | | | |

Poste utilisé : `[À compléter]` — Index utilisés : `[À compléter]`.

### 6.4 Reproductibilité

Checklist BNF-08 dans `docs/05_Strategie_Tests_et_Acceptation.md` §7. Résultat de la vérification sur poste propre : `[À compléter]`.

---

## Chapitre 7 — Discussion

### 7.1 Difficultés rencontrées

À renseigner au fil des sprints, par exemple : surcharge de configuration UTF-8 sans BOM, contrôle de chevauchement en concurrence, stabilisation du total de facture, maintien de la fenêtre Swing responsive.

### 7.2 Décisions et écarts

Reporter les PV validés et les éventuels reports d'US `S` avec l'accord de l'enseignant.

### 7.3 Limites connues

Le socle ne livre pas encore les parcours cliniques et financiers. Le modèle Patient est simplifié. L'authentification utilise des comptes fictifs en mémoire. Ces limites sont assumées et planifiées, pas masquées.

---

## Conclusion et perspectives

Le socle DentalSoft fournit une base technique saine et conforme aux contraintes du module : Java 17, Maven, Swing, JDBC, MySQL, architecture en couches, sécurité des secrets et traçabilité des exigences. La suite du projet consiste à implémenter les parcours S2 et S3, puis à consolider la version candidate en S4. Une évolution possible, hors périmètre V1.0, serait l'odontogramme interactif ou la gestion multi-cabinets.

---

## Bibliographie

1. Pr. Omar El Midaoui, *Dossier de spécification du projet DentalSoft V1.0*, EMSI Rabat, 26 octobre 2026.
2. Oracle, *Java SE 17 Documentation — Swing, JDBC, Reflection*, 2026.
3. Oracle, *MySQL 8.0 Reference Manual — Constraints, Transactions, DECIMAL*, 2026.
4. Oracle, *MySQL Connector/J 8.4 Developer Guide*, 2026.
5. Apache Maven, *POM Reference*, 2026.
6. GitHub, *Documentation — Protected branches, CODEOWNERS, Actions*, 2026.
7. Gamma E., Helm R., Johnson R., Vlissides J., *Design Patterns: Elements of Reusable Object-Oriented Software*, Addison-Wesley, 1994.

---

## Annexes

- Annexe A — Cahier des charges : `docs/01_Cahier_des_charges.md`
- Annexe B — Répartition des rôles : `docs/02_Repartition_des_roles.md`
- Annexe C — Backlog et issues : `docs/03_Backlog_Sprints_Issues.md`
- Annexe D — Guide Git/GitHub : `docs/04_Guide_IntelliJ_GitHub.md`
- Annexe E — Stratégie de tests : `docs/05_Strategie_Tests_et_Acceptation.md`
- Annexe F — Matrice de traçabilité : `docs/07_Matrice_tracabilite.md`
- Annexe G — Décisions à valider : `docs/08_Decisions_a_valider_PV.md`
- Annexe H — Scénario de démonstration : `docs/09_Scenario_demonstration.md`
- Annexe I — Analyse des écarts : `docs/00_Analyse_ecarts_guide_professeur.md`
