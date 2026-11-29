Actuellement, la déconnexion supprime le JWT côté navigateur. Cela ne signifie pas nécessairement que le token est révoqué côté serveur.

Pour notre SaaS, nous devons aussi vérifier que le backend refuse bien les requêtes API sans JWT ou avec un JWT invalide.

Étape 4 — Vérifier la sécurité de l'API

Tu es prêt à tester ce comportement avec ton API Spring Boot ?

////////////////////////////////////////////////////////////////////////////////