# FleetOps — Backend

API REST de gestion logistique, de flotte et de livraisons, développée dans le cadre d'un projet universitaire.

## 1. Technologies

- Java 17
- Spring Boot 3.1.3
- Spring Data JPA / Hibernate
- PostgreSQL 16 avec Docker Compose
- Maven
- Jakarta Validation
- JUnit 5, Mockito et MockMvc
- Testcontainers avec PostgreSQL pour les tests d'intégration
- Angular pour le frontend, dans un dépôt séparé

## 2. Présentation

FleetOps permet de gérer les clients, les commandes, les livraisons, les chauffeurs, les véhicules et les incidents logistiques.

Le backend suit une architecture en couches :

`Controller → Service → Repository → PostgreSQL`

Chaque module métier utilise des DTO pour les échanges REST, des entités JPA pour la persistance et des Services pour les règles métier.

## 3. État d'avancement

| Module | Responsable | État |
|---|---|---|
| Customer | Yousra | CRUD développé et testé |
| Order | Adam | CRUD, statuts, validations et tests |
| Delivery | Aya | Création, affectation, suivi, règles métier et tests |
| Driver | Diarra | CRUD, disponibilité et tests |
| Vehicle | Diarra | CRUD, statuts et tests |
| Incident | Yousra | CRUD, suivi des incidents et tests |

Les six modules disposent de Controllers, DTO, entités, Repositories et Services.

**Dernière validation : 186 tests réussis, 0 échec, 0 erreur, 0 test ignoré.**

La répartition détaillée est disponible dans [BACKEND_TASKS.md](BACKEND_TASKS.md).

## 4. Installation

### Prérequis

- JDK 17
- Maven
- Docker Desktop avec Docker Compose
- Git

### Cloner le dépôt

```bash
git clone https://github.com/fleetops-team/fleetops-back.git
cd fleetops-back
```

### Configuration

Créer un fichier `.env` à partir de `.env.example` :

```bash
cp .env.example .env
```

Renseigner les variables de connexion PostgreSQL demandées par le projet, notamment :

- `DATABASE_NAME`
- `DATABASE_USER`
- `DATABASE_PASSWORD`

Vérifier également la configuration Spring Boot dans `src/main/resources/application.properties` et son adéquation avec les identifiants PostgreSQL.

Le fichier `.env` contient des informations locales et ne doit pas être commité.

### Démarrer PostgreSQL

```bash
docker compose up -d
```

Docker Compose utilise PostgreSQL 16 avec le port hôte `5433`, redirigé vers le port `5432` du conteneur.

Lors de la première initialisation d'un volume PostgreSQL vide, les scripts suivants sont exécutés automatiquement :

1. `database/schema.sql` — création des tables et contraintes.
2. `database/data.sql` — insertion des données de démonstration.

Les scripts ont été validés sur un conteneur PostgreSQL temporaire : 12 tables et 30 enregistrements de démonstration.

**Important :** ces scripts d'initialisation ne sont pas rejoués automatiquement lorsque le volume PostgreSQL contient déjà une base initialisée. Ne pas supprimer un volume contenant des données à conserver.

### Exécuter le backend

```bash
mvn spring-boot:run
```

Le serveur expose les endpoints REST sous `/api`.

### Exécuter les tests

```bash
mvn clean test
```

Les tests d'intégration PostgreSQL utilisent Testcontainers et des bases temporaires isolées. Docker doit être disponible, mais il n'est pas nécessaire de créer manuellement une base `fleetops_test` dans le conteneur principal.

## 5. Structure du projet

```text
fleetops-back/
├── .agents/
│   └── skills/
│       └── spring-backend-feature/
│           └── SKILL.md
├── database/
│   ├── schema.sql
│   └── data.sql
├── src/
│   ├── main/
│   │   ├── java/com/fleetops/
│   │   │   ├── common/exception/
│   │   │   ├── customer/
│   │   │   ├── order/
│   │   │   ├── delivery/
│   │   │   ├── driver/
│   │   │   ├── vehicle/
│   │   │   └── incident/
│   │   └── resources/
│   └── test/java/com/fleetops/
│       ├── customer/
│       ├── order/
│       ├── delivery/
│       ├── driver/
│       ├── vehicle/
│       ├── incident/
│       └── integration/
├── docker-compose.yml
├── pom.xml
├── README.md
└── BACKEND_TASKS.md
```

Chaque module métier est organisé autour de cinq composants :

- `controller` : endpoints REST et réponses HTTP.
- `dto` : objets de requête et de réponse, notamment des Java Records.
- `entity` : entités JPA.
- `repository` : accès aux données.
- `service` : logique métier et règles de gestion.

## 6. API REST

### Customer

Base URL : `/api/customers`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/customers` | Lister les clients |
| GET | `/api/customers/{id}` | Consulter un client |
| POST | `/api/customers` | Créer un client |
| PUT | `/api/customers/{id}` | Modifier un client |
| DELETE | `/api/customers/{id}` | Supprimer un client |

### Order

Base URL : `/api/orders`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/orders` | Lister les commandes |
| GET | `/api/orders/{id}` | Consulter une commande |
| POST | `/api/orders` | Créer une commande |
| PUT | `/api/orders/{id}` | Modifier une commande |
| PATCH | `/api/orders/{id}/status` | Modifier le statut |
| DELETE | `/api/orders/{id}` | Supprimer une commande si autorisé |

Statuts : `PENDING`, `CONFIRMED`, `CANCELLED`.

Transitions autorisées :

- `PENDING → CONFIRMED`
- `PENDING → CANCELLED`
- `CONFIRMED → CANCELLED`

Une commande annulée ne peut pas être réactivée. Une commande associée à une livraison ne peut pas être supprimée.

Les conflits métier sont signalés par une réponse HTTP `409 Conflict`.

### Delivery

Base URL : `/api/deliveries`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/deliveries` | Lister les livraisons |
| GET | `/api/deliveries/{id}` | Consulter une livraison |
| POST | `/api/deliveries` | Créer une livraison |
| PUT | `/api/deliveries/{id}` | Modifier une livraison |
| PUT | `/api/deliveries/{id}/assignment` | Affecter chauffeur et véhicule |
| PATCH | `/api/deliveries/{id}/status` | Modifier le statut |
| DELETE | `/api/deliveries/{id}` | Supprimer une livraison si autorisé |

Règles métier principales :

- Vérification de l'existence de la commande.
- Vérification de la confirmation de la commande.
- Contrôle de l'unicité de la livraison par commande.
- Vérification de la disponibilité des chauffeurs et véhicules.
- Détection des conflits de créneaux horaires.
- Contrôle des transitions de statut.
- Interdiction de supprimer une livraison en cours ou livrée.
- Interdiction de supprimer une livraison associée à une tournée.

La vérification de l'association à une tournée est réalisée par `DeliveryRepository.existsInRoute()`, qui interroge la table `route_stops`.

Cette requête a été validée par un test d'intégration PostgreSQL avec Testcontainers.

### Driver

Base URL : `/api/drivers`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/drivers` | Lister les chauffeurs actifs |
| GET | `/api/drivers/available` | Lister les chauffeurs disponibles |
| GET | `/api/drivers/{id}` | Consulter un chauffeur |
| POST | `/api/drivers` | Créer un chauffeur |
| PUT | `/api/drivers/{id}` | Modifier un chauffeur |
| PATCH | `/api/drivers/{id}/availability` | Modifier sa disponibilité |
| DELETE | `/api/drivers/{id}` | Désactiver un chauffeur |

### Vehicle

Base URL : `/api/vehicles`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/vehicles` | Lister les véhicules actifs |
| GET | `/api/vehicles/available` | Lister les véhicules disponibles |
| GET | `/api/vehicles/{id}` | Consulter un véhicule |
| POST | `/api/vehicles` | Créer un véhicule |
| PUT | `/api/vehicles/{id}` | Modifier un véhicule |
| PATCH | `/api/vehicles/{id}/status` | Modifier son statut |
| DELETE | `/api/vehicles/{id}` | Désactiver un véhicule |

Les suppressions Driver et Vehicle sont logiques afin de préserver les références historiques.

### Incident

Base URL : `/api/incidents`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/incidents` | Lister les incidents |
| GET | `/api/incidents/{id}` | Consulter un incident |
| GET | `/api/incidents/route/{routeId}` | Lister les incidents d'une tournée |
| GET | `/api/incidents/status/{status}` | Filtrer par statut |
| POST | `/api/incidents` | Déclarer un incident |
| PUT | `/api/incidents/{id}` | Modifier un incident |
| DELETE | `/api/incidents/{id}` | Supprimer un incident |

Statuts : `OPEN`, `IN_PROGRESS`, `RESOLVED`.

Le module gère les transitions autorisées et renseigne la date de résolution lorsque l'incident est résolu.

## 7. Gestion des erreurs

Les erreurs sont centralisées dans `GlobalExceptionHandler`.

| Situation | HTTP |
|---|---|
| Requête ou champ invalide | 400 Bad Request |
| Ressource inexistante | 404 Not Found |
| Conflit métier ou doublon | 409 Conflict |
| Création réussie | 201 Created |
| Lecture ou modification réussie | 200 OK |
| Suppression réussie | 204 No Content |

Les règles métier sont implémentées dans les Services et non dans les Controllers.

## 8. Base de données

Les scripts SQL sont disponibles dans `database/`.

Le schéma comprend 12 tables :

- `roles`
- `users`
- `customers`
- `addresses`
- `orders`
- `order_items`
- `vehicles`
- `drivers`
- `deliveries`
- `routes`
- `route_stops`
- `incidents`

Les clés étrangères et les contraintes assurent la cohérence des relations.

Les tables `routes` et `route_stops` sont présentes dans le schéma, mais une API complète de gestion et d'optimisation des tournées n'est pas implémentée dans les six modules REST documentés.

Les tables `roles` et `users` existent également, sans constituer à elles seules une authentification JWT opérationnelle.

Les données de démonstration ne doivent pas être utilisées comme données ou identifiants de production.

## 9. Tests

Le projet utilise JUnit 5, Mockito, MockMvc, Spring Boot Test et Testcontainers.

Les tests couvrent notamment :

- Les opérations CRUD.
- Les validations Jakarta.
- Les codes HTTP et les erreurs métier.
- Les transitions de statut.
- Les relations entre ressources.
- La disponibilité des chauffeurs et véhicules.
- Les conflits de planification.
- Les suppressions interdites.
- La persistance et les requêtes PostgreSQL.

Tests d'intégration identifiés :

- `OrderIntegrationTest`
- `DriverVehicleIntegrationTest`
- `IncidentIntegrationTest`
- `DeliveryRepositoryIntegrationTest`

Le dernier test vérifie qu'une livraison est correctement détectée comme associée ou non à une tournée.

**Dernière exécution complète validée le 30 octobre 2026 :**

```text
Tests run: 186, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Commande :

```bash
mvn clean test
```
## Documentation Swagger / OpenAPI

Le backend utilise Springdoc OpenAPI pour générer automatiquement la documentation interactive des endpoints REST.

Après le démarrage de Spring Boot, la documentation est accessible aux adresses suivantes :

- Swagger UI : `http://localhost:8080/swagger-ui/index.html`
- Spécification OpenAPI : `http://localhost:8080/v3/api-docs`

Swagger permet de consulter les routes disponibles, les méthodes HTTP, les paramètres et les schémas des requêtes et réponses.

## Intégration continue — GitHub Actions

Le projet dispose d'un workflow d'intégration continue défini dans `.github/workflows/backend-ci.yml`.

Le workflow est déclenché automatiquement lors :

- D'un push sur la branche `main`.
- D'une Pull Request vers `main`.

Il utilise Java 17 (Temurin) et exécute la commande `mvn -B clean test`.

Les tests sont exécutés sur un environnement GitHub Actions Ubuntu avec les services nécessaires aux tests d'intégration.

**Résultat :** workflow GitHub Actions exécuté avec succès le 30 octobre 2026.

Le pipeline valide automatiquement les tests du backend avant la poursuite du développement. Aucun déploiement automatique en production n'est configuré.

## 10. Utilisation de l'intelligence artificielle

### Skill IA — Spring Backend Feature

Le projet contient le fichier :

`.agents/skills/spring-backend-feature/SKILL.md`

Ce Skill décrit une procédure de développement d'une fonctionnalité Spring Boot, notamment :

- L'organisation Controller, Service, Repository.
- La création de DTO et d'entités.
- Les validations.
- Les exceptions et les codes HTTP.
- Les règles métier.
- Les tests et les vérifications avant intégration.

Il s'agit d'un **Skill d'assistance au développement**, et non d'un moteur d'intelligence artificielle utilisé par les clients de l'application.

### Utilisation documentée

Pour les modules Driver et Vehicle, un assistant IA Claude a été utilisé avec le Skill et le module Customer comme références.

Les développements assistés ont notamment porté sur les entités, DTO, Repositories, Services, Controllers et tests.

Les résultats ont été relus et vérifiés par des tests Maven.

Pour les autres modules, les détails des outils, prompts et interventions humaines pourront être ajoutés par les membres concernés afin de constituer un bilan d'utilisation de l'IA vérifiable.

### Utilisation pratique du Skill avec GitHub Copilot

Le 30 octobre 2026, nous avons utilisé le Skill personnalisé `spring-backend-feature` avec GitHub Copilot dans VS Code pour effectuer une revue du module Customer de FleetOps.

L'assistant IA a reçu l'instruction de lire et d'appliquer le fichier `.agents/skills/spring-backend-feature/SKILL.md`, puis de vérifier le module Customer en respectant les conventions définies.

**Vérifications effectuées :**
- Architecture Spring Boot en couches.
- Conventions REST et utilisation des DTO.
- Validations des requêtes.
- Règles métier de suppression des clients.
- Gestion des exceptions et codes HTTP.
- Tests unitaires et tests des Controllers.

**Résultats :**
- Architecture et conventions REST globalement conformes.
- 22 tests ciblés réussis sous Java 17.
- Deux améliorations identifiées : limiter la longueur des emails à 150 caractères et compléter les tests de consultation des clients.
- Aucun fichier source modifié pendant cette revue.

**Conclusion :** cette utilisation concrète démontre comment un Skill personnalisé permet de guider un assistant IA pour analyser une fonctionnalité backend, identifier des améliorations et vérifier le respect des conventions du projet.

### Justification de l'utilisation de l'IA

Nous avons choisi d'utiliser un assistant IA avec un Skill personnalisé afin d'encadrer le développement de certaines fonctionnalités backend de FleetOps.

Le Skill `spring-backend-feature` formalise les conventions techniques du projet : architecture en couches, utilisation des DTO, validation des requêtes, gestion des exceptions et tests automatisés.

L'objectif est de faciliter le développement tout en maintenant une structure cohérente entre les différents modules réalisés par les membres de l'équipe.

### Retour d'expérience et conclusions

L'utilisation d'un Skill permet de fournir à l'assistant IA des instructions adaptées au contexte technique du projet, plutôt que de répéter les mêmes conventions dans chaque demande.

Cette approche ne remplace cependant pas la validation humaine. Le code proposé doit être relu, confronté aux règles métier et vérifié par des tests unitaires et d'intégration.

Nous retenons que l'IA constitue un outil d'assistance au développement, tandis que la responsabilité de la qualité, de la sécurité et du bon fonctionnement de l'application reste à l'équipe.

## 11. Organisation GitHub

Le projet utilise un dépôt backend distinct du frontend Angular.

Chaque membre travaille sur une branche dédiée, puis soumet une Pull Request vers `main`.

Les modifications sont relues et testées avant fusion.

## 12. Équipe

| Membre | Responsabilités backend |
|---|---|
| Yousra | Customer, Incident, Skill IA |
| Adam | Order |
| Aya | Delivery |
| Diarra | Driver, Vehicle |

## 13. Limites et évolutions possibles

Les fonctionnalités suivantes ne sont pas présentées comme opérationnelles dans cette version :

- Authentification et autorisation JWT.
- API complète de gestion des tournées.
- Optimisation automatique des itinéraires.
- Notifications.

Elles peuvent constituer des évolutions ultérieures, sous réserve des priorités et du périmètre du projet.
