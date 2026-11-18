# Guide IntelliJ IDEA + Git/GitHub — Travail à six sur DentalSoft

Git/GitHub est facultatif dans le guide du professeur, **mais obligatoire dans notre équipe** : il permet à chacun de travailler sur son parcours sans écraser le travail des autres et de conserver une preuve identifiable par jalon.

---

## 1. Créer le dépôt (une seule fois, par Amjad)

1. Sur GitHub : **New repository**.
   - Name : `DentalSoft-4IIR`
   - Description : `Projet Java avancée 4IIR — gestion de cabinet dentaire`
   - Visibility : **Private** (éviter d'exposer les comptes fictifs et la configuration).
   - Ne pas initialiser avec README/LICENSE : le dossier livré contient déjà ces fichiers.
2. Copier l'URL HTTPS du dépôt.
3. Depuis le dossier du projet :

```powershell
cd C:\Users\amjad\DentalSoft_4IIR
git init -b main
git config user.name "Amjad Chraibi"
git config user.email "votre-email-etudiant@exemple.fr"
git add .
git commit -m "chore: socle DentalSoft aligne sur le guide du professeur"
git remote add origin https://github.com/<VOTRE-COMPTE>/DentalSoft-4IIR.git
git branch -M main
git push -u origin main
```

4. Sur GitHub : **Settings > Branches > Add rule** pour `main` :
   - Require a pull request before merging ;
   - Require at least 1 approval ;
   - Dismiss stale approvals ;
   - Do not allow bypassing.
5. **Settings > Collaborators** : ajouter les cinq autres membres en *Write*.
6. Dans `.github/CODEOWNERS`, **remplacer les pseudonymes d'exemple** (`@amjad-chraibi`, `@omar-mataoui`, …) par les vrais identifiants GitHub des membres, sinon les revues automatiques ne fonctionneront pas.
7. Vérifier que `.github/workflows/ci.yml` apparaît dans l'onglet **Actions** et que le premier run est vert.

---

## 2. Rejoindre le dépôt (les cinq autres membres)

```powershell
cd C:\Users\amjad
git clone https://github.com/<VOTRE-COMPTE>/DentalSoft-4IIR.git
cd DentalSoft-4IIR
git config user.name "Votre Nom Complet"
git config user.email "votre-email-etudiant@exemple.fr"
```

Puis dans IntelliJ : **File > Open** → dossier `DentalSoft-4IIR` → **Trust Project** → attendre Maven.

---

## 3. Règles de nommage

| Type | Format | Exemple |
|---|---|---|
| Fonctionnalité | `feature/<initiales>-<slug>` | `feature/omar-patient-dossier` |
| Correction | `fix/<initiales>-<slug>` | `fix/sami-reste-a-payer` |
| Documentation | `docs/<initiales>-<slug>` | `docs/meryem-rapport-final` |
| Test | `test/<initiales>-<slug>` | `test/yassine-rdv-concurrence` |

Initiales : `ac` Amjad, `om` Omar, `yt` Yassine, `sz` Sami, `ao` Ali, `my` Meryem.

**Commits :** format *Conventional Commits*.

```text
feat(auth): ajout du contrôle des droits dans le service
fix(facture): refus d'un paiement supérieur au reste
test(rdv): cas de chevauchement concurrent
docs(cahier): mise à jour de la matrice de traçabilité
refactor(dao): passage aux try-with-resources
chore(ci): ajout du workflow Maven
```

---

## 4. Cycle de travail quotidien

```powershell
# 1. Toujours partir de main à jour
git switch main
git pull origin main

# 2. Créer sa branche
git switch -c feature/yt-agenda-rdv

# 3. Modifier, puis vérifier (aucun Maven installé requis)
.\mvnw.cmd -B test

# 4. Enregistrer
git add .
git commit -m "feat(agenda): ajout du contrôle de chevauchement"

# 5. Publier
git push -u origin feature/yt-agenda-rdv
```

Ensuite : ouvrir la **Pull Request** sur GitHub vers `main`, remplir le modèle, demander le relecteur indiqué dans le backlog, attendre la CI et une approbation, puis **Squash and merge**.

---

## 5. IntelliJ — réglages utiles

- **Settings > Version Control > Git** : chemin vers `git.exe`, tester le bouton *Test*.
- **Settings > Version Control > Directory Mappings** : dossier projet = Git root.
- **Settings > Editor > File Encodings** : UTF-8 partout, **sans BOM**.
- **Maven tool window** : `Reload All Maven Projects` après modification du `pom.xml`.
- **Maven Wrapper** : le projet contient `mvnw`, `mvnw.cmd` et `.mvn/wrapper/maven-wrapper.properties` (Maven 3.9.16). IntelliJ les détecte automatiquement ; sinon, dans **Settings > Build Tools > Maven**, mettre *Maven home path* sur le wrapper. En ligne de commande : `.\mvnw.cmd -B test` sous Windows, `./mvnw -B test` sous Linux/macOS.
- **Git tool window** : `Commit`, `Push`, `Update Project`, `Merge`, `Resolve Conflicts`.
- **Settings > Build Tools > Maven > Runner** : cocher *Delegate IDE build/run actions to Maven* si souhaité.
- Pour lancer l'application : Run Configuration → **Application** → main class `ma.dentalsoft.DentalSoftApplication`.

---

## 6. Conflits — procédure

1. `git pull origin main` affiche `CONFLICT (content)`.
2. IntelliJ : **Git > Resolve Conflicts** → accepter les deux côtés puis arbitrer manuellement.
3. Respecter l'architecture : si le conflit porte sur un service, c'est le responsable du module concerné qui tranche avec le relecteur.
4. Relancer `.\mvnw.cmd -B test`.
5. `git add <fichiers résolus>` puis `git commit`.

⚠️ Ne jamais faire `git push --force` sur `main`. Sur une branche personnelle, le force-push reste déconseillé ; utiliser `--force-with-lease` si vraiment nécessaire.

---

## 7. Fichiers ne jamais committer

Déjà ignorés par `.gitignore` :

```text
target/
out/
out-test/
.idea/
*.iml
application-local.properties
src/main/resources/application-local.properties
```

Ne jamais committer : mot de passe MySQL réel, donnée patient réelle, jeton GitHub, répertoire `target/`.

---

## 8. CI GitHub Actions

Le fichier `.github/workflows/ci.yml` :

- se déclenche sur `push` et `pull_request` vers `main` ;
- installe JDK 17 (Temurin) avec cache Maven ;
- exécute `./mvnw -B test` via le Maven Wrapper, donc **aucune installation de Maven n'est requise** sur les postes ni sur la CI ;
- ne nécessite **aucun MySQL** car les tests utilisent le repository mémoire.

Si la CI est rouge : ne pas fusionner. Lire l'onglet **Actions**, corriger sur la branche, repousser : la PR se met à jour automatiquement.

---

## 9. Jalons et tags

À chaque fin de sprint, créer un tag annoté :

```powershell
git checkout main
git pull origin main
git tag -a v0.9-S1 -m "Livrable L2 - session, patient, dossier"
git push origin v0.9-S1
```

Tags prévus : `v0.9-S1`, `v0.9-S2`, `v0.9-S3`, `v1.0-rc-S4`, `v1.0-final`.

---

## 10. Si le dépôt distant n'est pas encore prêt

Travailler localement avec le dossier livré, puis suivre la section 1 dès que l'URL GitHub est disponible. Conserver un journal des changements dans `docs/06_Rapport_final.md` pour ne pas perdre la chronologie des contributions.
