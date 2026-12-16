## FINTECH SaaS

API REST de gestion financière multi-tenant, développée avec Java 25 et Spring Boot. Les entreprises partagent l’application et la base de données; les données métier sont rattachées à un tenant.

Le dépôt contient le backend. Il s’agit d’un monolithe modulaire, et non d’une architecture de microservices.

## Fonctionnalités présentes

- Inscription d’une entreprise et de son premier utilisateur `OWNER`
- Authentification par JWT et gestion des rôles `SUPER_ADMIN`, `OWNER`, `ADMIN` et `USER`
- Gestion des comptes, catégories, transactions et budgets
- Tableau de bord et rapports de flux de trésorerie
- Administration des tenants par un `SUPER_ADMIN`

Les interfaces Web et Android, ainsi que les modules d’abonnement et de facturation, ne sont pas inclus.

## Technologies

- Java 25
- Spring Boot 4.1.2, Spring Web et Spring Security
- Spring Data JPA / Hibernate et MySQL
- Flyway pour les migrations de base de données
- Maven Wrapper
- Docker et Render

## Prérequis

Pour lancer l’application localement, installez :

- Java 25
- MySQL 8.x
- Git

Le dépôt inclut le Maven Wrapper : aucune installation séparée de Maven n’est nécessaire.

## Installation locale

### 1. Récupérer le dépôt

```bash
git clone https://github.com/lmachichi/fintech-saas.git
cd fintech-saas
```

### 2. Créer la base de données

Créez une base MySQL vide nommée `fintech_db`. Au premier démarrage, Flyway appliquera la migration `V1__initial_schema.sql`.

Le profil `dev` se connecte par défaut à `localhost:3306` avec l’utilisateur `root`. Vous pouvez définir le mot de passe dans la variable d’environnement `DB_PASSWORD`.

### 3. Configurer les variables d’environnement

`JWT_SECRET` est obligatoire. Sa valeur doit être une chaîne Base64 représentant exactement 32 octets. Générez une clé aléatoire et gardez-la confidentielle. Ne la commitez pas dans le dépôt et ne la partagez pas.

Dans PowerShell, pour la session courante :

```powershell
$env:JWT_SECRET = "<clé-aléatoire-encodée-en-Base64>"
$env:DB_PASSWORD = "<mot-de-passe-MySQL>"
```

Pour créer un compte `SUPER_ADMIN` au démarrage, définissez également les trois variables suivantes. Elles doivent être renseignées ensemble; si elles sont toutes absentes, cette initialisation est ignorée.

```powershell
$env:SUPER_ADMIN_NAME = "<nom>"
$env:SUPER_ADMIN_EMAIL = "<adresse-email>"
$env:SUPER_ADMIN_PASSWORD = "<mot-de-passe>"
```

### 4. Compiler et démarrer

Compiler et vérifier le projet :

```powershell
.\mvnw.cmd clean verify
```

Démarrer avec la configuration de développement :

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

L’API utilise le port `8080` par défaut.

Le profil `dev` active des journaux de sécurité détaillés et l’affichage SQL. Réservez-le au développement local; ne l’utilisez pas sur une instance exposée.

## Documentation de l’API

Une fois l’application démarrée :

- Swagger UI : <http://localhost:8080/swagger-ui/index.html>
- Spécification OpenAPI : <http://localhost:8080/v3/api-docs>

L’inscription d’un tenant est disponible via `POST /api/tenants`; la connexion via `POST /api/auth/login`. La plupart des autres routes nécessitent un JWT Bearer. Consultez Swagger UI et les contrôleurs pour connaître les paramètres et les rôles requis.

## Déploiement

Le dépôt contient un `Dockerfile` et un manifeste Render (`render.yaml`). La configuration de déploiement utilise le profil `prod` et attend les variables suivantes :

| Variable | Usage |
|---|---|
| `DB_HOST` | Hôte MySQL |
| `DB_PORT` | Port MySQL |
| `DB_NAME` | Nom de la base |
| `DB_USER` | Utilisateur MySQL |
| `DB_PASSWORD` | Mot de passe MySQL |
| `JWT_SECRET` | Clé JWT Base64 de 32 octets décodés |
| `SUPER_ADMIN_NAME` | Nom du compte super administrateur, facultatif |
| `SUPER_ADMIN_EMAIL` | Adresse du compte super administrateur, facultative |
| `SUPER_ADMIN_PASSWORD` | Mot de passe du compte super administrateur, facultatif |

Les trois variables `SUPER_ADMIN_*` doivent être renseignées ensemble ou laissées toutes absentes. Configurez les secrets dans l’environnement d’hébergement, jamais dans les fichiers suivis par Git.

En production, Hibernate valide le schéma (`ddl-auto=validate`) et Flyway gère les migrations. Toute évolution de schéma doit être ajoutée dans une nouvelle migration versionnée; ne modifiez pas une migration déjà appliquée sur une base partagée.

## Limites connues

État observé dans le dépôt :

- Aucun `src/test` ni workflow CI GitHub Actions n’est présent. La commande `clean verify` ne constitue donc pas, à elle seule, une validation des règles métier par des tests automatisés.
- L’inscription publique des tenants n’a pas de limitation de fréquence visible dans le code.
- La durée JWT signée est de 15 minutes, tandis que la réponse de connexion annonce 7 200 secondes. Cette incohérence doit être corrigée.
- Le statut du tenant n’est pas vérifié lors de la connexion; suspendre un tenant ne bloque donc pas, à lui seul, l’émission de nouveaux tokens.
- La mise à jour du solde lors d’une transaction ne montre pas de protection contre les écritures concurrentes. Aucun mécanisme d’idempotence des créations de transactions n’est documenté.
- Les transactions par carte de crédit sont explicitement non prises en charge.
- Les interfaces client, les abonnements, les plans, les paiements et la facturation SaaS ne sont pas implémentés.

Ces points décrivent le contenu du dépôt; ils ne constituent pas une confirmation de l’état d’un déploiement en production.
