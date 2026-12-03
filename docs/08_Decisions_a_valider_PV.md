# Décisions à valider avec l'enseignant — Procès-verbaux (PV)

Ces points sont des **hypothèses pédagogiques**. Ils doivent être confirmés, modifiés ou écartés par le Pr. El Midaoui avant ou pendant le sprint indiqué. Aucune réponse n'est inventée ici.

| PV | Question | Proposition de l'équipe | À valider avant | Impact si refus |
|---|---|---|---|---|
| PV-01 | Le nom « DentalSoft » et le `groupId=ma.dentalsoft` sont-ils obligatoires pour notre groupe ? | Oui, alignement complet sur le guide. | S0 | Renommage du projet et des packages |
| PV-02 | Le socle console livré peut-il reste comme outil de diagnostic en plus de Swing ? | Oui, `ConsoleApp` reste un outil de diagnostic et n'est pas l'interface principale. | S1 | Suppression du mode console |
| PV-03 | Les comptes fictifs en mémoire sont-ils acceptés en S1 avant migration SQL ? | Oui, avec hachage PBKDF2 et migration prévue en S1. | S1 | Créer les tables `utilisateur`/`role` dès le départ |
| PV-04 | Valeurs autorisées pour `sexe` et format du téléphone ? | `M`, `F`, `AUTRE` ; téléphone texte libre contrôlé côté service. | S1 | Adapter contraintes et formulaire |
| PV-05 | Un même compte peut-il avoir plusieurs rôles ? | Oui ; droits effectifs = union des rôles. | S1 | Simplifier à un seul rôle |
| PV-06 | `facture.consultation_id` est-il unique en V1.0 ? | Oui : une consultation validée produit au plus une facture. | S3 | Autoriser plusieurs factures par consultation |
| PV-07 | Le médecin peut-il saisir une charge ? | Oui selon matrice du guide ; la secrétaire consulte sans modifier. | S3 | Retirer le droit au médecin |
| PV-08 | Mode de règlement accepté ? | `ESPECES`, `CARTE`, `CHEQUE`, `VIREMENT`, `AUTRE`. | S3 | Ajuster l'enum et la contrainte |
| PV-09 | Quels indicateurs sont réellement exigés en note ? | RDV du jour, patients reçus, recettes, charges, solde. | S3 | Réduire le tableau de bord |
| PV-10 |Pagination : taille de page retenue ? | 20 lignes par défaut, ordre par identifiant. | S4 | Changer la taille et requêtes `LIMIT` |
| PV-11 | Le logo YOU SMILE doit-il être embarqué dans `resources/media` ? | Oui, si le fichier est fourni ; sinon conserver le texte seul. | S4 | Retirer l'élément graphique |
| PV-12 | Vidéo de démonstration : durée et format attendus ? | 5–8 min, MP4, scénario `09_Scenario_demonstration.md`. | Clôture | Adapter le support |
| PV-13 | Spring Boot peut-il servir de conteneur IoC alors que le guide interdit les frameworks applicatifs ? | Oui : Spring Boot 3.5.6 est limit? au c?blage des beans ; la persistance reste JDBC pure, sans ORM ni Spring Data. | Imm?diat | Retour au conteneur maison par r?flexion, conserv? dans l'historique Git |

---

## Modèle de compte rendu de décision

```markdown
**PV numéro :** PV-…
**Date :** …
**Présents :** …
**Question posée :** …
**Décision retenue :** …
**Conséquences :** fichiers impactés, tâches du backlog ajustées, responsable.
**Statut :** En attente / Validée / Refusée
```

---

## Règle de mise à jour

Toute décision validée est répercutée dans :

1. `01_Cahier_des_charges.md` ;
2. `03_Backlog_Sprints_Issues.md` ;
3. `07_Matrice_tracabilite.md` ;
4. `06_Rapport_final.md` (section « Décisions et écarts »).

Le responsable du module concerné ouvre une issue `type:docs` et le relecteur du sprint vérifie la cohérence.
