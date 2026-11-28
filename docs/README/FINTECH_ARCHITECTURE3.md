# FINTECH SaaS — Architecture et état du projet

> Documentation vérifiée sur la branche `main`, commit `7f8562320eddbe67aedfbd51d40e736507fa1bb1`.
> Cette documentation décrit le code présent dans le dépôt à cette révision. Elle distingue les éléments implémentés des objectifs futurs et des points à vérifier.

## 1. Présentation

FINTECH SaaS est une API de gestion financière multi-tenant développée avec Java et Spring Boot. Plusieurs entreprises (`tenants`) partagent la même application et la même base MySQL. Les données métier sont rattachées à un tenant.

Le backend est un **monolithe modulaire** : une application Spring Boot déployée comme un seul service, organisée en modules métier. Il ne s'agit pas d'une architecture microservices.

## 2. Technologies observées

| Technologie | Utilisation |
|---|---|
| Java 25 | Langage |
| Spring Boot 4.1.2 | Application backend |
| Spring Web | API REST |
| Spring Security | Authentification et autorisation |
| Spring OAuth2 Resource Server / JOSE | Validation et émission JWT |
| Spring Data JPA / Hibernate | Persistance ORM |
| Jakarta Validation | Validation des entrées |
| BCrypt | Hachage des mots de passe |
| MySQL 8.4 | Base relationnelle cible |
| Flyway | Migrations SQL |
| Maven Wrapper | Build reproductible |
| Docker | Image de déploiement |
| Render | Hébergement de l'API |
| Aiven MySQL | Base distante utilisée dans le déploiement décrit |

Les interfaces Web et Android ne figurent pas dans l'arborescence de ce dépôt backend. Elles restent des clients à développer/intégrer séparément.

## 3. Architecture applicative

### 3.1 Couches

| Couche | Contenu | Responsabilité |
|---|---|---|
| `api` | Controllers, DTO request/response | HTTP, validation des entrées et format des réponses |
| `application` | Services et objets de résultat | Cas d'utilisation, orchestration et règles applicatives |
| `domain` | Entités et enums | Modèle métier |
| `infrastructure` | Repositories et composants techniques | Accès aux données et intégrations |

Tous les modules n'ont pas exactement les quatre dossiers. Par exemple, `dashboard` et `reports` n'ont pas de dossier infrastructure propre : ils réutilisent les repositories d'autres modules.

### 3.2 Flux d'une requête

```mermaid
flowchart TD
    A[Client / Postman] --> B[Spring Security]
    B --> C[Controller API]
    C --> D[DTO et validation]
    D --> E[Service applicatif]
    E --> F[Repository Spring Data JPA]
    F --> G[(MySQL)]
    G --> F --> E --> H[DTO de réponse]
    H --> I[Réponse HTTP]
```

Pour les routes protégées, Spring Security valide d'abord le JWT. Les annotations `@PreAuthorize` ajoutent des contrôles d'autorisation au niveau des méthodes.

## 4. Arborescence réelle du code source

Arborescence reconstruite à partir des fichiers suivis sur `main` :

```text
fintech-saas/
├── .dockerignore
├── .gitattributes
├── .gitignore
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── Dockerfile
├── mvnw
├── mvnw.cmd
├── pom.xml
├── render.yaml
└── src/
    └── main/
        ├── java/com/appsaaas/fintech/
        │   ├── FintechApplication.java
        │   ├── accounts/
        │   │   ├── api/
        │   │   │   ├── AccountController.java
        │   │   │   └── dto/
        │   │   │       ├── AccountResponse.java
        │   │   │       └── CreateAccountRequest.java
        │   │   ├── application/AccountService.java
        │   │   ├── domain/
        │   │   │   ├── Account.java
        │   │   │   ├── AccountStatus.java
        │   │   │   └── AccountType.java
        │   │   └── infrastructure/AccountRepository.java
        │   ├── admin/
        │   │   ├── api/
        │   │   │   ├── AdminTenantController.java
        │   │   │   └── dto/
        │   │   │       ├── AdminTenantResponse.java
        │   │   │       ├── AdminUserResponse.java
        │   │   │       └── UpdateTenantStatusRequest.java
        │   │   └── application/AdminTenantService.java
        │   ├── auth/
        │   │   ├── api/
        │   │   │   ├── AuthController.java
        │   │   │   ├── LoginRequest.java
        │   │   │   └── LoginResponse.java
        │   │   └── application/
        │   │       ├── AuthService.java
        │   │       ├── InvalidCredentialsException.java
        │   │       └── JwtService.java
        │   ├── budgets/
        │   │   ├── api/
        │   │   │   ├── BudgetController.java
        │   │   │   └── dto/
        │   │   │       ├── BudgetResponse.java
        │   │   │       ├── CreateBudgetRequest.java
        │   │   │       └── UpdateBudgetRequest.java
        │   │   ├── application/
        │   │   │   ├── BudgetOverview.java
        │   │   │   └── BudgetService.java
        │   │   ├── domain/
        │   │   │   ├── Budget.java
        │   │   │   └── BudgetStatus.java
        │   │   └── infrastructure/BudgetRepository.java
        │   ├── categories/
        │   │   ├── api/
        │   │   │   ├── CategoryController.java
        │   │   │   └── dto/
        │   │   │       ├── CategoryResponse.java
        │   │   │       ├── CreateCategoryRequest.java
        │   │   │       └── UpdateCategoryRequest.java
        │   │   ├── application/CategoryService.java
        │   │   ├── domain/
        │   │   │   ├── Category.java
        │   │   │   └── CategoryType.java
        │   │   └── infrastructure/
        │   │       ├── CategoryRepository.java
        │   │       └── SystemCategoryInitializer.java
        │   ├── common/
        │   │   ├── api/GlobalExceptionHandler.java
        │   │   └── config/
        │   │       ├── JwtAuthenticationConverter.java
        │   │       ├── JwtConfig.java
        │   │       ├── OpenApiConfig.java
        │   │       ├── PasswordConfig.java
        │   │       └── SecurityConfig.java
        │   ├── dashboard/
        │   │   ├── api/
        │   │   │   ├── DashboardController.java
        │   │   │   └── dto/
        │   │   │       ├── CategoryAmountResponse.java
        │   │   │       └── MonthlyCashFlowResponse.java
        │   │   └── application/DashboardService.java
        │   ├── reports/
        │   │   ├── api/
        │   │   │   ├── ReportController.java
        │   │   │   └── dto/
        │   │   │       ├── CashFlowReportResponse.java
        │   │   │       └── ReportCategoryAmount.java
        │   │   └── application/ReportService.java
        │   ├── security/application/RolePermissions.java
        │   ├── tenants/
        │   │   ├── api/
        │   │   │   ├── CreateTenantRequest.java
        │   │   │   ├── TenantController.java
        │   │   │   └── TenantRegistrationResponse.java
        │   │   ├── application/TenantService.java
        │   │   ├── domain/
        │   │   │   ├── Tenant.java
        │   │   │   └── TenantStatus.java
        │   │   └── infrastructure/TenantRepository.java
        │   ├── transactions/
        │   │   ├── api/
        │   │   │   ├── TransactionController.java
        │   │   │   └── dto/
        │   │   │       ├── CreateTransactionRequest.java
        │   │   │       └── TransactionResponse.java
        │   │   ├── application/TransactionService.java
        │   │   ├── domain/
        │   │   │   ├── FinancialTransaction.java
        │   │   │   └── TransactionType.java
        │   │   └── infrastructure/
        │   │       ├── CategoryTransactionTotal.java
        │   │       └── TransactionRepository.java
        │   └── users/
        │       ├── api/
        │       │   ├── CreateUserRequest.java
        │       │   ├── UserController.java
        │       │   └── UserResponse.java
        │       ├── application/UserService.java
        │       ├── domain/
        │       │   ├── User.java
        │       │   ├── UserRole.java
        │       │   └── UserStatus.java
        │       └── infrastructure/
        │           ├── SuperAdminInitializer.java
        │           └── UserRepository.java
        └── resources/
            ├── application.properties
            ├── application-dev.properties
            ├── application-local.properties
            ├── application-prod.properties
            └── db/migration/
                └── V1__initial_schema.sql
```

Les dossiers générés comme `../../target`, les fichiers locaux non suivis et les répertoires de l'IDE ne sont pas inclus dans cette arborescence.

## 5. Modules et fonctionnalités présents

| Module | Fonctionnalités observées dans le code |
|---|---|
| `tenants` | Inscription d'une entreprise et création de son premier OWNER |
| `users` | Création et consultation des utilisateurs d'un tenant |
| `auth` | Connexion et émission de JWT |
| `admin` | Consultation des tenants/utilisateurs et changement de statut d'un tenant pour SUPER_ADMIN |
| `accounts` | Création et consultation des comptes financiers |
| `categories` | Création, consultation, modification, activation/désactivation ; catégories système |
| `transactions` | Création et consultation des transactions ; mise à jour du solde du compte |
| `budgets` | Création, consultation, modification du plafond, activation/désactivation et calcul du consommé |
| `dashboard` | Flux de trésorerie mensuel et totaux par catégorie |
| `reports` | Rapport de flux de trésorerie sur une période |
| `security` | Configuration Spring Security, conversion JWT et constantes de permissions |
| `common` | Gestion globale des exceptions, configuration JWT, BCrypt et OpenAPI |

### Routes REST repérées dans les controllers

Les méthodes HTTP et chemins ci-dessous sont ceux des annotations présentes dans les contrôleurs. Les paramètres et corps exacts sont définis par les DTO et signatures des méthodes.

| Route | Méthodes |
|---|---|
| `/api/auth/login` | POST |
| `/api/tenants` | POST |
| `/api/tenants/{tenantId}/users` | POST, GET |
| `/api/accounts` | POST, GET |
| `/api/categories` | POST, GET |
| `/api/categories/{categoryId}` | PUT |
| `/api/categories/{categoryId}/deactivate` | PATCH |
| `/api/categories/{categoryId}/activate` | PATCH |
| `/api/transactions` | POST, GET |
| `/api/budgets` | POST, GET |
| `/api/budgets/{budgetId}` | PUT |
| `/api/budgets/{budgetId}/deactivate` | PATCH |
| `/api/budgets/{budgetId}/activate` | PATCH |
| `/api/dashboard` | GET |
| `/api/reports/cash-flow` | GET |
| `/api/admin/tenants` | GET |
| `/api/admin/tenants/{tenantId}` | GET |
| `/api/admin/tenants/{tenantId}/status` | PATCH |
| `/api/admin/tenants/{tenantId}/users` | GET |
| `/api/admin/users/{userId}` | GET |

## 6. Sécurité et multi-tenancy

### Authentification

- La route `POST /api/auth/login` est publique.
- Les routes Swagger/OpenAPI sont publiques.
- La création d'un tenant par `POST /api/tenants` est publique.
- Les autres routes nécessitent une authentification.
- L'API est stateless et utilise un Bearer JWT.
- La signature JWT utilise HS256.
- Le JWT contient l'identifiant utilisateur (`sub`), l'email, le rôle, les dates d'émission/expiration et, si présent, `tenantId`.
- Le mot de passe est haché avec BCrypt ; ne jamais mettre de mot de passe dans un JWT.

### Rôles identifiés

- `SUPER_ADMIN` : administration de la plateforme.
- `OWNER` : propriétaire d'un tenant.
- `ADMIN` : administration opérationnelle du tenant.
- `USER` : utilisateur standard.

Les contrôleurs utilisent `@PreAuthorize` pour restreindre les opérations. Les règles d'appartenance au tenant doivent toujours être appliquées en plus des rôles : le rôle seul ne prouve pas qu'une ressource appartient au bon tenant.

### Multi-tenancy

La base est partagée. Les tables `accounts`, `financial_transactions` et `budgets` portent un `tenant_id`. Les utilisateurs portent un `tenant_id` nullable afin de permettre le compte global SUPER_ADMIN. Les catégories portent aussi un `tenant_id` nullable : les catégories globales sont partagées et les catégories personnalisées appartiennent à un tenant.

## 7. Base de données

### 7.1 Diagramme ER

Le diagramme représente les clés étrangères déclarées dans `V1__initial_schema.sql`. Les catégories avec `tenant_id = NULL` sont globales.

```mermaid
erDiagram
    TENANTS ||--o{ USERS : owns
    TENANTS ||--o{ ACCOUNTS : owns
    TENANTS o|--o{ CATEGORIES : scopes
    TENANTS ||--o{ FINANCIAL_TRANSACTIONS : owns
    TENANTS ||--o{ BUDGETS : owns
    ACCOUNTS ||--o{ FINANCIAL_TRANSACTIONS : records
    CATEGORIES ||--o{ FINANCIAL_TRANSACTIONS : classifies
    CATEGORIES ||--o{ BUDGETS : limits

    TENANTS {
        binary16 id PK
        varchar name
        datetime created_at
        varchar status
    }
    USERS {
        binary16 id PK
        binary16 tenant_id FK
        varchar name
        varchar email UK
        varchar password_hash
        varchar status
        varchar role
        datetime created_at
    }
    ACCOUNTS {
        binary16 id PK
        binary16 tenant_id FK
        varchar name
        varchar type
        char currency
        decimal initial_balance
        decimal current_balance
        varchar status
        datetime created_at
    }
    CATEGORIES {
        binary16 id PK
        binary16 tenant_id FK
        varchar name
        varchar type
        bit active
        datetime created_at
    }
    FINANCIAL_TRANSACTIONS {
        binary16 id PK
        binary16 tenant_id FK
        binary16 account_id FK
        binary16 category_id FK
        varchar type
        decimal amount
        varchar description
        date transaction_date
        datetime created_at
    }
    BUDGETS {
        binary16 id PK
        binary16 tenant_id FK
        binary16 category_id FK
        date budget_month
        decimal limit_amount
        bit active
        datetime created_at
    }
```

### 7.2 Tables et contraintes

| Table | Champs importants | Contraintes |
|---|---|---|
| `tenants` | id, name, created_at, status | PK id |
| `users` | tenant_id, name, email, password_hash, status, role | PK id, email unique, FK tenant nullable |
| `accounts` | tenant_id, name, type, currency, initial_balance, current_balance, status | FK tenant |
| `categories` | tenant_id nullable, name, type, active | FK tenant nullable |
| `financial_transactions` | tenant_id, account_id, category_id, type, amount, transaction_date | FK tenant, account, category |
| `budgets` | tenant_id, category_id, budget_month, limit_amount, active | FK tenant/category, unique tenant + category + month |

Les identifiants sont stockés en `BINARY(16)`. Les montants utilisent `DECIMAL(19,2)`. La table technique `flyway_schema_history` est créée et gérée par Flyway, et n'est pas une table métier.

### 7.3 Relations et règles

- Un tenant possède plusieurs utilisateurs, comptes, transactions et budgets.
- Une transaction référence un tenant, un compte et une catégorie.
- Un budget référence un tenant et une catégorie.
- Une catégorie peut être globale (`tenant_id IS NULL`) ou personnalisée à un tenant.
- La contrainte unique de budget interdit deux budgets pour le même tenant, catégorie et mois.
- Le mois de budget est représenté par le premier jour du mois.

## 8. Migrations et configuration

Le dépôt contient actuellement :

- `../../src/main/resources/db/migration/V1__initial_schema.sql`
- `spring.jpa.hibernate.ddl-auto=validate` en production : Hibernate valide le schéma, il ne doit pas le créer ou le modifier.
- Flyway est activé pour la production.
- Le profil de production utilise des variables d'environnement pour la connexion DB.
- `../../render.yaml` et `Dockerfile` définissent le déploiement.

Toute évolution de structure doit être ajoutée dans une nouvelle migration versionnée (par exemple `V2__add_new_feature.sql`). Ne pas modifier une migration déjà appliquée sur une base partagée ou de production.

## 9. Déploiement et exécution

### Déploiement observé

- Docker pour construire/exécuter le backend.
- Render pour héberger le service API.
- MySQL distant chez Aiven dans la configuration de déploiement connue.
- Variables d'environnement pour les paramètres DB et les secrets JWT / initialisation admin.

Les noms et valeurs sensibles ne doivent jamais être copiés dans la documentation ou committés. Utiliser les variables configurées dans Render.

### En local (Windows PowerShell)

Vérifier les outils :

```powershell
java --version
.\mvnw.cmd --version
```

Compiler et vérifier :

```powershell
.\mvnw.cmd clean verify
```

Lancer avec le profil local, après configuration des variables DB nécessaires :

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

L'application utilise le port défini par la configuration Spring (8080 par défaut si aucun remplacement n'est fourni).

## 10. État du projet et points de vigilance

### Présent dans le code

- [x] Application Spring Boot et organisation modulaire.
- [x] Inscription tenant et création du propriétaire.
- [x] Connexion et émission JWT.
- [x] Utilisateurs et rôles.
- [x] Administration de tenants par SUPER_ADMIN.
- [x] Comptes financiers.
- [x] Catégories.
- [x] Transactions et mise à jour de solde.
- [x] Budgets.
- [x] Dashboard mensuel.
- [x] Rapport de flux de trésorerie.
- [x] Migration initiale Flyway.
- [x] Docker et configuration Render.

Cette liste confirme la présence du code, pas une validation exhaustive de tous les scénarios en production.

### Points à corriger ou confirmer

1. **Expiration JWT :** dans `JwtService.generateToken`, une expiration à 2 heures est calculée puis immédiatement remplacée par une expiration à 15 minutes. Vérifier aussi que le champ `expiresIn` de la réponse de login reflète la durée réellement signée dans le JWT. Une seule valeur de configuration doit piloter les deux.
2. **Tests automatisés :** l'arborescence de cette révision ne contient pas de `src/test`. Le dépôt ne permet donc pas de confirmer des tests automatisés versionnés dans cette révision. Les validations Postman effectuées antérieurement sont des tests manuels distincts.
3. **CI GitHub Actions :** aucun workflow `.github/workflows` n'apparaît dans l'arborescence. Le déploiement Render ne constitue pas à lui seul un pipeline CI de tests.
4. **Permissions :** `RolePermissions` centralise des constantes, tandis que les contrôleurs portent aussi des annotations `@PreAuthorize`. Garder ces règles cohérentes et vérifier chaque rôle et chaque frontière tenant.
5. **Transactions financières :** le service met à jour le solde du compte lors de la création. Prévoir des tests de concurrence et garantir l'atomicité de la mise à jour du solde et de l'enregistrement de transaction.
6. **Abonnements SaaS :** les modules subscription, plans, facturation et paiements ne figurent pas dans le code actuel.
7. **Interfaces :** aucun frontend Web ou client Android n'est présent dans ce dépôt.

## 11. Roadmap recommandée

1. Corriger et centraliser la durée JWT, puis vérifier la réponse login.
2. Ajouter les tests automatisés essentiels (services métier, contrôleurs, sécurité et isolation tenant).
3. Mettre en place une CI GitHub Actions qui exécute `mvnw clean verify`.
4. Renforcer les règles de concurrence et d'intégrité des transactions financières.
5. Compléter la gestion des utilisateurs et les permissions selon les besoins réels.
6. Développer les interfaces Web et Android comme clients de l'API.
7. Ajouter les modules SaaS : plans, abonnements, quotas et facturation.
8. Compléter l'observabilité, les sauvegardes et les procédures opérationnelles.

## 12. Méthode de développement

Une fonctionnalité se termine avant de commencer la suivante. Definition of Done adaptée au projet :

1. Comprendre le besoin et les règles métier.
2. Vérifier le modèle Domain et la migration SQL.
3. Développer le Repository si nécessaire.
4. Développer le Service.
5. Développer le Controller et les DTO.
6. Ajouter les validations et la gestion des erreurs.
7. Vérifier l'autorisation et l'isolation tenant.
8. Exécuter le build et les tests disponibles.
9. Valider manuellement les scénarios Postman.
10. Documenter les décisions et le résultat.

---

**Référence du code :** branche `main`, commit `7f8562320eddbe67aedfbd51d40e736507fa1bb1`.
