# Cahier des charges — DentalSoft V1.0

**Application de gestion de cabinet dentaire — Cabinet client : YOU SMILE**  
**Module :** Java avancée — 4IIR, EMSI Rabat  
**Encadrement :** Pr. Omar El Midaoui (Product Owner, chef de projet pédagogique, examinateur)  
**Équipe :** Amjad Chraibi, Omar Mataoui, Yassine Taimi, Sami Zinbi, Ali Oakil, Meryem Yousfi  
**Version :** 1.0 — 19 novembre 2026  
**Statut :** proposé pour validation, conformément au dossier de spécification du 26 octobre 2026

---

## 1. Contexte et problématique

Le cabinet dentaire **YOU SMILE** doit retrouver rapidement l'information d'un patient, planifier ses rendez-vous, documenter ses consultations et suivre les montants facturés et encaissés. Aujourd'hui, ces opérations dispersées nuisent à la continuité du parcours de soin et à la fiabilité du suivi financier.

**Problématique :** comment réunir dans une seule application de bureau Java les parcours administratif, clinique et financier d'un cabinet dentaire simple, tout en maîtrisant les droits d'accès, l'intégrité des données et la reproductibilité de l'installation ?

**Réponse proposée :** DentalSoft V1.0, application Swing connectée à MySQL 8, organisée en trois couches logiques et fondée sur des DAO JDBC explicites.

---

## 2. Objectifs du projet

| Nature | Objectif |
|---|---|
| Général | Réaliser une application de gestion complète pour un cabinet dentaire unique. |
| Fonctionnel | Couvrir le parcours : compte → patient → dossier → rendez-vous → consultation → facture → paiement → indicateurs. |
| Sécurité | Appliquer une authentification, des rôles et un contrôle des droits **dans les services**, pas seulement dans les menus. |
| Qualité | Garantir l'intégrité des données par des contraintes SQL, des transactions et des validations métier. |
| Pédagogique | Démontrer la maîtrise de Java 17, Swing, JDBC, Maven, Git/GitHub et de l'ingénierie des exigences. |
| Reproductibilité | Permettre à un membre non auteur d'un module — ou au professeur — d'installer et de rejouer le scénario de référence sans modifier le code. |

---

## 3. Périmètre et priorités

### 3.1 Niveau M — noyau prioritaire (à livrer)

Authentification et session ; gestion des comptes et des rôles ; patients et dossier médical ; rendez-vous ; consultations et interventions ; factures, paiements et situation financière ; filtres, indicateurs minimaux et recherche.

### 3.2 Niveau S — compléments à arbitrer

Antécédents détaillés, indisponibilités du médecin, file d'attente, ordonnances et certificats avec impression, statistiques et tableau de bord, profil, administration simple.

> Les niveaux M et S sont des **propositions de priorité**, pas des suppressions. Tout report est validé explicitement avec l'enseignant (voir `08_Decisions_a_valider_PV.md`).

### 3.3 Hors périmètre V1.0

Recommandation médicale automatique, moteur de paie, espace patient autonome, gestion des stocks, multi-cabinets, odontogramme interactif, SMS/emails automatisés, paiement en ligne, module d'IA. Aucune donnée réelle de patient n'est autorisée (RG-13). Le dossier ne revendique aucune conformité réglementaire officielle.

---

## 4. Acteurs

| Acteur | Responsabilité dans l'application |
|---|---|
| **Administrateur** | Gère les comptes, l'état actif, les rôles et les paramètres du cabinet. Il ne consulte ni ne modifie les données cliniques sauf droit explicite. |
| **Secrétaire** | Accueil, fiches administratives, rendez-vous, caisse et facturation autorisée. |
| **Médecin** | Informations cliniques, consultations, actes, documents médicaux. Hérite des droits administratifs de la secrétaire (RG-02) et consulte la situation financière. |
| **Patient** | Bénéficiaire des soins ; **pas de compte applicatif** en V1.0. |

---

## 5. Droits proposés et contrôles (extrait de la matrice)

Légende : **[G]** gérer — **[C]** consulter — **[N]** aucun accès. Les droits sont contrôlés côté service.

| Module | Action | Admin | Secrétaire | Médecin |
|---|---|---|---|---|
| Authentification | Connexion / déconnexion | G | G | G |
| Comptes | Créer, modifier, activer, attribuer un rôle | G | N | N |
| Patients | Créer / modifier / archiver une fiche | N | G | G |
| Dossier médical | Créer / consulter / modifier les antécédents | N | N | G |
| Agenda | Consulter, créer, déplacer, annuler un RDV | N | G | G |
| Agenda | Déclarer une indisponibilité | N | N | G |
| Consultations | Créer, modifier, clôturer | N | N | G |
| Actes / ordonnances / certificats | Gérer | N | N | G |
| Facturation | Créer, valider, enregistrer un paiement | N | G | N |
| Facturation | Consulter une facture / le reste à payer | N | G | C |
| Situation financière | Consulter l'historique | N | G | C |
| Cabinet | Saisir une charge ; consulter revenus/charges/solde | N | N | G / C |
| Tableau de bord | RDV du jour, patients reçus, recettes, statistiques | N | G | G |
| Référentiels | Actes, tarifs, médicaments | N | N | G |

**Règle de projection :** la vue secrétaire d'un dossier ne contient que les champs administratifs et financiers autorisés. Masquer un champ dans l'interface ne suffit pas : les DTO et les requêtes de lecture doivent limiter les données retournées.

---

## 6. Besoins fonctionnels et critères d'acceptation

Chaque besoin BF est associé à un critère CA de même numéro, à une user story US et à un scénario de test (voir matrice de traçabilité).

| Code | Module | Comportement attendu — Critère d'acceptation |
|---|---|---|
| BF-01 | Authentification | Un compte actif ouvre une session ; un mot de passe incorrect est refusé sans révéler lequel est en cause. |
| BF-02 | Authentification | La déconnexion invalide la session ; les écrans protégés exigent une nouvelle authentification. |
| BF-03 | Profil | Modifier ses coordonnées sans changer son login ni ses rôles ; la modification persiste. |
| BF-04 | Comptes | Créer un compte avec login unique ; un doublon est refusé. |
| BF-05 | Comptes | Activer/désactiver ; un compte désactivé ne se connecte plus ; le dernier admin actif ne peut pas être désactivé. |
| BF-06 | Rôles | Attribuer/retirer plusieurs rôles ; les droits effectifs suivent les rôles à la prochaine vérification. |
| BF-07 | Paramètres | Paramètres d'un cabinet unique persistants après redémarrage. |
| BF-08 | Patients | Créer une fiche avec champs obligatoires contrôlés et identifiant unique. |
| BF-09 | Patients | Rechercher par nom, téléphone ou identifiant sans exposer d'observations cliniques à la secrétaire. |
| BF-10 | Patients | Modifier et archiver/désarchiver sans suppression physique ; un patient archivé ne reçoit plus de RDV. |
| BF-11 | Dossier médical | Un patient possède exactement un dossier, créé dans la même transaction ; un second dossier est refusé. |
| BF-12 | Dossier médical | Le médecin retrouve consultations et RDV ; la secrétaire n'accède pas aux observations cliniques. |
| BF-13 | Antécédents | Associer un antécédent avec risque et commentaire propres au dossier ; deux dossiers peuvent avoir des commentaires distincts. |
| BF-14 | Consultations | Ajouter/modifier une observation liée au bon dossier et à la bonne consultation ; inaccessible à la secrétaire. |
| BF-15 | Agenda | Consulter l'agenda par médecin et période. |
| BF-16 | Agenda | Une indisponibilité bloque la création sur la période et signale les RDV à déplacer. |
| BF-17 | Rendez-vous | Planifier avec patient, médecin, début et fin. |
| BF-18 | Rendez-vous | Modifier/déplacer/annuler ; deux RDV actifs d'un même médecin ne se chevauchent pas, même en concurrence. |
| BF-19 | File d'attente | ARRIVE → EN_COURS retire le patient de la file ; ordre selon l'heure d'arrivée. |
| BF-20 | Consultations | Créer une consultation liée au dossier et au plus à un RDV. |
| BF-21 | Consultations | Modifier puis clôturer ; une consultation clôturée n'est plus modifiable comme en cours. |
| BF-22 | Référentiel actes | Acte avec libellé et tarif positif ; modifier le tarif catalogue ne change pas les interventions passées. |
| BF-23 | Interventions | Quantité > 0, prix appliqué conservé ; refus d'une quantité nulle ou négative. |
| BF-24 | Interventions | Dent/zone conservée avec l'intervention ; un acte global n'impose pas de dent. |
| BF-25 | Médicaments | Seul un médicament actif peut être ajouté à une nouvelle ordonnance. |
| BF-26 | Ordonnances | Au moins une ligne valide pour valider ; seules les données validées par le médecin figurent sur le document. |
| BF-27 | Certificats | `dateFin >= dateDebut` ; le document reprend patient, médecin, période et motif. |
| BF-28 | Facturation | Facture numérotée issue d'une consultation validée ; 400,00 + 450,00 MAD → 850,00 MAD sans ressaisie. |
| BF-29 | Facturation | Valider fige le total et les prix, même si le tarif catalogue change ensuite. |
| BF-30 | Paiements | 300 + 550 MAD soldent une facture de 850 ; tout paiement supplémentaire est refusé ; référence unique. |
| BF-31 | Situation financière | Après paiement de 300 sur 850, le reste affiche 550 après rechargement. |
| BF-32 | Cabinet / charges | Une charge de 200 MAD diminue le solde de trésorerie sans modifier les factures. |
| BF-33 | Tableau de bord | RDV du jour, patients reçus, consultations et indicateurs filtrés par période, calculés depuis la base. |
| BF-34 | Pilotage | Recettes = paiements de la période ; charges = dépenses ; solde = recettes − charges, recalculé après opération. |
| BF-35 | Impressions | Factures, ordonnances, certificats et reçus reprennent le bon enregistrement ; réimprimer ne crée rien. |
| BF-36 | Filtres | Filtrer et paginer avec ordre déterministe ; total cohérent avec le filtre, pas de duplication entre pages. |

---

## 7. Besoins non fonctionnels et contraintes

| ID | Exigence | Vérification attendue |
|---|---|---|
| BNF-01 | Sécurité : authentification avant toute opération protégée ; droits contrôlés dans les services ; message de connexion générique. | Une session secrétaire tentant une action clinique est refusée **sans écriture**. |
| BNF-02 | Secrets : mot de passe haché ; configuration JDBC externe ; données fictives uniquement. | Aucun mot de passe en clair dans la base, les logs ou le dépôt. |
| BNF-03 | Intégrité : clés étrangères, contraintes de domaine, transactions sur opérations composées. | Simuler une erreur lors de la création du dossier : aucun patient partiel ne subsiste. |
| BNF-04 | Ergonomie Swing : champs obligatoires visibles, messages près des champs, `SwingWorker` pour les appels longs. | Pendant un appel JDBC lent, la fenêtre reste déplaçable et l'action peut être réessayée. |
| BNF-05 | Performance cible à valider : recherche < 2 s sur 1 000 patients ; tableau de bord < 3 s sur 10 000 factures. | Trois mesures, jeu d'essai, poste et index conservés. |
| BNF-06 | Maintenabilité : packages par responsabilité, SQL uniquement dans les DAO, services indépendants de Swing, dépendances Maven explicites. | Changer d'implémentation de repository sans toucher au reste. |
| BNF-07 | Diagnostic : messages clairs, logs techniques séparés, aucune information sensible à l'écran ni dans les logs. | Si MySQL s'arrête : message compréhensible, bouton Réessayer, aucune donnée incomplète enregistrée. |
| BNF-08 | Reproductibilité : versions documentées, `pom.xml`, config d'exemple, scripts SQL, données fictives, README, scénario de démonstration. | Installation sur environnement propre et scénario rejoué sans modifier le code. |

### Contraintes de réalisation

- Java 17+, Maven, Swing, JDBC, MySQL 8.0+, Lombok de façon raisonnée.
- **Interdits :** Spring, Spring Boot, Hibernate, tout framework applicatif ou ORM.
- SQL uniquement dans les DAO ; mapping explicite des `ResultSet`.
- Git/GitHub et Docker sont facultatifs dans le guide, mais **rendus obligatoires par notre équipe** pour la collaboration (voir guide dédié).

---

## 8. Règles métier

| Code | Règle |
|---|---|
| RG-01 | Dossier unique créé dans la même transaction que la fiche patient. |
| RG-02 | Médecin généralise Secrétaire : droits administratifs hérités, droits cliniques réservés au médecin. |
| RG-03 | Tout cas protégé inclut « S'authentifier » ; une session déconnectée ne peut plus invoquer de service. |
| RG-04 | Archivage remplace la suppression physique du patient et conserve l'historique. |
| RG-05 | RDV : patient, médecin actif, fin strictement postérieure au début, aucun chevauchement actif. |
| RG-06 | Consultation liée à un RDV ; un RDV ne produit pas deux consultations. |
| RG-07 | Intervention = acte + quantité + prix appliqué + dent/zone si nécessaire. |
| RG-08 | Montants en `BigDecimal` côté Java et `DECIMAL(12,2)` côté MySQL ; totaux jamais saisis librement. |
| RG-09 | Une consultation validée produit au plus une facture ; une facture validée fige son total. |
| RG-10 | Paiement positif ≤ reste à payer ; référence unique anti-double-encaissement. |
| RG-11 | Ordonnance émise contient au moins une prescription ; certificat avec `dateFin >= dateDebut`. |
| RG-12 | Recettes = paiements ; charges = dépenses ; solde = recettes − charges. |
| RG-13 | Données fictives uniquement ; recommandation médicale, stock, paie et espace patient hors périmètre. |

---

## 9. Architecture logicielle

### 9.1 Couches logiques

| Couche | Responsabilité |
|---|---|
| **Présentation (`ui`)** | Vues Swing, contrôleurs d'écran, `SwingWorker`, modèles d'affichage. Aucun SQL, aucune règle financière. |
| **Métier (`service`, `domain`, `dto`)** | Services de cas d'utilisation, session et autorisation, validations, transactions, objets du domaine et projections. |
| **Accès aux données (`repository`)** | DAO JDBC, requêtes SQL, mapping manuel des `ResultSet`, gestion des transactions. |

> Cette architecture est **logique en trois couches**. Le déploiement courant comporte **deux tiers physiques** : le poste client Swing et le serveur MySQL. Il n'existe pas de serveur métier indépendant : on ne parle donc pas de « trois tiers physiques ».

### 9.2 Organisation Maven

```text
ma.dentalsoft
├── DentalSoftApplication.java
├── config/       AppConfig, ApplicationContext, JdbcConnectionFactory
├── domain/       Patient, Utilisateur, Role, Session, enums et règles simples
├── dto/          Commandes de saisie et projections de lecture
├── repository/   api, jdbc, mySql, memoryDataBase
├── service/      api, impl
├── shared/       exceptions, validation commune, PasswordHasher
└── ui/           controller, view, model
```

### 9.3 Règles Swing

- Création et mise à jour des composants sur l'**EDT**.
- Appels JDBC, recherches et calculs longs dans `SwingWorker` ; `done()` publie le résultat sur l'EDT.
- Bouton désactivé pendant l'opération, réactivé dans tous les chemins de sortie.

---

## 10. Modèle relationnel (synthèse)

Tables prévues : `cabinet`, `utilisateur`, `role`, `utilisateur_role`, `patient`, `dossier_medical`, `antecedent`, `dossier_antecedent`, `rdv`, `indisponibilite`, `consultation`, `acte`, `intervention`, `medicament`, `ordonnance`, `prescription`, `certificat`, `facture`, `paiement`, `charge`.

Conventions : InnoDB, `utf8mb4`, identifiants `BIGINT`, montants `DECIMAL(12,2)`, dates `DATETIME`/`DATE`. Suppressions physiques interdites pour patient, consultation, facture et paiement : archivage ou annulation conservent l'historique.

Contraintes notables : `utilisateur.login` unique ; `dossier_medical.patient_id` unique ; `consultation.rdv_id` unique si renseigné ; `facture.numero` et `facture.consultation_id` uniques ; `paiement.reference` unique ; `CHECK (fin > debut)` sur RDV et indisponibilités ; `CHECK (date_fin >= date_debut)` sur certificat.

---

## 11. Interfaces (maquettes de référence)

| ID | Écran | Contenu essentiel |
|---|---|---|
| E-01 | Tableau de bord | Recettes, dépenses, compteurs, file d'attente, RDV du jour ; données calculées, jamais codées en dur. |
| E-02 | Profil personnel | Coordonnées en lecture seule puis modification ; login et rôles non éditables. |
| E-03 | Caisse | Factures, filtres/pagination, solde = recettes − charges, impression sans nouvel encaissement. |
| E-04 | Patients | Liste et formulaire ; création du dossier à la sauvegarde ; **Archiver** au lieu de Supprimer. |
| E-05 | Dossier et consultations | Consultations distinctes des interventions ; dent facultative pour acte global. |
| E-06 | Situation financière | Consultation validée → calcul facture ; total/payé/reste en lecture seule ; historique des paiements. |
| E-07 | Connexion | Login, mot de passe masqué, message générique, compte actif contrôlé. |
| E-08 | Agenda et RDV | Médecin, période, créneaux, planifier/déplacer/annuler/arrivée. |
| E-09 | Antécédents | Catalogue, commentaire, risque, état actif ; médecin uniquement. |
| E-10 | Ordonnances | Lignes médicament/quantité/fréquence/durée ; brouillon, émission, impression. |
| E-11 | Certificats | Début, fin, motif, durée calculée ; émission et impression. |
| E-12 | Charges et paramètres | Deux formulaires distincts ; pas d'objet métier partagé. |

Charte proposée : violet `#673AB7`, bleu clair `#03A9F4`, vert `#2E8B72`, rouge `#C62828`, fond `#FFFFFF`, texte `#1F2937`, police `SansSerif` 13–14 px. Une icône possède toujours un texte ou une infobulle ; la couleur seule ne signale pas un état.

---

## 12. Planning prévisionnel

| Sprint | Période | Objectif | Livrable |
|---|---|---|---|
| S0 | 26 oct. – 1 nov. | Cadrage, PV, modèles, maquettes, US | L1 : dossier de spécification, backlog, décisions |
| S1 | 2 – 15 nov. | Session, patient, dossier, recherche, profil | L2 : création patient + dossier persistants, démonstration des droits |
| S2 | 16 – 29 nov. | Agenda, RDV, présence, antécédents, consultations, interventions | L3 : patient ↔ RDV ↔ consultation, créneau concurrent refusé |
| S3 | 30 nov. – 13 déc. | Documents, facture, paiements, charges, indicateurs | L4 : parcours facturation + deux paiements, chiffres vérifiés |
| S4 | 14 – 20 déc. | Corrections, intégration, essais, documentation | L5 : version candidate, bilan des tests, guide vérifié |
| Clôture | 21 – 27 déc. | Gel, corrections bloquantes, restitution | Dépôt final : sources, scripts, dossier, support, vidéo, preuves |

> Nous sommes en **S2** au moment de la rédaction de ce socle. Les éléments non encore réalisés doivent être annoncés comme tels.

---

## 13. Livrables attendus

1. Sources et dépendances déclarées (`pom.xml`).
2. Scripts MySQL (`schema.sql`, `seed.sql`) et données fictives.
3. Guide de construction et de lancement (`README.md`).
4. Dossier de spécification actualisé + bilan.
5. Support de présentation et vidéo de simulation avec vérification des données.
6. Tableau des contributions et des limites.
7. Lien GitHub et éventuelle image Docker (compléments).

---

## 14. Critères d'acceptation globaux

Une fonctionnalité est acceptée lorsque : les CA concernés sont vérifiés ; elle appartient à la version commune ; le parcours traverse vue, service et DAO ; les droits et cas d'erreur sont vérifiés ; un autre membre a relu et rejoué le scénario ; une preuve (version identifiée, scénario, résultat, auteur) est conservée.

---

## 15. Glossaire

**DAO** : objet d'accès aux données. **DTO** : objet de transport sans logique. **EDT** : *Event Dispatch Thread*, thread Swing de l'interface. **EDF** : écart. **IoC** : inversion de contrôle. **M/CD** : modèle conceptuel de données. **MLD** : modèle logique de données. **US** : user story. **BF/BNF/RG** : besoin fonctionnel / non fonctionnel / règle de gestion.

---

## 16. Références

1. Pr. Omar El Midaoui, *Dossier de spécification du projet DentalSoft V1.0*, EMSI Rabat, 26 octobre 2026.
2. Oracle, *Java SE 17 Documentation — Swing, JDBC, Reflection*, 2026.
3. Oracle, *MySQL Connector/J 8.4 — Developer Guide*, 2026.
4. Apache Maven, *Maven Central — pom reference*, 2026.
5. GitHub, *Docs — About pull requests, CODEOWNERS and protected branches*, 2026.
