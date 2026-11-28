# FINTECH SaaS — Documentation technique et architecture

**Version documentaire :** 1.0  
**Date :** 24 novembre 2026  
**Statut de production :** LIVE  
**Dépôt :** https://github.com/lmachichi/fintech-saas.git

---

# 1. Présentation générale

FINTECH SaaS est une application financière conçue selon une architecture de monolithe modulaire.

Son objectif est de permettre aux utilisateurs et aux organisations de gérer leurs opérations financières depuis une plateforme SaaS sécurisée et multi-tenant.

Le projet est développé avec Java et Spring Boot.

Il est conçu pour évoluer progressivement vers une plateforme financière avec gestion des organisations, utilisateurs, comptes, transactions, budgets, rapports, administration et abonnements.

## 1.1 Objectifs fonctionnels

- Gérer plusieurs organisations.
- Gérer les utilisateurs et leurs accès.
- Authentifier et autoriser les utilisateurs.
- Gérer les comptes financiers.
- Gérer les catégories.
- Enregistrer les revenus et dépenses.
- Suivre les transactions.
- Définir des budgets.
- Présenter des indicateurs financiers.
- Générer des rapports.
- Administrer la plateforme SaaS.
- Préparer un modèle commercial par abonnement.

## 1.2 Objectifs techniques

- Architecture modulaire.
- Séparation des responsabilités.
- Isolation des données entre tenants.
- Sécurité par JWT.
- Persistance avec MySQL.
- Gestion des migrations avec Flyway.
- Déploiement cloud.
- Configuration par environnement.
- Évolutivité sans microservices prématurés.

---

# 2. Stack technologique

| Technologie | Utilisation |
|---|---|
| Java 25 | Langage principal |
| Spring Boot 4.1.x | Framework backend |
| Maven | Gestion des dépendances et build |
| Spring Security | Sécurité |
| JWT | Authentification stateless |
| Spring Data JPA | Accès aux données |
| Hibernate | ORM |
| MySQL 8.4 | Base de données |
| Flyway | Migrations SQL |
| Docker | Conteneurisation |
| Render | Hébergement de l'API |
| Aiven | Hébergement MySQL |
| GitHub | Gestion du code source |
| Postman | Tests manuels |

---

# 3. Architecture générale

Le projet utilise un monolithe modulaire.

Cela signifie que l'application est déployée comme une seule application Spring Boot, mais que le code est organisé en modules fonctionnels indépendants.

Chaque module possède ses propres responsabilités.

## 3.1 Schéma général

```mermaid
flowchart TD
    CLIENT["Client HTTP / Postman / Frontend"]
    API["Spring Boot REST API"]
    SEC["Spring Security + JWT"]
    TENANT["Tenant Context"]
    MODULES["Modules métier"]
    APP["Application Services"]
    DOMAIN["Domain"]
    REPO["Repositories"]
    DB["MySQL 8.4 - Aiven"]
    FLYWAY["Flyway Migrations"]

    CLIENT --> API
    API --> SEC
    SEC --> TENANT
    TENANT --> MODULES
    MODULES --> APP
    APP --> DOMAIN
    APP --> REPO
    REPO --> DB
    FLYWAY --> DB
```

## 3.2 Fonctionnement d'une requête

Exemple : création d'une transaction financière.

1. Le client envoie une requête HTTP.
2. Spring Security vérifie le JWT.
3. Le système identifie l'utilisateur authentifié.
4. Le tenant courant est déterminé à partir du contexte sécurisé.
5. Le Controller reçoit la requête.
6. Le Service applique les règles métier.
7. Le Repository communique avec MySQL.
8. Le résultat est retourné au client.

Le tenant ne doit jamais être déterminé à partir d'une simple valeur fournie librement par le client.

## 3.3 Couches logicielles

### API

Responsabilités :
- Controllers REST.
- DTO de requête.
- DTO de réponse.
- Validation HTTP.
- Codes de réponse.
- Gestion des entrées et sorties.

### Application

Responsabilités :
- Services.
- Cas d'utilisation.
- Orchestration métier.
- Transactions Spring.
- Coordination des repositories.

### Domain

Responsabilités :
- Modèle métier.
- Entités.
- Règles métier.
- Types métier.
- Interfaces et abstractions nécessaires.

### Infrastructure

Responsabilités :
- Implémentations des repositories.
- Spring Data JPA.
- Accès MySQL.
- Persistance.
- Adaptateurs techniques.

---

# 4. Arborescence logique du projet

Le package racine confirmé est :

`com.appsaaas.fintech`

L'organisation suivante représente la structure logique cible. Les noms exacts de tous les sous-packages doivent être comparés au dépôt actuel avant toute modification.

```text
fintech-saas/
│
├── .github/
│   └── workflows/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── appsaaas/
│   │   │           └── fintech/
│   │   │
│   │   │               ├── common/
│   │   │               │   ├── config/
│   │   │               │   │   └── JwtConfig.java
│   │   │               │   ├── exception/
│   │   │               │   ├── security/
│   │   │               │   └── response/
│   │   │
│   │   │               ├── auth/
│   │   │               │   ├── api/
│   │   │               │   ├── application/
│   │   │               │   ├── domain/
│   │   │               │   └── infrastructure/
│   │   │
│   │   │               ├── tenants/
│   │   │               │   ├── api/
│   │   │               │   ├── application/
│   │   │               │   ├── domain/
│   │   │               │   └── infrastructure/
│   │   │
│   │   │               ├── users/
│   │   │               │   ├── api/
│   │   │               │   ├── application/
│   │   │               │   ├── domain/
│   │   │               │   └── infrastructure/
│   │   │
│   │   │               ├── admin/
│   │   │               │   ├── api/
│   │   │               │   ├── application/
│   │   │               │   ├── domain/
│   │   │               │   └── infrastructure/
│   │   │
│   │   │               ├── accounts/
│   │   │               │   ├── api/
│   │   │               │   ├── application/
│   │   │               │   ├── domain/
│   │   │               │   └── infrastructure/
│   │   │
│   │   │               ├── categories/
│   │   │               │   ├── api/
│   │   │               │   ├── application/
│   │   │               │   ├── domain/
│   │   │               │   └── infrastructure/
│   │   │
│   │   │               ├── transactions/
│   │   │               │   ├── api/
│   │   │               │   ├── application/
│   │   │               │   ├── domain/
│   │   │               │   └── infrastructure/
│   │   │
│   │   │               ├── budgets/
│   │   │               │   ├── api/
│   │   │               │   ├── application/
│   │   │               │   ├── domain/
│   │   │               │   └── infrastructure/
│   │   │
│   │   │               ├── dashboard/
│   │   │               │   ├── api/
│   │   │               │   └── application/
│   │   │
│   │   │               └── reports/
│   │   │                   ├── api/
│   │   │                   └── application/
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-prod.properties
│   │       └── db/
│   │           └── migration/
│   │               └── V1__initial_schema.sql
│   │
│   └── test/
│
├── Dockerfile
├── render.yaml
├── pom.xml
├── mvnw
├── mvnw.cmd
└── .gitignore
```

**Important :** cette arborescence est un modèle de documentation. Certains packages peuvent être différents dans le dépôt réel. Il ne faut pas créer automatiquement tous les dossiers ci-dessus.

---

# 5. Description des modules fonctionnels

## 5.1 Tenants

Le module Tenants représente les organisations clientes du SaaS.

Responsabilités :
- Créer une organisation.
- Identifier une organisation.
- Gérer son statut.
- Associer les utilisateurs.
- Isoler les données financières.

Table principale : `tenants`.

## 5.2 Users

Le module Users gère les utilisateurs.

Responsabilités :
- Créer un utilisateur.
- Associer un utilisateur à un tenant.
- Gérer le nom et l'adresse e-mail.
- Stocker le hash du mot de passe.
- Gérer le statut.
- Gérer le rôle.

Table principale : `users`.

## 5.3 Auth

Le module Auth gère l'authentification.

Technologies :
- Spring Security.
- JWT.
- HS256.
- Secret Base64.
- Validation des tokens.

Le secret JWT doit être fourni par une variable d'environnement et ne doit jamais être publié sur GitHub.

La configuration actuelle exige exactement 32 octets après décodage Base64.

## 5.4 Admin

Le module Admin est destiné aux fonctions d'administration de la plateforme.

Le rôle `SUPER_ADMIN` a été confirmé en production.

Les autres rôles et permissions doivent être inventoriés à partir du code actuel.

## 5.5 Accounts

Le module Accounts représente les comptes financiers.

Exemples :
- Compte bancaire.
- Compte principal.
- Compte secondaire.
- Autres types de comptes.

Chaque compte appartient à un tenant.

Les montants sont stockés en DECIMAL pour préserver la précision financière.

## 5.6 Categories

Le module Categories classe les opérations financières.

Exemples :
- Transport.
- Alimentation.
- Logement.
- Revenus.
- Autres catégories.

Les catégories peuvent être globales ou appartenir à un tenant, car `tenant_id` accepte NULL.

## 5.7 Transactions

Le module Transactions enregistre les opérations financières.

Une transaction est associée :
- À un tenant.
- À un compte.
- À une catégorie.

Elle possède notamment :
- Un type.
- Un montant.
- Une description facultative.
- Une date de transaction.
- Une date de création.

Les types métier exacts doivent être vérifiés dans les enums et validations du code.

## 5.8 Budgets

Le module Budgets permet de définir une limite financière par catégorie et par mois.

Une contrainte unique empêche de créer plusieurs budgets pour la même combinaison :

`tenant_id + category_id + budget_month`

## 5.9 Dashboard

Le module Dashboard doit fournir une vue synthétique de la situation financière.

Indicateurs possibles à confirmer dans l'implémentation :
- Solde total.
- Revenus.
- Dépenses.
- Solde net.
- Évolution financière.
- Résumé des comptes.
- Dépenses par catégorie.

## 5.10 Reports

Le module Reports est destiné à la production de rapports financiers.

Fonctionnalités à inventorier dans le code :
- Rapports par période.
- Revenus et dépenses.
- Rapports par compte.
- Rapports par catégorie.
- Analyse budgétaire.

---

# 6. Architecture de la base de données

La base de production s'appelle :

`fintech_db`

Moteur : MySQL 8.4  
Hébergement : Aiven

Le schéma initial est géré par Flyway.

## 6.1 Tables présentes

| Table | Responsabilité |
|---|---|
| tenants | Organisations |
| users | Utilisateurs |
| accounts | Comptes financiers |
| categories | Catégories |
| financial_transactions | Transactions |
| budgets | Budgets |
| flyway_schema_history | Historique des migrations |

Les six premières tables sont les tables métier. La dernière est créée et gérée par Flyway.

## 6.2 Diagramme relationnel

```mermaid
erDiagram
    TENANTS ||--o{ USERS : "associe"
    TENANTS ||--o{ ACCOUNTS : "possede"
    TENANTS o|--o{ CATEGORIES : "definit"
    TENANTS ||--o{ FINANCIAL_TRANSACTIONS : "isole"
    TENANTS ||--o{ BUDGETS : "possede"

    ACCOUNTS ||--o{ FINANCIAL_TRANSACTIONS : "contient"
    CATEGORIES ||--o{ FINANCIAL_TRANSACTIONS : "classe"
    CATEGORIES ||--o{ BUDGETS : "budgétise"

    TENANTS {
        binary id PK
        varchar name
        datetime created_at
        varchar status
    }

    USERS {
        binary id PK
        binary tenant_id FK
        varchar name
        varchar email UK
        varchar password_hash
        varchar status
        varchar role
        datetime created_at
    }

    ACCOUNTS {
        binary id PK
        binary tenant_id FK
        varchar name
        varchar type
        varchar currency
        decimal initial_balance
        decimal current_balance
        varchar status
        datetime created_at
    }

    CATEGORIES {
        binary id PK
        binary tenant_id FK
        varchar name
        varchar type
        bit active
        datetime created_at
    }

    FINANCIAL_TRANSACTIONS {
        binary id PK
        binary tenant_id FK
        binary account_id FK
        binary category_id FK
        varchar type
        decimal amount
        varchar description
        date transaction_date
        datetime created_at
    }

    BUDGETS {
        binary id PK
        binary tenant_id FK
        binary category_id FK
        date budget_month
        decimal limit_amount
        bit active
        datetime created_at
    }
```

## 6.3 Table tenants

```sql
CREATE TABLE tenants (
    id BINARY(16) NOT NULL,
    name VARCHAR(150) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    status VARCHAR(20) NOT NULL,
    PRIMARY KEY (id)
);
```

Responsabilité : représenter les organisations du SaaS.

## 6.4 Table users

```sql
CREATE TABLE users (
    id BINARY(16) NOT NULL,
    tenant_id BINARY(16) NULL,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(180) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_user_email UNIQUE (email),
    CONSTRAINT fk_users_tenant
        FOREIGN KEY (tenant_id) REFERENCES tenants (id)
);
```

Remarque : `tenant_id` est nullable. Cela permet notamment de représenter des utilisateurs qui ne sont pas associés directement à un tenant.

L'e-mail est unique au niveau de la base entière.

## 6.5 Table accounts

```sql
CREATE TABLE accounts (
    id BINARY(16) NOT NULL,
    tenant_id BINARY(16) NOT NULL,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(30) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    initial_balance DECIMAL(19,2) NOT NULL,
    current_balance DECIMAL(19,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_accounts_tenant
        FOREIGN KEY (tenant_id) REFERENCES tenants (id)
);
```

Chaque compte appartient obligatoirement à un tenant.

## 6.6 Table categories

```sql
CREATE TABLE categories (
    id BINARY(16) NOT NULL,
    tenant_id BINARY(16) NULL,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL,
    active BIT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_categories_tenant
        FOREIGN KEY (tenant_id) REFERENCES tenants (id)
);
```

Le tenant peut être NULL, ce qui permet de représenter des catégories globales.

## 6.7 Table financial_transactions

```sql
CREATE TABLE financial_transactions (
    id BINARY(16) NOT NULL,
    tenant_id BINARY(16) NOT NULL,
    account_id BINARY(16) NOT NULL,
    category_id BINARY(16) NOT NULL,
    type VARCHAR(255) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    description VARCHAR(255) NULL,
    transaction_date DATE NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_transactions_tenant
        FOREIGN KEY (tenant_id) REFERENCES tenants (id),
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_id) REFERENCES accounts (id),
    CONSTRAINT fk_transactions_category
        FOREIGN KEY (category_id) REFERENCES categories (id)
);
```

Une transaction appartient à un tenant, un compte et une catégorie.

Les règles métier doivent également vérifier que le compte et la catégorie appartiennent au tenant de la transaction, ou que la catégorie est globale lorsque cette possibilité est autorisée.

## 6.8 Table budgets

```sql
CREATE TABLE budgets (
    id BINARY(16) NOT NULL,
    tenant_id BINARY(16) NOT NULL,
    category_id BINARY(16) NOT NULL,
    budget_month DATE NOT NULL,
    limit_amount DECIMAL(19,2) NOT NULL,
    active BIT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_budgets_tenant_category_month
        UNIQUE (tenant_id, category_id, budget_month),
    CONSTRAINT fk_budgets_tenant
        FOREIGN KEY (tenant_id) REFERENCES tenants (id),
    CONSTRAINT fk_budgets_category
        FOREIGN KEY (category_id) REFERENCES categories (id)
);
```

Un tenant ne peut pas posséder deux budgets pour la même catégorie et le même mois.

## 6.9 Table flyway_schema_history

Cette table est gérée automatiquement par Flyway.

Elle conserve notamment :
- La version de migration.
- La description.
- La date d'installation.
- Le résultat de la migration.
- Les informations de contrôle.

La migration initiale a été vérifiée :

| Champ | Valeur |
|---|---|
| installed_rank | 1 |
| version | 1 |
| description | initial schema |
| success | 1 |

---

# 7. Sécurité et multi-tenancy

## 7.1 Authentification

Le système utilise JWT pour identifier les utilisateurs authentifiés.

Flux logique :

```mermaid
sequenceDiagram
    participant Client
    participant API
    participant Security
    participant AuthService
    participant DB

    Client->>API: Login
    API->>AuthService: Vérifier identifiants
    AuthService->>DB: Rechercher utilisateur
    DB-->>AuthService: Utilisateur
    AuthService->>AuthService: Vérifier mot de passe
    AuthService-->>API: Générer JWT
    API-->>Client: HTTP 200 + token
```

## 7.2 Protection des données

Toutes les opérations financières doivent être limitées au tenant authentifié.

Exemple de règle :

Un utilisateur du tenant A ne doit jamais pouvoir consulter les comptes, transactions ou budgets du tenant B.

## 7.3 Gestion des secrets

Les variables sensibles doivent être configurées dans l'environnement de déploiement.

Variables utilisées ou attendues :

- DB_HOST
- DB_PORT
- DB_NAME
- DB_USER
- DB_PASSWORD
- JWT_SECRET
- SUPER_ADMIN_NAME
- SUPER_ADMIN_EMAIL
- SUPER_ADMIN_PASSWORD

Ne jamais stocker les valeurs réelles dans le dépôt Git.

---

# 8. Configuration des environnements

## 8.1 Production

Fichier :

`../../src/main/resources/application-prod.properties`

Configuration connue :

```properties
spring.datasource.url=jdbc:mysql://${DB_HOST}:${DB_PORT}/${DB_NAME}?sslMode=REQUIRED
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=validate

spring.flyway.enabled=true
```

## 8.2 Responsabilités

### Hibernate

`ddl-auto=validate` signifie qu'Hibernate vérifie la compatibilité du schéma avec les entités.

Il ne doit pas créer ou supprimer les tables.

### Flyway

Flyway exécute les migrations SQL versionnées.

Il est responsable de la création et de l'évolution du schéma.

### Variables d'environnement

Les identifiants et secrets sont fournis par Render et ne sont pas versionnés dans Git.

---

# 9. Déploiement

## 9.1 Architecture de production

```mermaid
flowchart LR
    GH["GitHub Repository"]
    RENDER["Render"]
    DOCKER["Docker Container"]
    SPRING["Spring Boot API"]
    AIVEN["Aiven MySQL 8.4"]

    GH --> RENDER
    RENDER --> DOCKER
    DOCKER --> SPRING
    SPRING --> AIVEN
```

## 9.2 Processus de déploiement

1. Développer localement.
2. Vérifier la compilation Maven.
3. Committer les modifications.
4. Pousser vers GitHub.
5. Render récupère la nouvelle version.
6. Docker construit l'application.
7. Spring Boot démarre.
8. Flyway applique les nouvelles migrations.
9. Hibernate vérifie le schéma.
10. L'application devient disponible si le démarrage réussit.

## 9.3 Réinitialisation de novembre 2026

La base de production a été réinitialisée.

Les anciennes tables `tenants` et `users` ont été supprimées, puis Flyway a exécuté la migration initiale.

État confirmé :
- API Render : LIVE.
- MySQL Aiven : connecté.
- Six tables métier : présentes.
- Historique Flyway : présent.
- V1 : réussite.
- Super Admin : créé et actif.
- Connexion Postman : HTTP 200.

---

# 10. État du projet et feuille de route

## 10.1 Fonctionnalités et modules identifiés

- Tenants
- Users
- Auth
- Admin
- Accounts
- Categories
- Transactions
- Budgets
- Dashboard
- Reports

Le degré d'achèvement de chaque module doit être établi en inspectant les Controllers, Services, Repositories, DTO, règles métier et tests manuels existants.

## 10.2 Extensions à étudier

Les éléments suivants constituent une feuille de route, et non une affirmation qu'ils sont déjà développés :

- Membership : association des utilisateurs aux organisations.
- Roles & Permissions : autorisations plus fines.
- Audit : historique des actions.
- Subscription : abonnements SaaS.
- Billing : facturation.
- Plans : gestion des offres.
- Notifications.
- Exports financiers.
- Amélioration des rapports.
- Gestion avancée des accès.

## 10.3 Ordre de développement proposé

1. Auditer les modules existants.
2. Compléter Membership si nécessaire.
3. Formaliser les rôles et permissions.
4. Ajouter l'audit.
5. Développer les abonnements.
6. Développer la facturation.
7. Compléter les fonctionnalités avancées du Dashboard.
8. Compléter les rapports.
9. Renforcer les performances et la sécurité.

Ne pas commencer un module avant d'avoir vérifié qu'il n'existe pas déjà.

---

# 11. Conventions de développement

## 11.1 Nommage

- Classes Java : PascalCase.
- Méthodes : camelCase.
- Variables : camelCase.
- Constantes : UPPER_SNAKE_CASE.
- Tables SQL : snake_case.
- Migrations : V1__description.sql, V2__description.sql, etc.

## 11.2 Règles d'architecture

- Ne pas placer la logique métier dans les Controllers.
- Éviter les accès directs à la base depuis les Controllers.
- Utiliser les Services pour les cas d'utilisation.
- Utiliser les Repositories pour la persistance.
- Valider les DTO.
- Gérer les exceptions de façon cohérente.
- Vérifier le tenant sur toutes les données métier.
- Préserver la précision des montants financiers avec DECIMAL et BigDecimal.
- Créer une nouvelle migration pour toute évolution SQL en production.

## 11.3 Définition de terminé

Une fonctionnalité est considérée comme terminée lorsque :
- La persistance est fonctionnelle.
- Les règles métier sont appliquées.
- Le Controller fonctionne.
- Les validations sont présentes.
- Les autorisations sont correctes.
- La compilation est réussie.
- Les tests manuels Postman sont réussis.
- Le fonctionnement est compris et documenté.

---

# 12. Points techniques à auditer

Les points suivants nécessitent une inspection du dépôt source réel :

1. Arborescence exacte des packages.
2. Liste complète des Controllers et endpoints.
3. Liste complète des Services et Repositories.
4. Entités et enums réellement présents.
5. Toutes les migrations Flyway.
6. Configuration exacte des profils.
7. Gestion des rôles et permissions.
8. Stratégie d'isolation multi-tenant dans chaque requête.
9. Gestion des transactions financières et recalcul des soldes.
10. État réel des modules Dashboard et Reports.
11. Existence de tests automatisés et manuels.
12. État des workflows CI/CD.

Ces informations doivent être extraites du code avant de modifier l'architecture.

---

# 13. Conclusion

FINTECH SaaS possède une base technique fonctionnelle :

- Backend Java / Spring Boot.
- Architecture de monolithe modulaire.
- Authentification JWT.
- Modèle multi-tenant.
- Persistance MySQL.
- Migrations Flyway.
- Déploiement Docker sur Render.
- Base MySQL Aiven.
- Compte Super Admin opérationnel.

La prochaine phase consiste à auditer précisément les modules existants, puis à développer progressivement les fonctions SaaS manquantes sans déstabiliser les fonctions déjà validées.

**Principe directeur : comprendre, vérifier, développer une fonctionnalité complète, tester, documenter et seulement ensuite passer à la suivante.**