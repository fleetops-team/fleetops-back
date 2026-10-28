# FleetOps — Backend

API REST de gestion de flotte et de livraisons, développée dans le cadre d'un projet universitaire.

## Technologies

- Java 17
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven
- Docker Compose
- JUnit 5 et Mockito

## Présentation

FleetOps permet de gérer les clients, les commandes, les livraisons, les chauffeurs, les véhicules et les incidents liés aux livraisons.

Le backend suit une architecture en couches :

`Controller → Service → Repository → PostgreSQL`

Les échanges avec le frontend Angular s'effectuent via des API REST et des DTO.

## État d'avancement

| Module | Responsable | Statut |
|---|---|---|
| Customer | Yousra | CRUD développé et testé |
| Order | Adam | CRUD développé, règles de transition de statut et validations implémentés ; tests unitaires, contrôleur et intégration |
| Delivery | Aya | Structure et TODO préparés |
| Driver | Diarra | Structure et TODO préparés |
| Vehicle | Diarra | Structure et TODO préparés |
| Incident | Yousra | Structure et TODO préparés |

La répartition détaillée est disponible dans [BACKEND_TASKS.md](BACKEND_TASKS.md).

## Installation

### Prérequis

- JDK 17
- Maven
- Docker Desktop

### Cloner le dépôt

```bash
git clone https://github.com/fleetops-team/fleetops-back.git
cd fleetops-back
```

### Configuration

Consulter `.env.example` pour les variables d'environnement et `src/main/resources/application.properties` pour la configuration Spring Boot.

Configurer les identifiants PostgreSQL nécessaires avant de démarrer l'application.

### Démarrer PostgreSQL

```bash
docker compose up -d
```

### Exécuter le backend

```bash
mvn spring-boot:run
```

### Exécuter les tests

```bash
mvn clean test
```

La suite complète de tests comprend 47 tests réussis, incluant les tests Customer et Order ainsi qu’un test d’intégration HTTP.

## Structure du projet

```text
src/
├── main/
│   ├── java/com/fleetops/
│   │   ├── common/exception/
│   │   ├── customer/
│   │   ├── order/
│   │   ├── delivery/
│   │   ├── driver/
│   │   ├── vehicle/
│   │   └── incident/
│   └── resources/
└── test/java/com/fleetops/
    ├── customer/

    └── order/
```

Chaque module métier suit l'organisation :

- `controller` : endpoints REST
- `dto` : données d'entrée et de sortie
- `entity` : entités JPA
- `repository` : accès aux données
- `service` : logique métier

## API REST

### Customer — Fonctionnalité développée

Base URL : `/api/customers`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/customers` | Lister les clients |
| GET | `/api/customers/{id}` | Consulter un client |
| POST | `/api/customers` | Créer un client |
| PUT | `/api/customers/{id}` | Modifier un client |
| DELETE | `/api/customers/{id}` | Supprimer un client |

Un fichier `customer-test.http` est disponible pour tester les requêtes HTTP.

Les API des autres modules seront documentées au fur et à mesure de leur implémentation.

## Base de données

La base PostgreSQL contient les données métier de FleetOps.

Le dossier `database/` contient les scripts SQL du projet :

- `schema.sql`
- `data.sql`

### Base de test pour l’intégration

Le test `OrderIntegrationTest` utilise une base PostgreSQL dédiée nommée `fleetops_test`, accessible sur le port `5433`.

La base doit exister et son schéma doit être initialisé avant l’exécution des tests. La propriété `spring.jpa.hibernate.ddl-auto=validate` vérifie le schéma existant sans créer les tables.

Pour une nouvelle installation, créer une base vide `fleetops_test`, puis initialiser son schéma avec `database/schema.sql` après avoir vérifié sa compatibilité avec les entités JPA présentes. Ce script utilise des instructions `CREATE TABLE` classiques : ne pas le réexécuter sur une base déjà initialisée.

Le fichier `database/data.sql` contient des données de démonstration. Il n’est pas nécessaire pour lancer la suite automatisée de tests.

## Tests

Le projet utilise JUnit 5, Mockito et les outils de test Spring.

Tests actuellement validés :

- `CustomerServiceTest` : 7 tests
- `CustomerControllerTest` : 8 tests

**Total actuel : 47 tests réussis (tests unitaires, contrôleur et intégration).**

Les tests du module Order couvrent les opérations CRUD, les validations des requêtes, les transitions de statut, les erreurs métier et un test d’intégration HTTP avec vérification de la persistance en base de données.

## Utilisation de l'intelligence artificielle

Le projet intègre une démarche de développement assisté par IA.

### Skill IA — Spring Backend Feature

Fichier :

`.agents/skills/spring-backend-feature/SKILL.md`

Ce Skill définit les conventions à respecter pour développer une fonctionnalité backend Spring Boot : architecture, DTO, validation, gestion des erreurs et tests.

Le module Incident est prévu comme cas d'utilisation du Skill.

### Bilan de l'utilisation de l'IA

À compléter après utilisation effective du Skill :

- Outil IA utilisé
- Fonctionnalités générées ou assistées
- Prompts et instructions utilisés
- Vérifications et corrections humaines
- Tests réalisés
- Avantages et limites observés

## Organisation GitHub

Chaque membre travaille sur une branche dédiée, puis propose une Pull Request vers `main`.

Les modifications doivent être compilées et testées avant leur fusion.

## Équipe

- Yousra — Customer, Incident, Skill IA
- Adam — Order
- Aya — Delivery
- Diarra — Driver et Vehicle

## État du projet

Projet en cours de développement.

**Date limite de livraison : 30 octobre 2026.**
