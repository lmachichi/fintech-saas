Étape 1 — Ajouter tous les changements
======================================
pwd
git add -A

Étape 2 — Créer le commit sur main
===================================
git commit -m "feat: update fintech documentation, security and dark theme"
git push origin main
GitHub contient maintenant le commit a55b241 sur main.

Étape 3 — Extraire le frontend
===============================
Nous allons maintenant créer la version frontend seule à partir de main.
git subtree split --prefix=frontend main

Étape 4 — Actualiser la branche frontend-deploy-ready
====================================================
git branch -f frontend-deploy-ready 158d090aa49cdd1810c04ab24ec2aeb894d41f42
Elle déplace uniquement ta branche locale frontend-deploy-ready vers la nouvelle version du frontend.
git log -1 --oneline frontend-deploy-ready
Parfait ! La branche locale frontend-deploy-ready pointe maintenant vers 158d090.

Étape 5 — Publier sur GitHub
============================
git push origin frontend-deploy-ready











Parfait ! Maintenant, vérifions les fichiers modifiés avant de préparer le push.
================================================================================
git status



//////////////////////////////////////////
//////////////////////////////////////////
//////////////////////////////////////////




git init
git status
git add .
git status
git commit -m "Initial commit"

git branch -M main
git remote add origin https://github.com/lmachichi/Fintech-frontend.git
git push -u origin main



git add .
git commit -m "description de la modification"
git push


////////////////////////////
git status
git branch --show-current

git subtree split --prefix=frontend -b frontend-deploy-ready

=============================================

1. Première étape : sauvegarder et déployer la version actuelle
   Avant de commencer les nouvelles fonctionnalités, nous allons publier une version stable du projet.
   A. Frontend — MonsterASP
   À publier
1. Vérifier que le Dashboard fonctionne localement.
2. Vérifier les pages Accounts, Categories et Transactions.
3. Enregistrer les modifications dans Git.
4. Publier la branche frontend-deploy-ready.
5. Sur MonsterASP : Pull Latest puis Publish.
   Commandes à exécuter depuis la racine du projet :  jgjgj
6. 
   git status
   git add frontend/
   git commit -m "Update FINTECH frontend dashboard"
   git subtree split --prefix=frontend -b frontend-deploy-ready
   git push origin frontend-deploy-ready


Si la branche existe déjà, il faudra la mettre à jour plutôt que de recréer une branche avec le même nom.

B. Backend — Render
À publier
Depuis la racine du backend :
./mvnw clean verify
git status
git add .
git commit -m "Prepare FINTECH backend release"
git push origin main


Render pourra ensuite lancer le déploiement si le dépôt est configuré pour le déploiement automatique.

Attention : nous ne devons pas pousser de fichiers contenant des mots de passe, secrets JWT ou identifiants de base de données.



//////////////////////////////////
git status
Le résultat confirme que :
- Tu es sur la branche main.
- Elle est synchronisée avec origin/main.
- Aucune modification n'attend un commit.
- Le Dashboard est donc déjà enregistré dans Git.

git subtree split --prefix=frontend -b frontend-deploy-ready


$ git branch
frontend-deploy
frontend-deploy-ready
* main







git status
git add frontend/
git commit -m "Update FINTECH frontend dashboard"
git subtree split --prefix=frontend -b frontend-deploy-ready
git push origin frontend-deploy-ready


