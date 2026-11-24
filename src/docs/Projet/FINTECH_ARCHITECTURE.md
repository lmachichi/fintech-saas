# FINTECH SaaS — Architecture et documentation du projet

**Version de la documentation :** 1.0  
**Langage backend :** Java 25  
**Framework :** Spring Boot 4.1.x  
**Architecture :** Monolithe modulaire  
**Base de données :** MySQL  
**État :** Modules de base et Admin développés ; module financier à construire.

---

# 1. Présentation du projet

FINTECH SaaS est une application de gestion financière destinée à plusieurs entreprises.

Chaque entreprise peut disposer de ses propres utilisateurs et gérer ses données financières de manière isolée.

L'objectif est de construire une plateforme SaaS avec :
- Une authentification sécurisée.
- Une gestion multi-entreprises.
- Des rôles et permissions.
- Une gestion des comptes financiers.
- Une gestion des revenus et dépenses.
- Un suivi des transactions.
- Un tableau de bord financier.
- Des abonnements gratuits et payants.

Le projet est également un support d'apprentissage approfondi de Java et Spring Boot.

# 2. Technologies utilisées

## Backend

| Technologie | Utilisation |
|---|---|
| Java 25 | Langage de programmation |
| Spring Boot 4.1.x | Framework backend |
| Maven | Gestion des dépendances et compilation |
| Spring Data JPA | Accès aux données |
| Hibernate | ORM |
| Spring Security | Authentification et autorisation |
| JWT | Authentification par token |
| BCrypt | Hachage des mots de passe |

## Base de données

- MySQL local avec XAMPP pour le développement.
- Aiven MySQL pour la production.

## Interfaces prévues

- Web : JavaScript Vanilla et Bootstrap.
- Android : Java et XML.

React et Kotlin ne font pas partie de la stack actuelle.

# 3. Architecture générale

Le projet utilise un **Monolithe Modulaire**.

Cela signifie que l'application est déployée comme une seule application Spring Boot, mais que son code est organisé en modules fonctionnels indépendants.

Chaque module possède une responsabilité précise.

Les modules principaux sont :

1. Admin
2. Auth
3. Common
4. Security
5. Tenants
6. Users

Les futurs modules financiers seront notamment :
- Accounts
- Categories
- Income
- Expenses
- Transactions
- Dashboard
- Subscriptions

## 3.1 Les couches de l'architecture

### API

Contient les contrôleurs REST et les DTO.

Responsabilités :
- Recevoir les requêtes HTTP.
- Lire les paramètres et le corps JSON.
- Valider les données entrantes.
- Appeler les services.
- Retourner les réponses HTTP.

### Application

Contient la logique applicative.

Responsabilités :
- Exécuter les opérations demandées.
- Coordonner les repositories.
- Appliquer les règles métier.
- Gérer les transactions applicatives.

### Domain

Contient les éléments centraux du métier.

Responsabilités :
- Représenter les entités.
- Définir les statuts et les rôles.
- Encapsuler les règles métier.

### Infrastructure

Contient les composants techniques nécessaires au fonctionnement du domaine.

Responsabilités :
- Accéder à la base de données.
- Fournir les implémentations techniques des repositories.
- Gérer certaines initialisations techniques.

# 4. Arborescence actuelle

```text
com.appsaaas.fintech
│
│   FintechApplication.java
│
├── admin
│   ├── api
│   │   ├── AdminTenantController.java
│   │   └── dto
│   │       ├── AdminTenantResponse.java
│   │       ├── AdminUserResponse.java
│   │       └── UpdateTenantStatusRequest.java
│   │
│   └── application
│       └── AdminTenantService.java
│
├── auth
│   ├── api
│   │   ├── AuthController.java
│   │   ├── LoginRequest.java
│   │   └── LoginResponse.java
│   │
│   └── application
│       ├── AuthService.java
│       ├── InvalidCredentialsException.java
│       └── JwtService.java
│
├── common
│   ├── api
│   │   └── GlobalExceptionHandler.java
│   │
│   └── config
│       ├── JwtAuthenticationConverter.java
│       ├── JwtConfig.java
│       ├── PasswordConfig.java
│       └── SecurityConfig.java
│
├── security
│   └── application
│       └── RolePermissions.java
│
├── tenants
│   ├── api
│   │   ├── CreateTenantRequest.java
│   │   ├── TenantController.java
│   │   └── TenantRegistrationResponse.java
│   │
│   ├── application
│   │   └── TenantService.java
│   │
│   ├── domain
│   │   ├── Tenant.java
│   │   └── TenantStatus.java
│   │
│   └── infrastructure
│       └── TenantRepository.java
│
└── users
    ├── api
    │   ├── CreateUserRequest.java
    │   ├── UserController.java
    │   └── UserResponse.java
    │
    ├── application
    │   └── UserService.java
    │
    ├── domain
    │   ├── User.java
    │   ├── UserRole.java
    │   └── UserStatus.java
    │
    └── infrastructure
        ├── SuperAdminInitializer.java
        └── UserRepository.java
```

# 5. Description des modules existants

## 5.1 FintechApplication

Classe principale de Spring Boot.

Elle démarre l'application et active le contexte Spring.

Elle constitue le point d'entrée de l'application.

## 5.2 Module Tenants

Le Tenant représente une entreprise inscrite sur la plateforme.

### tenants.domain

**Tenant.java**

Représente une entreprise.

Elle possède notamment :
- Un identifiant UUID.
- Un nom.
- Une date de création.
- Un statut.

**TenantStatus.java**

Définit les statuts possibles d'une entreprise :

- ACTIVE
- SUSPENDED
- INACTIVE

### tenants.api

**CreateTenantRequest.java**

DTO de réception des données nécessaires à la création d'une entreprise.

**TenantController.java**

Expose les endpoints HTTP liés aux opérations sur les entreprises.

**TenantRegistrationResponse.java**

DTO retourné après l'inscription d'une entreprise.

### tenants.application

**TenantService.java**

Contient la logique applicative de création et de gestion des entreprises.

La création d'une entreprise et de son premier utilisateur OWNER est réalisée de manière transactionnelle.

### tenants.infrastructure

**TenantRepository.java**

Repository Spring Data JPA permettant d'accéder aux données des entreprises.

## 5.3 Module Users

Le module Users gère les utilisateurs de la plateforme.

### users.domain

**User.java**

Représente un utilisateur.

**UserRole.java**

Définit les rôles de l'application :

- OWNER
- ADMIN
- USER
- SUPER_ADMIN

**UserStatus.java**

Représente le statut d'un utilisateur.

Les valeurs exactes et leurs règles métier doivent être vérifiées dans le code source.

### users.api

**CreateUserRequest.java**

DTO utilisé pour recevoir les informations de création d'un utilisateur.

**UserController.java**

Expose les opérations HTTP relatives aux utilisateurs.

**UserResponse.java**

DTO utilisé pour retourner les informations publiques d'un utilisateur, sans exposer son mot de passe ou son hash.

### users.application

**UserService.java**

Contient la logique applicative de gestion des utilisateurs.

### users.infrastructure

**UserRepository.java**

Accède aux données des utilisateurs via Spring Data JPA.

**SuperAdminInitializer.java**

Initialise le compte SUPER_ADMIN à partir de variables d'environnement et utilise BCrypt pour le mot de passe.

Le compte SUPER_ADMIN ne dépend pas d'un Tenant.

## 5.4 Module Auth

Le module Auth gère la connexion et la création du JWT.

### auth.api

**AuthController.java**

Expose l'endpoint de connexion.

**LoginRequest.java**

DTO contenant les informations nécessaires à la connexion.

**LoginResponse.java**

DTO contenant la réponse de connexion et le token JWT.

### auth.application

**AuthService.java**

Vérifie les identifiants et orchestre l'authentification.

**InvalidCredentialsException.java**

Exception utilisée lorsque les identifiants de connexion sont invalides.

**JwtService.java**

Gère la création et les opérations liées aux JWT.

### Fonctionnement général de l'authentification

1. Le client envoie son email et son mot de passe.
2. AuthController reçoit la requête.
3. AuthService vérifie les identifiants.
4. Le mot de passe est vérifié avec BCrypt.
5. JwtService génère un JWT.
6. Le client reçoit le token.

Le JWT contient notamment :
- sub : identifiant de l'utilisateur.
- tenantId : identifiant du Tenant pour un utilisateur rattaché à une entreprise.
- email.
- role.
- iat : date d'émission.
- exp : date d'expiration.

La durée d'expiration actuellement configurée est de 15 minutes.

Le SUPER_ADMIN ne possède pas de Tenant.

## 5.5 Module Common

Le module Common regroupe les composants techniques transversaux.

### common.api

**GlobalExceptionHandler.java**

Centralise la gestion des exceptions et leur transformation en réponses HTTP.

Les cas déjà pris en charge comprennent notamment :
- 400 Bad Request.
- 401 Unauthorized.
- 403 Forbidden.
- 404 Not Found.
- 409 Conflict.
- 500 Internal Server Error.

### common.config

**JwtAuthenticationConverter.java**

Convertit les informations de rôle contenues dans le JWT en autorités Spring Security.

Les rôles sont notamment préfixés par ROLE_.

**JwtConfig.java**

Contient la configuration liée au fonctionnement JWT.

**PasswordConfig.java**

Configure le mécanisme de hachage des mots de passe avec BCrypt.

**SecurityConfig.java**

Configure les règles globales de sécurité HTTP.

Les endpoints de connexion et d'inscription sont accessibles sans authentification. Les autres routes nécessitent une authentification, sauf exceptions explicitement configurées.

## 5.6 Module Security

### security.application

**RolePermissions.java**

Regroupe des éléments liés aux rôles et aux permissions.

La définition exacte des permissions doit être vérifiée dans le fichier source avant toute extension.

Le contrôle des accès utilise également Spring Security et des annotations comme @PreAuthorize.

# 6. Module Admin

Le module Admin permet au SUPER_ADMIN de gérer les entreprises et de consulter leurs utilisateurs.

## 6.1 Organisation

```text
admin
├── api
│   ├── AdminTenantController.java
│   └── dto
│       ├── AdminTenantResponse.java
│       ├── AdminUserResponse.java
│       └── UpdateTenantStatusRequest.java
│
└── application
    └── AdminTenantService.java
```

## 6.2 Classes

**AdminTenantController.java**

Reçoit les requêtes HTTP d'administration.

Les routes d'administration sont protégées par :

```java
@PreAuthorize("hasRole('SUPER_ADMIN')")
```

**AdminTenantService.java**

Contient la logique applicative de consultation des entreprises, consultation des utilisateurs et modification du statut d'un Tenant.

Il utilise notamment TenantRepository et UserRepository.

**AdminTenantResponse.java**

DTO de réponse pour les informations d'une entreprise.

Il expose notamment l'identifiant, le nom, la date de création et le statut.

**AdminUserResponse.java**

DTO de réponse pour les informations d'un utilisateur.

**UpdateTenantStatusRequest.java**

DTO de réception du nouveau statut.

Le champ status utilise @NotNull.

## 6.3 Endpoints Admin existants

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | /api/admin/tenants | Liste des entreprises |
| GET | /api/admin/tenants/{tenantId} | Détails d'une entreprise |
| GET | /api/admin/tenants/{tenantId}/users | Utilisateurs d'une entreprise |
| GET | /api/admin/users/{userId} | Détails d'un utilisateur |
| PATCH | /api/admin/tenants/{tenantId}/status | Modification du statut |

## 6.4 Validation manuelle de la modification du statut

La fonctionnalité PATCH a été validée avec Postman.

Tests réalisés :

| Scénario | Résultat |
|---|---|
| Passage à SUSPENDED | 200 OK |
| Passage à ACTIVE | 200 OK |
| Tenant inexistant | 404 Not Found |
| Statut absent | 400 Bad Request |
| Utilisateur non autorisé | 403 Forbidden |
| Vérification avec GET après modification | 200 OK |

Les tests ont confirmé que la modification est persistée en base de données.

Les tests automatisés ne sont pas prévus dans le workflow actuel. Les vérifications sont réalisées manuellement avec Postman.

# 7. Sécurité et multi-tenancy

L'application est conçue pour héberger plusieurs entreprises.

Chaque entreprise est représentée par un Tenant.

Les utilisateurs d'une entreprise sont associés à ce Tenant.

Le JWT permet d'identifier :
- L'utilisateur connecté.
- Son rôle.
- Son Tenant lorsqu'il appartient à une entreprise.

## Règle fondamentale

Un utilisateur d'une entreprise ne doit jamais pouvoir consulter ou modifier les données financières d'une autre entreprise.

Toutes les futures fonctionnalités financières doivent donc appliquer un contrôle d'appartenance au Tenant.

Il ne suffit pas de recevoir un accountId, incomeId ou expenseId depuis le client : le backend doit vérifier que la ressource appartient bien au Tenant de l'utilisateur authentifié.

Le SUPER_ADMIN peut effectuer des opérations globales d'administration, mais il ne doit pas être automatiquement traité comme un utilisateur financier ordinaire d'un Tenant.

# 8. Base de données et environnements

## Développement

Le profil dev utilise MySQL local avec XAMPP.

Base utilisée actuellement :

```text
fintech_db
```

## Production

Le profil prod utilise Aiven MySQL.

Les informations de connexion doivent être fournies par variables d'environnement.

Ne jamais placer de mot de passe ou de secret dans Git.

## Migration Tenant.status

La colonne status a été ajoutée manuellement à la table tenants dans la base locale.

Migration exécutée en local :

```sql
ALTER TABLE tenants
ADD COLUMN status VARCHAR(20) NULL;

UPDATE tenants
SET status = 'ACTIVE'
WHERE status IS NULL;

ALTER TABLE tenants
MODIFY COLUMN status VARCHAR(20)
NOT NULL DEFAULT 'ACTIVE';
```

**Attention :** la migration de production Aiven pour Tenant.status n'est pas encore réalisée.

Ne pas supposer que les schémas local et production sont identiques.

Toute migration de production devra être préparée, sauvegardée et validée explicitement.

# 9. Fonctionnalités futures : module financier

Le module financier est la prochaine grande étape du projet.

Les fonctionnalités suivantes ne sont pas encore considérées comme développées.

## 9.1 Accounts

Objectif : permettre à chaque entreprise de créer et gérer ses comptes financiers.

Exemples :
- Compte bancaire.
- Espèces.
- Compte courant.
- Épargne.

Première fonctionnalité à construire : création d'un compte financier.

Le modèle exact de l'entité Account reste à définir.

Il faudra notamment réfléchir :
- Au Tenant propriétaire du compte.
- Au nom du compte.
- Au type de compte.
- À la devise.
- Au solde initial.
- Au statut du compte.

Les champs définitifs devront être validés avant de créer l'entité.

## 9.2 Categories

Objectif : classer les opérations financières.

Exemples :
- Alimentation.
- Transport.
- Logement.
- Salaire.
- Vente.
- Services.

Les catégories devront distinguer au minimum les revenus et les dépenses.

## 9.3 Income

Objectif : enregistrer les revenus.

Chaque revenu devra être associé au Tenant et aux informations financières nécessaires.

## 9.4 Expenses

Objectif : enregistrer les dépenses.

Chaque dépense devra être associée au Tenant et aux informations financières nécessaires.

## 9.5 Transactions

Objectif : centraliser les opérations financières.

Le module devra permettre de consulter l'historique des opérations et de faire le lien entre les comptes et les mouvements financiers.

La conception devra éviter de compter deux fois une opération dans les soldes.

## 9.6 Dashboard

Objectif : afficher une synthèse financière.

Indicateurs envisagés :
- Solde total.
- Total des revenus.
- Total des dépenses.
- Évolution financière.
- Graphiques.
- Historique des transactions.

# 10. Abonnements SaaS

L'application doit évoluer vers un modèle d'abonnement.

Concepts envisagés :
- Plan gratuit.
- Plans payants.
- Limites d'utilisation.
- Fonctionnalités réservées aux abonnés.
- Gestion du cycle de vie des abonnements.

Le modèle de données et les règles métier restent à concevoir.

# 11. Interfaces utilisateur

## Web

Technologies prévues :
- JavaScript Vanilla.
- Bootstrap.

L'interface devra communiquer avec l'API REST.

## Android

Technologies prévues :
- Java.
- XML.

Kotlin n'est pas prévu dans la stack actuelle.

# 12. Déploiement et automatisation

Étapes futures :
- Préparer la configuration locale et production.
- Sécuriser les variables d'environnement.
- Configurer le déploiement cloud.
- Mettre en place GitHub Actions pour la compilation et les contrôles de livraison.
- Documenter les migrations de base de données.

Les tests automatisés ne font pas partie du workflow de développement actuel, conformément au choix du propriétaire du projet.

# 13. Méthode de développement et d'apprentissage

Chaque fonctionnalité doit être développée progressivement.

Workflow :

```text
Définition du besoin
        |
        v
Domain / Entity
        |
        v
Repository
        |
        v
Service
        |
        v
Controller
        |
        v
DTO et validation
        |
        v
Postman
        |
        v
Vérification MySQL
```

Pour chaque étape :
- Expliquer les concepts.
- Présenter le code.
- Expliquer les paramètres et les annotations.
- Vérifier le résultat.
- Attendre la validation avant de continuer.

Ne pas développer plusieurs fonctionnalités simultanément.

# 14. Roadmap générale

| Phase | Module | Objectif |
|---|---|---|
| 1 | Admin | Gestion et administration des entreprises |
| 2 | Accounts | Comptes financiers |
| 3 | Categories | Catégories de revenus et dépenses |
| 4 | Income | Revenus |
| 5 | Expenses | Dépenses |
| 6 | Transactions | Historique et mouvements |
| 7 | Dashboard | Statistiques et graphiques |
| 8 | Subscriptions | Abonnements SaaS |
| 9 | Web | Interface JavaScript et Bootstrap |
| 10 | Android | Application Java et XML |
| 11 | Deployment | Cloud et CI/CD |

# 15. Prochaine fonctionnalité

La prochaine fonctionnalité à développer est :

**Créer un compte financier (Account).**

Avant le développement, il faudra définir :
1. Le rôle du module Accounts.
2. La relation entre Account et Tenant.
3. Les champs de l'entité Account.
4. Les règles de validation.
5. Les rôles autorisés à créer un compte.
6. La structure des packages.

La première version doit rester simple, compréhensible et extensible.

---

# Fin de la documentation

Ce document décrit l'état connu du projet. Les détails non confirmés dans le code source devront être vérifiés avant toute modification architecturale.