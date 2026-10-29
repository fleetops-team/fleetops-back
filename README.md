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
| Order | Adam | CRUD développé, règles de transition de statut, validations et tests unitaires, contrôleur et intégration |
| Delivery | Aya | Structure et TODO préparés |
| Driver | Diarra | CRUD développé et testé |
| Vehicle | Diarra | CRUD développé et testé |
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

Le projet dispose de 72 tests (unitaires, contrôleurs et intégration) validés avec Java 17. Les tests d'intégration utilisent une base H2 en mémoire et ne nécessitent pas Docker.
La dernière exécution validée de la suite complète comprend **47 tests réussis, 0 échec et 0 erreur**, incluant les tests Customer et Order ainsi qu'un test d'intégration HTTP.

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

Chaque module métier suit l'organisation suivante :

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

### Driver — Fonctionnalité développée

Base URL : /api/drivers

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | /api/drivers | Lister les chauffeurs actifs |
| GET | /api/drivers/available | Lister les chauffeurs disponibles |
| GET | /api/drivers/{id} | Consulter un chauffeur |
| POST | /api/drivers | Créer un chauffeur |
| PUT | /api/drivers/{id} | Modifier un chauffeur |
| PATCH | /api/drivers/{id}/availability | Modifier la disponibilité |
| DELETE | /api/drivers/{id} | Supprimer un chauffeur (suppression logique) |

### Vehicle — Fonctionnalité développée

Base URL : /api/vehicles

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | /api/vehicles | Lister les véhicules actifs |
| GET | /api/vehicles/available | Lister les véhicules disponibles |
| GET | /api/vehicles/{id} | Consulter un véhicule |
| POST | /api/vehicles | Créer un véhicule |
| PUT | /api/vehicles/{id} | Modifier un véhicule |
| PATCH | /api/vehicles/{id}/status | Modifier le statut (AVAILABLE, IN_USE, MAINTENANCE) |
| DELETE | /api/vehicles/{id} | Supprimer un véhicule (suppression logique) |

Règles communes : un permis (Driver) ou une immatriculation (Vehicle) déjà utilisé retourne une erreur 409. Une ressource introuvable ou supprimée retourne une erreur 404. La suppression met le champ active à false afin de préserver les routes existantes.
### Order — Fonctionnalité développée

Base URL : `/api/orders`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/orders` | Lister les commandes |
| GET | `/api/orders/{id}` | Consulter une commande |
| POST | `/api/orders` | Créer une commande |
| PUT | `/api/orders/{id}` | Modifier une commande |
| PATCH | `/api/orders/{id}/status` | Modifier le statut d'une commande |
| DELETE | `/api/orders/{id}` | Supprimer une commande selon les règles métier |

Le module Order comprend la validation des requêtes, la vérification de l'existence du client associé, la gestion des transitions de statut et le contrôle de la suppression des commandes liées à une livraison.

Les transitions de statut autorisées sont :

- `PENDING` → `CONFIRMED`
- `PENDING` → `CANCELLED`
- `CONFIRMED` → `CANCELLED`

Une commande `CANCELLED` ne peut pas être réactivée. Une commande liée à une livraison ne peut pas être supprimée.

Les API des autres modules seront documentées au fur et à mesure de leur implémentation.

## Base de données

La base PostgreSQL contient les données métier de FleetOps.

Le dossier `database/` contient les scripts SQL du projet :

- `schema.sql`
- `data.sql`

### Base de test pour l'intégration

Le test `OrderIntegrationTest` utilise une base PostgreSQL dédiée nommée `fleetops_test`, accessible sur le port `5433`.

La base doit exister et son schéma doit être initialisé avant l'exécution des tests. La propriété `spring.jpa.hibernate.ddl-auto=validate` vérifie le schéma existant sans créer les tables.

Pour une nouvelle installation, créer une base vide `fleetops_test`, puis initialiser son schéma avec `database/schema.sql` après avoir vérifié sa compatibilité avec les entités JPA présentes.

Ce script utilise des instructions `CREATE TABLE` classiques : ne pas le réexécuter sur une base déjà initialisée.

Le fichier `database/data.sql` contient des données de démonstration. Il n'est pas nécessaire pour lancer la suite automatisée de tests.

## Tests

Le projet utilise JUnit 5, Mockito et les outils de test Spring.

### Tests actuellement validés

| Classe de test | Nombre de tests |
|---|---:|
| `CustomerServiceTest` | 7 |
| `CustomerControllerTest` | 8 |
| `OrderServiceTest` | 16 |
| `OrderControllerTest` | 15 |
| `OrderIntegrationTest` | 1 |
| **Total** | **47** |

**Résultat de la dernière exécution : 47 tests réussis, 0 échec et 0 erreur.**

Les tests du module Order couvrent les opérations CRUD, les validations des requêtes, les transitions de statut, les erreurs métier et la persistance en base de données via HTTP.

Pour exécuter l'ensemble des tests :

```bash
mvn clean test
```

Le test d'intégration nécessite une base PostgreSQL `fleetops_test` correctement initialisée.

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

### Modules Driver et Vehicle (Diarra)

Outil utilisé : Claude (assistant IA). Le contenu du Skill spring-backend-feature et les fichiers du module Customer lui ont été fournis comme référence.

Fonctionnalités assistées : entités, repositories, DTO (records avec Jakarta Validation), services, contrôleurs REST, tests unitaires (JUnit 5, Mockito, MockMvc) et test d'intégration (H2).

Conventions du Skill appliquées : architecture en couches, DTO sans exposition des entités JPA, réutilisation de ResourceNotFoundException et de GlobalExceptionHandler, codes HTTP REST, tests de réussite et d'erreur, exécution de mvn test avant chaque commit.

Vérifications humaines : alignement des entités sur schema.sql, exécution des 72 tests, relecture du code, ajout de DuplicateResourceException et d'un handler 409 dans le package common.

Limites observées : Java 25 incompatible avec Mockito (Java 17 requis) ; les tests d'intégration utilisent H2 et non PostgreSQL, donc le démarrage complet avec PostgreSQL doit être validé séparément.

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
