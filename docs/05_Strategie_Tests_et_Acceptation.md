# Stratégie de tests et d'acceptation — DentalSoft V1.0

## 1. Principes

Les tests servent à produire une **preuve** pour chaque critère d'acceptation. Ils sont répartis en quatre niveaux :

| Niveau | Objectif | Outil | Responsable |
|---|---|---|---|
| Unitaires | Règles simples, domaine, service, repository mémoire | JUnit 4 | Meryem + auteur du module |
| Intégration DAO | Requêtes SQL, contraintes, transactions | JUnit + MySQL de test | Auteur du module |
| Fonctionnels | Parcours vue → service → DAO, droits, cas d'erreur | Scénarios manuels + captures | Auteur + relecteur |
| Non fonctionnels | Performance, reproductibilité, diagnostic | Mesures, installation propre | Meryem |

---

## 2. Tests déjà fournis dans le socle

| Classe | Ce qu'elle vérifie |
|---|---|
| `AppTest` | Stockage des champs `Patient` et tri par nom. |
| `PatientMemoryRepoTest` | CRUD complet en mémoire sans MySQL (9 enregistrements fictifs). |
| `PatientServiceTest` | Tri par nom insensible à la casse ; création + récupération via le service. |
| `AuthServiceTest` | Connexion valide, message générique identique, compte inactif refusé, déconnexion (BF-01/02, BNF-01). |
| `AuthorizationServiceTest` | Session obligatoire, refus secrétaire sur action clinique, RG-02 médecin ⊇ secrétaire, admin ≠ médecin (BNF-01, RG-02/03). |
| `UserServiceTest` | Unicité du login (casse ignorée), mot de passe haché, dernier admin protégé, attribution des rôles, profil, refus sans session (BF-03 à BF-06, RG-03). |
| `SeedSqlTest` | Les trois hachages du `seed.sql` sont vérifiables avec `PasswordHasher` (BNF-02). |
| `AccountTableModelTest` | Modèle de tableau des comptes (headless) : colonnes, libellés d'état, aucune règle métier dans la vue. |
| `PasswordHasherTest` | Hachage PBKDF2 : bon mot de passe accepté, mauvais et hash malformé refusés. |

Exécution locale avec le **Maven Wrapper inclus** (aucun Maven installé requis) :

```powershell
# Windows
.\mvnw.cmd -B test
```

```bash
# Linux / macOS
./mvnw -B test
```

Le wrapper télécharge Maven 3.9.16 au premier appel, puis exécute les tests avec les dépendances déclarées dans `pom.xml`. La CI GitHub utilise la même commande.

Vérification manuelle de secours avec le JDK d'IntelliJ (sans Maven) :

```powershell
& "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.4\jbr\bin\java.exe" -cp "<deps>;out;out-test" org.junit.runner.JUnitCore ma.dentalsoft.AccountTableModelTest ma.dentalsoft.AppTest ma.dentalsoft.AuthServiceTest ma.dentalsoft.AuthorizationServiceTest ma.dentalsoft.PatientMemoryRepoTest ma.dentalsoft.PatientServiceTest ma.dentalsoft.SeedSqlTest ma.dentalsoft.UserServiceTest ma.dentalsoft.PasswordHasherTest
```

Résultat obtenu le 19 novembre 2026 : **29 tests verts** (`BUILD SUCCESS`).  
Au 3 décembre 2026, la suite compte **46 tests verts** après l'ajout des tests DTO/validation/connexion et changement de mot de passe.

---

## 3. Matrice des scénarios d'acceptation

| ID | Besoins | Scénario | Résultat attendu |
|---|---|---|---|
| SC-01 | BF-01, BNF-01 | Se connecter avec `medecin` / `med123`, puis avec un mauvais mot de passe. | Connexion réussie ; message générique « Identifiant ou mot de passe incorrect. » |
| SC-02 | BF-02, RG-03 | Se déconnecter puis tenter d'appeler un service protégé. | Appel refusé ; retour à l'écran E-07. |
| SC-03 | BNF-01 | Avec le compte `secretaire`, tenter de créer une consultation. | Refus **sans aucune écriture** en base. Message « Cette action nécessite le rôle médecin. » |
| SC-04 | BF-08, BF-11, RG-01 | Créer un patient valide, puis simuler une erreur lors de la création du dossier. | Patient et dossier créés ensemble ; en cas d'erreur, aucun patient partiel. |
| SC-05 | BF-09, BF-12 | Rechercher un patient avec le compte secrétaire puis avec le compte médecin. | Mêmes données administratives ; observations cliniques absentes pour la secrétaire. |
| SC-06 | BF-10, RG-04 | Archiver un patient, puis tenter de lui réserver un RDV. | Patient toujours consultable ; nouveau RDV refusé : « Ce patient est archivé. » |
| SC-07 | BF-17, BF-18, RG-05 | Deux sessions réservent le même créneau médecin. | Un seul RDV accepté ; message « Le créneau est déjà occupé pour ce médecin. » |
| SC-08 | BF-16 | Déclarer une indisponibilité couvrant un RDV existant. | Création bloquée sur la période ; RDV existant signalé à déplacer. |
| SC-09 | BF-19 | Faire passer un RDV de ARRIVE à EN_COURS. | Patient retiré de la file ; ordre conservé selon l'heure d'arrivée. |
| SC-10 | BF-20, BF-21, RG-06 | Créer une consultation depuis un RDV, puis la clôturer et tenter de la modifier. | Une seule consultation par RDV ; modification en cours interdite après clôture. |
| SC-11 | BF-23, BF-24, RG-07 | Ajouter deux interventions (400 et 450 MAD), une avec dent, une globale. | Prix appliqués conservés ; dent facultative pour l'acte global ; quantité > 0 exigée. |
| SC-12 | BF-28, BF-29, RG-08, RG-09 | Générer puis valider une facture ; modifier ensuite le tarif catalogue. | Total = 850,00 MAD ; total figé malgré la modification du catalogue. |
| SC-13 | BF-30, BF-31, RG-10 | Payer 300 puis 550, puis tenter un troisième paiement. | Reste = 550 après le 1er, 0 après le 2e ; 3e refusé : « Le montant dépasse le reste à payer actualisé. » |
| SC-14 | BF-26, BF-27, RG-11 | Valider une ordonnance vide ; créer un certificat avec fin < début. | Ordonnance refusée ; certificat refusé. |
| SC-15 | BF-32, BF-34, RG-12 | Saisir une charge de 200 MAD après un encaissement. | Solde = recettes − charges ; factures des patients inchangées. |
| SC-16 | BF-33, BF-36 | Filtrer les RDV sur une période, changer de page. | Résultats filtrés, ordre déterministe, total cohérent, aucune duplication. |
| SC-17 | BF-35 | Réimprimer une facture et un reçu. | Document identique ; aucune facture ni paiement supplémentaire. |
| SC-18 | BNF-07 | Arrêter MySQL pendant une recherche. | Message « La base est momentanément indisponible… », bouton Réessayer, aucune donnée incomplète. |
| SC-19 | BNF-04 | Lancer une recherche lente dans l'interface Swing. | Fenêtre déplaçable, bouton désactivé puis réactivé. |
| SC-20 | BNF-08 | Installer sur un poste vierge et rejouer `docs/09_Scenario_demonstration.md`. | Scénario réussi sans modification du code source. |

---

## 4. Tests de sécurité et de confidentialité

- Aucun mot de passe en clair dans `application.properties` committing : utiliser `application-local.properties` (ignoré).
- Vérifier dans les logs qu'aucun mot de passe, aucune observation clinique complète et aucun paramètre confidentiel n'apparaît.
- Vérifier que le message d'erreur de connexion est identique pour « login inconnu » et « mauvais mot de passe ».
- Utiliser exclusivement les comptes et patients fictifs du socle (RG-13).

---

## 5. Tests d'intégrité et transactions

Pour chaque opération composée, prévoir un test qui force l'échec de la seconde opération :

1. Patient + dossier (RG-01) : aucun patient orphelin.
2. Consultation + interventions : pas de consultation vide validée.
3. Facture + paiements : pas de paiement sans facture validée.
4. Annulation de facture : refus si un paiement existe.

Méthode conseillée : injecter un DAO qui lève `RepositoryException` sur la seconde écriture et vérifier le rollback.

---

## 6. Mesures de performance (BNF-05)

À réaliser trois fois et conserver dans le rapport :

| Mesure | Jeu d'essai | Cible |
|---|---|---|
| Recherche patient | 1 000 patients fictifs | < 2 s |
| Tableau de bord | 10 000 factures fictives | < 3 s |

Consigner : poste (CPU, RAM), version JDK/MySQL, index utilisés, durées brute/moyenne, requête `EXPLAIN`.

---

## 7. Reproductibilité (BNF-08)

Checklist à faire valider par un membre n'ayant pas écrit le module :

- [ ] JDK et Maven installés aux versions documentées.
- [ ] `./mvnw -B test` vert dès le clone (Windows : `.\mvnw.cmd -B test`).
- [ ] `application-local.properties.example` copié et adapté sans BOM.
- [ ] `schema.sql` et `seed.sql` exécutés sur une base vide.
- [ ] `DentalSoftApplication` lance la fenêtre de connexion.
- [ ] Le scénario de démonstration est rejoué intégralement.
- [ ] Aucune modification du code source n'a été nécessaire.

---

## 8. Rapport de test à produire en S4

| Indicateur | Valeur à renseigner |
|---|---|
| Nombre de tests automatisés | … |
| Tests verts / rouges | … |
| Scénarios d'acceptation exécutés | … / 20 |
| Défauts bloquants restants | … |
| Mesures de performance | … |
| Date et poste de vérification | … |
| Vérificateur (autre membre) | … |
