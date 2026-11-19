# Répartition des rôles et responsabilités — Équipe DentalSoft

**Principe du professeur :** chaque membre réalise un parcours complet avec **vue + service + DAO + vérification**, puis relit un autre module. M5 et M6 ne sont pas limités au rapport ou au PowerPoint : ils ont une contribution métier démontrable.

---

## 1. Carte d'équipe

| # | Membre | Parcours principal | Responsabilité technique | Zones de code (CODEOWNERS) |
|---|---|---|---|---|
| M1 | **Amjad Chraibi** | Administration, session et droits | Coordinateur S1, intégrateur S4, configuration Maven/IoC/GitHub, authentification | `pom.xml`, `.github/`, `config/`, `service/api/AuthService*`, `service/impl/AuthServiceImpl*`, `domain/Utilisateur*`, `domain/Role*`, `domain/Session*` |
| M2 | **Omar Mataoui** | Patients et dossier médical | Modèle de données, scripts SQL, transaction patient + dossier (RG-01) | `domain/Patient*`, `repository/api/PatientRepo*`, `repository/mySql/`, `src/main/resources/db/`, `service/impl/PatientServiceImpl*` |
| M3 | **Yassine Taimi** | Agenda, RDV et consultations | Règles de chevauchement, lifecycle consultation, interventions | `domain/Rdv*`, `domain/Consultation*`, `domain/Intervention*`, `repository/*/Rdv*`, `service/*/Rdv*`, `service/*/Consultation*` |
| M4 | **Sami Zinbi** | Facturation, paiements et caisse | `BigDecimal`, verrouillage du reste à payer, référence unique | `domain/Facture*`, `domain/Paiement*`, `domain/Charge*`, `repository/*/Facture*`, `service/*/Facturation*`, `service/*/Caisse*` |
| M5 | **Ali Oakil** | Référentiels, ordonnances, certificats, documents | Composants Swing réutilisables, impression sans effet de bord | `domain/Acte*`, `domain/Ordonnance*`, `domain/Certificat*`, `repository/*/Referentiel*`, `ui/view/`, `ui/model/` |
| M6 | **Meryem Yousfi** | Indicateurs, charges, filtres, qualité | Tests, reproductibilité, documentation, revue des critères | `src/test/`, `domain/Dashboard*`, `service/*/Dashboard*`, `docs/`, `README.md`, `.github/workflows/` |

---

## 2. Fiches individuelles

### M1 — Amjad Chraibi — Administration & intégration

**Besoins :** BF-01 à BF-07, BNF-01, BNF-02.  
**Livrables :** dépôt GitHub créé et protégé ; `CODEOWNERS` ; CI verte ; `ApplicationContext` et `AppConfig` ; comptes fictifs hachés ; service d'authentification et contrôle des droits ; scénario « refus d'une action non autorisée ».  
**Preuve attendue :** connexion valide, refus générique d'un mauvais mot de passe, session déconnectée qui ne peut plus appeler un service, `./mvnw -B test` vert sur la PR.  
**Dépend de :** rien (il fournit la configuration commune).  
**Relecteurs possibles :** M2, M6.

### M2 — Omar Mataoui — Patients & dossier médical

**Besoins :** BF-08 à BF-13, RG-01, RG-04, RG-13.  
**Livrables :** `schema.sql` / `seed.sql` complets ; entité Patient étendue ; DAO et service de création atomique patient + dossier ; archivage sans suppression physique ; DTO secrétaire sans observations cliniques.  
**Preuve attendue :** simulation d'erreur sur le dossier → aucun patient partiel ; unicité du dossier vérifiée ; patient archivé non consultable pour de nouveaux RDV.  
**Dépend de :** M1 (configuration), M5 (composants Swing de formulaire).  
**Relecteurs possibles :** M1, M3.

### M3 — Yassine Taimi — Agenda, RDV & consultations

**Besoins :** BF-14 à BF-21, BF-23, BF-24, RG-05, RG-06, RG-07.  
**Livrables :** agenda par médecin/période ; indisponibilités ; création/déplacement/annulation de RDV avec contrôle de chevauchement ; file d'attente ARRIVE → EN_COURS ; consultations liées au dossier ; interventions avec prix appliqué et dent facultative.  
**Preuve attendue :** deux tentatives simultanées sur le même créneau → un seul RDV accepté ; le passage EN_COURS retire le patient de la file ; deux interventions persistées et total calculable.  
**Dépend de :** M2 (patient/dossier), M5 (actes et tarifs).  
**Relecteurs possibles :** M2, M4.

### M4 — Sami Zinbi — Facturation, paiements & caisse

**Besoins :** BF-28 à BF-32, BF-34, RG-08, RG-09, RG-10, RG-12.  
**Livrables :** génération de facture depuis consultation validée ; `BigDecimal` partout ; `DECIMAL(12,2)` en SQL ; validation figeant le total ; paiements avec référence unique et contrôle du reste ; calcul recettes/charges/solde.  
**Preuve attendue :** 400,00 + 450,00 → 850,00 MAD ; paiements 300 + 550 soldent ; un troisième paiement est refusé ; modification du tarif catalogue après validation ne change pas le total.  
**Dépend de :** M3 (consultation validée), M5 (impression du reçu).  
**Relecteurs possibles :** M3, M6.

### M5 — Ali Oakil — Référentiels, documents & UI Swing

**Besoins :** BF-22, BF-25, BF-26, BF-27, BF-35 ; appui à BNF-04.  
**Livrables :** catalogue des actes et médicaments ; ordonnances et certificats avec statuts brouillon/émis ; aperçu et impression sans création de données ; composants Swing communs (tables, formulaires, messages) ; respect de la charte `#673AB7`.  
**Preuve attendue :** ordonnance non valide sans ligne ; certificat avec fin < début refusé ; réimpression ne crée ni facture ni paiement ; fenêtre responsive pendant un appel lent.  
**Dépend de :** M2 (patient), M3 (consultation), M4 (facture).  
**Relecteurs possibles :** M6, M1.

### M6 — Meryem Yousfi — Pilotage, qualité & documentation

**Besoins :** BF-33, BF-36, BNF-03, BNF-05, BNF-07, BNF-08.  
**Livrables :** tableau de bord calculé ; filtres et pagination déterministes ; stratégie de tests JUnit ; scénario de démonstration ; cahier des charges et rapport final maintenus ; vérification sur environnement propre.  
**Preuve attendue :** trois mesures de performance conservées ; installation sur poste vierge réussie sans modifier le code ; matrice de traçabilité à jour ; aucun secret ni donnée sensible dans les logs.  
**Dépend de :** tous (elle consolide les livrables).  
**Relecteurs possibles :** M4, M1.

---

## 3. Responsabilités tournantes par sprint

| Sprint | Coordinateur | Intégrateur | Relecteur des critères |
|---|---|---|---|
| S1 | Amjad | Omar | Meryem |
| S2 | Omar | Yassine | Sami |
| S3 | Yassine | Sami | Ali |
| S4 | Meryem | Amjad | Omar |

Règles : le coordinateur anime la planification **sans être le seul développeur** ; l'intégrateur vérifie que la version commune compile et que les scripts sont partagés ; le relecteur contrôle les CA. **L'auteur d'une tâche ne valide jamais seul sa propre intégration.**

---

## 4. Rythme de réunion

| Moment | Organisation |
|---|---|
| Début de sprint | Planification 30–45 min : objectif, US, critères, responsable, relecteur, capacité. |
| Pendant le sprint | Deux points courts par semaine : réalisé / prochaine action / blocage. Un blocage est signalé dès son apparition. |
| Fin de sprint | Revue 15–20 min : démonstration intégrée, questions individuelles, écarts, décisions. |
| Après la revue | Rétrospective 15 min : une amélioration vérifiable retenue pour le sprint suivant. |

---

## 5. Définition commune du travail terminé (DoD)

- Les critères d'acceptation de l'US sont vérifiés.
- La fonctionnalité est dans la **version commune** (PR fusionnée, CI verte).
- Le parcours traverse vue, service et DAO prévus ; droits et cas d'erreur vérifiés.
- Un autre membre a relu et rejoué le scénario.
- Scripts SQL et documentation évoluent avec le code.
- La tâche possède une preuve : version identifiée, scénario, résultat, auteur ; les limites connues sont annoncées.

---

## 6. Tableau de contribution à tenir à jour

| Membre | US / tâche | Résultat | Preuve (commit, scénario) | Relecteur | Difficulté résolue |
|---|---|---|---|---|---|
| Amjad | US-01 / T01–T02 | IoC configurable + authentification + contrôle des droits centralisé (RG-02 dans `Session`) | `5abc549` + `.\mvnw.cmd -B test` : 18 tests verts + démarrage mode `memory` | Omar | RG-02 dupliquée dans les données fictives, déplacée dans le domaine |
| Omar | … | … | … | … | … |
| Yassine | … | … | … | … | … |
| Sami | … | … | … | … | … |
| Ali | … | … | … | … | … |
| Meryem | … | … | … | … | … |

> Les nombres de commits et les volumes de lignes **ne remplacent pas** cette vérification. À chaque revue, chaque membre explique une contribution, ses choix et son interaction avec un autre module.
