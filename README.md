# FleetOps — Application de gestion logistique

**Projet académique réalisé dans le cadre du module Java — 2026**

FleetOps est une application web fullstack développée dans le cadre du **module Java**. Elle permet de centraliser et de simplifier la gestion des opérations logistiques d'une entreprise : clients, commandes, livraisons, chauffeurs, véhicules et incidents.

Le projet repose sur une architecture client-serveur, avec un backend développé en **Java 17, Spring Boot 3.1.3 et PostgreSQL 16**, et un frontend développé avec **Angular 20 et TypeScript**.

## Équipe du projet

| Membre | Responsabilités backend |
|---|---|
| Yousra Ameur | Customer, Incident, Skill IA |
| Adam Azouzi | Order |
| Aya Ait El Cadi | Delivery |
| Mame Diarra NDIAYE | Driver, Vehicle |

## Dépôts GitHub

- **Backend :** https://github.com/fleetops-team/fleetops-back
- **Frontend :** https://github.com/fleetops-team/fleetops-front

Les deux dépôts sont nécessaires pour exécuter l'application complète.

---

## 1. Présentation de l'application

### 1.1 Contexte et objectifs

Dans une entreprise de transport, la gestion des clients, des commandes, des livraisons et des ressources logistiques nécessite une coordination entre plusieurs opérations.

FleetOps propose une interface centralisée permettant aux administrateurs et responsables logistiques de gérer ces activités.

Les objectifs sont de :

- Centraliser les informations logistiques.
- Faciliter la gestion des clients et des commandes.
- Suivre les livraisons et leurs statuts.
- Affecter les chauffeurs et véhicules disponibles.
- Gérer les ressources de la flotte.
- Déclarer et suivre les incidents.
- Sécuriser l'accès aux fonctionnalités selon les rôles.

### 1.2 Fonctionnalités implémentées

| Module | Fonctionnalités principales |
|---|---|
| **Customer** | Création, consultation, modification et suppression des clients |
| **Order** | Gestion des commandes, statuts et validations |
| **Delivery** | Création des livraisons, affectation des chauffeurs et véhicules, suivi |
| **Driver** | Gestion des chauffeurs et de leur disponibilité |
| **Vehicle** | Gestion des véhicules et de leurs statuts |
| **Incident** | Déclaration, consultation et suivi des incidents |
| **Authentication** | Connexion et déconnexion sécurisées |
| **Authorization** | Gestion des accès selon les rôles |

### 1.3 Interface frontend

L'interface Angular comporte plusieurs pages :

- Page de connexion.
- Tableau de bord.
- Gestion des clients.
- Gestion des commandes.
- Gestion des livraisons.
- Gestion des chauffeurs.
- Gestion des véhicules.
- Gestion des incidents.

Le frontend communique avec le backend via des requêtes HTTP vers les endpoints REST.

---

## 2. Stack technique

### Backend

| Technologie | Version / Utilisation |
|---|---|
| Java | 17 |
| Spring Boot | 3.1.3 |
| Spring Web | API REST |
| Spring Data JPA | Accès aux données |
| Hibernate | Mapping objet-relationnel |
| PostgreSQL | 16 |
| Maven | Compilation et dépendances |
| Spring Security | Authentification et autorisation |
| BCrypt | Hachage des mots de passe |
| Jakarta Validation | Validation des données |
| JUnit 5 | Tests automatisés |
| Mockito | Tests unitaires |
| MockMvc | Tests des contrôleurs |
| Testcontainers | Tests d'intégration PostgreSQL |
| Springdoc OpenAPI | Documentation Swagger |
| GitHub Actions | Intégration continue |

### Frontend

- Angular 20
- TypeScript
- HTML / CSS
- Services Angular pour les appels API
- Navigation entre plusieurs pages

### Outils

- Git et GitHub
- Docker Desktop / Docker Engine
- Docker Compose
- PostgreSQL
- IntelliJ IDEA ou Visual Studio Code
- GitHub Actions
- Assistant IA et Skill personnalisé pour certaines tâches de développement

---

## 3. Architecture de l'application

### 3.1 Architecture générale

```text
                  UTILISATEUR
                       |
                       v
              FRONTEND ANGULAR
                localhost:4200
                       |
                 HTTP / REST
                       |
                       v
             BACKEND SPRING BOOT
                localhost:8080
                       |
                       v
                 PostgreSQL
                localhost:5433
```

Le frontend et le backend sont organisés dans deux dépôts indépendants.

### 3.2 Architecture backend 3-tiers

Le backend respecte une architecture en trois couches principales :

```text
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
PostgreSQL
```

**Couche de présentation — Controller**

- Expose les endpoints REST.
- Reçoit les requêtes HTTP.
- Utilise les DTO pour les échanges.
- Retourne les réponses et codes HTTP appropriés.

**Couche métier — Service**

- Contient les règles métier.
- Effectue les validations fonctionnelles.
- Vérifie les relations entre les ressources.
- Gère les transitions de statut et les conflits métier.

**Couche d'accès aux données — Repository**

- Utilise Spring Data JPA.
- Effectue les opérations de persistance.
- Communique avec PostgreSQL via Hibernate.

Les entités JPA représentent les données persistées et les DTO représentent les données échangées avec les clients de l'API.

**Principe appliqué : la logique métier est placée dans les Services et non dans les Controllers.**

---

## 4. Installation et démarrage — Guide pas à pas

Cette procédure permet de lancer FleetOps sur **Windows, macOS ou Linux**.

### Étape 1 — Installer les prérequis

Installer les outils suivants :

| Outil | Version requise |
|---|---|
| Git | Version récente |
| Java JDK | 17 |
| Maven | Compatible Java 17 |
| Docker | Docker Desktop ou Docker Engine |
| Docker Compose | Compose V2 |
| Node.js / npm | Version compatible avec Angular 20 |

Vérifier les installations dans un terminal :

```bash
git --version
java -version
mvn -version
docker --version
docker compose version
node --version
npm --version
```

**Important :** Maven doit utiliser Java 17 pour le backend.

#### Configuration de Java 17 sur macOS

Si plusieurs versions de Java sont installées :

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH="$JAVA_HOME/bin:$PATH"
```

#### Configuration de Java 17 sur Windows

Installer un JDK 17 et configurer la variable d'environnement
`JAVA_HOME` si nécessaire.

Vérifier que Java et Maven utilisent la bonne version :

```powershell
java -version
mvn -version
```

#### Configuration de Java 17 sur Linux

Configurer `JAVA_HOME` vers le JDK 17 installé, si nécessaire.

Exemple pour une installation Debian/Ubuntu :

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
```

Adapter le chemin à l'installation locale.

Sur tous les systèmes, vérifier :

```bash
java -version
mvn -version
```

### Étape 2 — Cloner les dépôts

Ouvrir un terminal dans le dossier où installer le projet.

```bash
git clone https://github.com/fleetops-team/fleetops-back.git
git clone https://github.com/fleetops-team/fleetops-front.git
```

Les dossiers obtenus sont :

```text
fleetops-back/
fleetops-front/
```

Entrer dans le backend :

```bash
cd fleetops-back
```

### Étape 3 — Créer le fichier d'environnement

Le dépôt contient un fichier `.env.example`.

Créer une copie locale nommée `.env`.

**Sur macOS / Linux :**

```bash
cp .env.example .env
```

**Sur Windows PowerShell :**

```powershell
Copy-Item .env.example .env
```

**Sur Windows CMD :**

```cmd
copy .env.example .env
```

Ouvrir ensuite `.env` dans un éditeur de texte.

Configuration attendue :

```dotenv
DATABASE_NAME=fleetops
DATABASE_USER=fleetops
DATABASE_PASSWORD=your_local_password
```

Remplacer `your_local_password` par un mot de passe local.

Le même mot de passe doit être utilisé par PostgreSQL et Spring Boot.

**Sécurité :** ne pas publier le fichier `.env` sur GitHub.

### Étape 4 — Démarrer la base PostgreSQL

Lancer Docker Desktop sur Windows ou macOS, ou s'assurer que Docker Engine fonctionne sur Linux.

Dans le dossier `fleetops-back`, exécuter :

```bash
docker compose up -d
```

Cette commande démarre PostgreSQL à partir du fichier `docker-compose.yml`.

Vérifier les conteneurs :

```bash
docker compose ps
```

Configuration de la base :

| Paramètre | Valeur |
|---|---|
| SGBD | PostgreSQL 16 |
| Nom de la base | `fleetops` |
| Port PostgreSQL dans Docker | `5432` |
| Port accessible depuis la machine | `5433` |
| Hôte utilisé par Spring Boot | `localhost` |
| Persistance | Volume Docker |

**Docker Compose permet de démarrer le service externe dont dépend le backend : PostgreSQL.** Le backend et le frontend sont démarrés séparément dans les étapes suivantes.

### Étape 5 — Initialiser la base de données

L'initialisation est automatique lors du premier démarrage avec un volume PostgreSQL vide.

Les scripts SQL sont fournis dans le dépôt :

```text
database/
├── schema.sql
└── data.sql
```

**`schema.sql`**

Ce script crée les tables, clés primaires, clés étrangères et contraintes.

**`data.sql`**

Ce script insère les données de démonstration nécessaires pour tester l'application.

Le schéma comprend 12 tables liées entre elles :

```text
roles
users
customers
addresses
orders
order_items
vehicles
drivers
deliveries
routes
route_stops
incidents
```

Les scripts ont été validés avec 30 enregistrements de démonstration.

**Attention :** PostgreSQL n'exécute les scripts d'initialisation automatique que lors de la création d'une base sur un volume vide.

Pour réinitialiser volontairement la base de démonstration :

```bash
docker compose down -v
docker compose up -d
```

Cette opération supprime les données du volume. Elle ne doit être utilisée que si les données existantes peuvent être perdues.

### Étape 6 — Charger les variables d'environnement

Avant de démarrer Spring Boot, charger les variables définies dans le fichier `.env`.

**macOS / Linux (Bash ou Zsh) :**

```bash
set -a
source .env
set +a
```

**Windows (PowerShell) :**

```powershell
Get-Content .env | ForEach-Object {
    if ($_ -match '^\s*([A-Za-z_][A-Za-z0-9_]*)=(.*)$') {
        [Environment]::SetEnvironmentVariable(
            $matches[1],
            $matches[2].Trim().Trim('"'),
            'Process'
        )
    }
}
```

**Windows (CMD) :**

```cmd
for /f "usebackq tokens=1,* delims==" %A in (".env") do @set "%A=%B"```

Les variables sont chargées dans la session courante du terminal. Le backend doit être démarré dans cette même session.

### Étape 7 — Démarrer le backend Spring Boot

Dans le même terminal que celui où les variables ont été chargées :

```bash
mvn spring-boot:run
```

Attendre le démarrage de Spring Boot.

Le backend est accessible sur :

```text
http://localhost:8080
```

Les endpoints REST utilisent le préfixe `/api`.

Le port `8080` doit être disponible.

Conserver ce terminal ouvert.

### Étape 8 — Démarrer le frontend Angular

Ouvrir un **deuxième terminal**.

Entrer dans le dossier frontend :

```bash
cd fleetops-front
```

Si le terminal est encore dans `fleetops-back`, utiliser plutôt :

```bash
cd ../fleetops-front
```

Installer les dépendances :

```bash
npm install
```

Démarrer Angular :

```bash
npm start
```

L'adresse habituelle du frontend est :

```text
http://localhost:4200
```

Vérifier l'adresse affichée dans le terminal Angular.

Le frontend doit être configuré pour communiquer avec l'API Spring Boot sur le port `8080`.

### Étape 9 — Accéder à FleetOps

Ouvrir un navigateur et accéder à :

```text
http://localhost:4200
```

La page de connexion permet d'accéder à l'application.

Les comptes de démonstration comprennent :

| Profil | Identifiant |
|---|---|
| Administrateur | `admin@fleetops.com` |
| Responsable logistique | `sophie.martin@fleetops.com` |

Les mots de passe de démonstration sont transmis séparément à l'enseignant.

Une fois connecté, l'utilisateur peut accéder aux fonctionnalités autorisées par son rôle.

---

## 5. Exemple minimal d'utilisation

Pour vérifier le fonctionnement de FleetOps :

1. Démarrer PostgreSQL avec Docker Compose.
2. Démarrer Spring Boot.
3. Démarrer Angular.
4. Ouvrir `http://localhost:4200`.
5. Se connecter avec un compte de démonstration.
6. Accéder au tableau de bord.
7. Ouvrir la page Clients et consulter les données existantes.
8. Créer un client avec les champs requis.
9. Modifier les informations du client.
10. Accéder à la page Commandes et consulter les commandes.
11. Consulter les livraisons, chauffeurs et véhicules.
12. Ouvrir la page Incidents et consulter les incidents.
13. Se déconnecter.

Cet exemple permet de vérifier la communication entre Angular, Spring Boot et PostgreSQL.

---

## 6. Sécurité et authentification

Le backend utilise **Spring Security avec une authentification par session HTTP**.

Les mécanismes mis en place comprennent :

- Connexion et déconnexion.
- Gestion des sessions HTTP.
- Hachage BCrypt des mots de passe.
- Protection CSRF.
- Autorisation selon les rôles.
- Protection des endpoints nécessitant une authentification.

Les rôles principaux sont :

```text
ADMIN
LOGISTICS_MANAGER
```

Les endpoints d'authentification sont regroupés sous `/api/auth`.

L'application utilise une authentification par session, **pas JWT**.

Les données et comptes de démonstration ne sont pas destinés à une utilisation en production.

---

## 7. API REST et conventions

L'API suit les conventions REST :

- Utilisation des méthodes HTTP adaptées.
- Identification des ressources par des URLs.
- Échange de données avec des DTO.
- Validation des requêtes.
- Gestion centralisée des exceptions.
- Codes HTTP adaptés aux résultats.
- Séparation entre contrôleurs et logique métier.

### 7.1 Customer

Base URL : `/api/customers`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/customers` | Lister les clients |
| GET | `/api/customers/{id}` | Consulter un client |
| POST | `/api/customers` | Créer un client |
| PUT | `/api/customers/{id}` | Modifier un client |
| DELETE | `/api/customers/{id}` | Supprimer un client |

### 7.2 Order

Base URL : `/api/orders`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/orders` | Lister les commandes |
| GET | `/api/orders/{id}` | Consulter une commande |
| POST | `/api/orders` | Créer une commande |
| PUT | `/api/orders/{id}` | Modifier une commande |
| PATCH | `/api/orders/{id}/status` | Modifier le statut |
| DELETE | `/api/orders/{id}` | Supprimer si autorisé |

Statuts :

```text
PENDING
CONFIRMED
CANCELLED
```

Transitions autorisées :

```text
PENDING → CONFIRMED
PENDING → CANCELLED
CONFIRMED → CANCELLED
```

Une commande annulée ne peut pas être réactivée.

Une commande associée à une livraison ne peut pas être supprimée.

### 7.3 Delivery

Base URL : `/api/deliveries`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/deliveries` | Lister les livraisons |
| GET | `/api/deliveries/{id}` | Consulter une livraison |
| POST | `/api/deliveries` | Créer une livraison |
| PUT | `/api/deliveries/{id}` | Modifier une livraison |
| PUT | `/api/deliveries/{id}/assignment` | Affecter chauffeur et véhicule |
| PATCH | `/api/deliveries/{id}/status` | Modifier le statut |
| DELETE | `/api/deliveries/{id}` | Supprimer si autorisé |

Règles métier principales :

- Vérification de l'existence de la commande.
- Vérification du statut de confirmation.
- Unicité de la livraison par commande.
- Disponibilité des chauffeurs et véhicules.
- Détection des conflits de créneaux horaires.
- Contrôle des transitions de statut.
- Restrictions de suppression.
- Vérification de l'association à une tournée.

La méthode `DeliveryRepository.existsInRoute()` permet de vérifier l'association d'une livraison à une tournée via la table `route_stops`.

### 7.4 Driver

Base URL : `/api/drivers`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/drivers` | Lister les chauffeurs actifs |
| GET | `/api/drivers/available` | Lister les chauffeurs disponibles |
| GET | `/api/drivers/{id}` | Consulter un chauffeur |
| POST | `/api/drivers` | Créer un chauffeur |
| PUT | `/api/drivers/{id}` | Modifier un chauffeur |
| PATCH | `/api/drivers/{id}/availability` | Modifier la disponibilité |
| DELETE | `/api/drivers/{id}` | Désactiver un chauffeur |

### 7.5 Vehicle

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

Les suppressions de chauffeurs et véhicules sont logiques afin de préserver les références historiques.

### 7.6 Incident

Base URL : `/api/incidents`

| Méthode | Endpoint | Fonction |
|---|---|---|
| GET | `/api/incidents` | Lister les incidents |
| GET | `/api/incidents/{id}` | Consulter un incident |
| GET | `/api/incidents/route/{routeId}` | Incidents d'une tournée |
| GET | `/api/incidents/status/{status}` | Filtrer par statut |
| POST | `/api/incidents` | Déclarer un incident |
| PUT | `/api/incidents/{id}` | Modifier un incident |
| DELETE | `/api/incidents/{id}` | Supprimer un incident |

Statuts :

```text
OPEN
IN_PROGRESS
RESOLVED
```

Le module contrôle les transitions de statut et renseigne la date de résolution lorsqu'un incident est résolu.

### 7.7 Gestion des erreurs

Les exceptions sont centralisées dans `GlobalExceptionHandler`.

| Situation | Code HTTP |
|---|---|
| Requête invalide | 400 Bad Request |
| Ressource inexistante | 404 Not Found |
| Conflit métier ou doublon | 409 Conflict |
| Création réussie | 201 Created |
| Lecture ou modification réussie | 200 OK |
| Suppression réussie | 204 No Content |

Les accès non authentifiés ou non autorisés sont traités par Spring Security.

---

## 8. Base de données et scripts SQL

Le projet utilise PostgreSQL 16.

### 8.1 Scripts fournis

```text
database/schema.sql
database/data.sql
```

Les scripts permettent de créer et de peupler la base sur une nouvelle installation.

### 8.2 Tables principales

Le schéma comprend :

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

Les tables sont reliées par des clés étrangères et des contraintes d'intégrité.

Elles permettent de représenter les relations entre les utilisateurs, clients, commandes, livraisons et ressources logistiques.

### 8.3 Configuration Spring Boot

Le fichier `src/main/resources/application.properties` utilise notamment :

```properties
spring.application.name=fleetops-back
spring.datasource.url=jdbc:postgresql://localhost:5433/${DATABASE_NAME:fleetops}
spring.datasource.username=${DATABASE_USER:fleetops}
spring.datasource.password=${DATABASE_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
server.port=8080
```

Le paramètre `ddl-auto=validate` vérifie que le schéma SQL correspond aux entités JPA.

Les tables sont créées par les scripts SQL et non automatiquement par Hibernate.

---

## 9. Tests unitaires et tests d'intégration

Le backend comporte des tests automatisés utilisant :

- JUnit 5
- Mockito
- MockMvc
- Spring Boot Test
- Testcontainers

### 9.1 Tests unitaires

Les tests vérifient notamment :

- Les opérations CRUD.
- Les validations des champs.
- Les règles métier.
- Les transitions de statut.
- Les conflits et doublons.
- Les codes HTTP.
- Les suppressions autorisées ou interdites.

### 9.2 Tests d'intégration

Des tests d'intégration PostgreSQL sont implémentés avec Testcontainers.

Exemples :

```text
OrderIntegrationTest
DriverVehicleIntegrationTest
IncidentIntegrationTest
DeliveryRepositoryIntegrationTest
```

Ces tests permettent de vérifier le fonctionnement de plusieurs composants avec une véritable base PostgreSQL temporaire.

Docker doit être disponible pour les tests Testcontainers.

### 9.3 Lancer les tests backend

Depuis `fleetops-back` :

```bash
mvn clean test
```

**Dernière validation complète documentée — 30 octobre 2026 :**

```text
Tests run: 186, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 9.4 Tests frontend

Depuis `fleetops-front` :

```bash
npm test -- --watch=false
```

Dernière validation documentée :

```text
TOTAL: 53 SUCCESS
```

Pour compiler Angular :

```bash
npm run build
```

La compilation a été validée avec succès.

---

## 10. Documentation Swagger / OpenAPI

La documentation interactive de l'API est générée avec Springdoc OpenAPI.

Après démarrage du backend :

**Swagger UI :**

http://localhost:8080/swagger-ui/index.html

**Spécification OpenAPI :**

http://localhost:8080/v3/api-docs

Cette documentation permet de consulter :

- Les endpoints REST.
- Les méthodes HTTP.
- Les paramètres.
- Les DTO.
- Les schémas des requêtes et réponses.

Les routes protégées nécessitent une authentification adaptée.

---

## 11. Intégration continue avec GitHub Actions

Le backend utilise un workflow GitHub Actions :

```text
.github/workflows/backend-ci.yml
```

Le workflow s'exécute lors :

- D'un push sur la branche `main`.
- D'une Pull Request vers `main`.

Il utilise Java 17 Temurin et exécute :

```bash
mvn -B clean test
```

Une exécution réussie du workflow a été documentée le 30 octobre 2026.

L'intégration continue permet de détecter les régressions avant l'intégration des modifications.

Aucun déploiement automatique en production n'est configuré.

---

## 12. Structure du backend

```text
fleetops-back/
├── .agents/
│   └── skills/
│       └── spring-backend-feature/
│           └── SKILL.md
├── .github/
│   └── workflows/
│       └── backend-ci.yml
├── database/
│   ├── schema.sql
│   └── data.sql
├── src/
│   ├── main/
│   │   ├── java/com/fleetops/
│   │   │   ├── common/
│   │   │   ├── customer/
│   │   │   ├── order/
│   │   │   ├── delivery/
│   │   │   ├── driver/
│   │   │   ├── vehicle/
│   │   │   └── incident/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── docker-compose.yml
├── .env.example
├── pom.xml
├── BACKEND_TASKS.md
└── README.md
```

Chaque module métier est structuré autour des entités, DTO, Repositories, Services et Controllers.

---

## 13. Utilisation de l'intelligence artificielle

### 13.1 Objectif

Dans le cadre du projet, l'équipe a expérimenté l'utilisation d'un assistant d'intelligence artificielle pour accompagner certaines tâches de développement backend.

L'objectif était d'améliorer la cohérence du code, de faciliter l'application des conventions techniques et de renforcer les vérifications avant intégration.

### 13.2 Création d'un Skill personnalisé

Un Skill nommé `spring-backend-feature` a été créé dans le backend :

```text
.agents/skills/spring-backend-feature/SKILL.md
```

Ce Skill contient des instructions permettant de guider un assistant IA dans le développement ou la revue d'une fonctionnalité Spring Boot.

Il définit notamment :

- L'architecture Controller / Service / Repository.
- L'utilisation des DTO et entités JPA.
- Les conventions REST.
- Les validations.
- La gestion des exceptions.
- L'implémentation des règles métier.
- La création et l'exécution des tests.

### 13.3 Utilisation du Skill

Le Skill a été utilisé pour accompagner le développement des modules **Driver et Vehicle**, en s'appuyant sur les conventions et la structure du module Customer.

L'assistance a notamment concerné :

- Les entités JPA.
- Les DTO.
- Les Repositories.
- Les Services.
- Les Controllers.
- Les tests automatisés.

Les propositions ont été relues et vérifiées par l'équipe.

Le Skill a également été utilisé avec **GitHub Copilot dans VS Code** pour réaliser une revue du module Customer.

Cette revue a porté sur :

- Le respect de l'architecture 3-tiers.
- Les conventions REST.
- Les validations.
- Les règles métier de suppression.
- La gestion des exceptions.
- Les tests des services et contrôleurs.

Résultats de cette revue :

- Architecture globalement conforme.
- 22 tests ciblés réussis sous Java 17.
- Identification de deux améliorations possibles : limitation de la longueur des emails et ajout de tests de consultation.
- Aucun fichier source modifié pendant cette revue.

### 13.4 Justification de l'utilisation de l'IA

L'utilisation d'un Skill personnalisé permet de fournir à l'assistant IA des instructions précises, adaptées à l'architecture et aux conventions du projet.

Cette approche présente plusieurs avantages :

- Maintenir une structure cohérente entre les modules.
- Réduire la répétition des instructions techniques.
- Faciliter certaines tâches répétitives.
- Aider à identifier des erreurs potentielles.
- Accompagner les revues de code.
- Renforcer l'attention portée aux tests.

### 13.5 Limites et conclusions

L'IA ne garantit pas automatiquement la qualité ni le bon fonctionnement du code généré.

Les propositions doivent être :

- Relues par les développeurs.
- Vérifiées par rapport aux règles métier.
- Testées.
- Intégrées avec les autres modules.
- Contrôlées avant fusion dans `main`.

**Conclusion :** l'utilisation d'un Skill personnalisé a montré l'intérêt d'encadrer l'assistance IA avec des conventions techniques précises. L'IA a constitué un outil d'aide au développement et à la revue, tandis que la validation et la responsabilité du code sont restées à l'équipe.

---

## 14. Organisation Git et travail collaboratif

Le projet utilise deux dépôts distincts :

- Backend Spring Boot.
- Frontend Angular.

Les membres développent leurs fonctionnalités sur des branches dédiées.

Le processus de collaboration repose sur :

1. La création d'une branche de travail.
2. Le développement d'une fonctionnalité.
3. L'exécution des tests.
4. La création d'une Pull Request.
5. La revue du code.
6. L'intégration dans `main`.

Les responsabilités backend sont détaillées dans `BACKEND_TASKS.md`.

---

## 15. Limites et évolutions possibles

La version actuelle se concentre sur les six modules métier documentés.

Certaines fonctionnalités pourraient être développées ultérieurement :

- Gestion complète des tournées.
- Optimisation automatique des itinéraires.
- Notifications applicatives.

Les tables `routes` et `route_stops` existent dans la base, mais une API complète de gestion et d'optimisation des tournées ne fait pas partie des fonctionnalités REST documentées.

---

## 16. Arrêter l'application

### Backend

Dans le terminal Spring Boot :

```text
Ctrl + C
```

### Frontend

Dans le terminal Angular :

```text
Ctrl + C
```

### PostgreSQL

Depuis `fleetops-back` :

```bash
docker compose down
```

Cette commande arrête PostgreSQL sans supprimer le volume de données.

Pour relancer ultérieurement :

```bash
docker compose up -d
```

Puis redémarrer Spring Boot et Angular comme expliqué dans la section Installation.

---

## 17. Récapitulatif des consignes du projet

| Exigence | Implémentation FleetOps |
|---|---|
| Application fonctionnelle | Backend Spring Boot et frontend Angular |
| Plusieurs pages frontend | Dashboard, clients, commandes, livraisons, chauffeurs, véhicules, incidents |
| Scripts d'initialisation BDD | `database/schema.sql` et `database/data.sql` |
| Plusieurs tables liées | 12 tables PostgreSQL avec relations |
| Docker Compose | Service PostgreSQL 16 |
| Architecture backend 3-tiers | Controller / Service / Repository |
| Conventions REST | Endpoints, méthodes HTTP, DTO, codes de réponse |
| Tests unitaires | JUnit 5, Mockito, MockMvc |
| Tests d'intégration | Testcontainers avec PostgreSQL |
| Skill personnalisé | `.agents/skills/spring-backend-feature/SKILL.md` |
| Utilisation de l'IA | Développement assisté, revue de code, justification et conclusions |
| README reproductible | Prérequis, installation, configuration et commandes |
| Liens GitHub | Dépôts frontend et backend |
| Auteurs | Quatre membres du groupe |

---

**FleetOps — Projet académique du module Java — 2026**

**Équipe : Yousra Ameur · Adam Azouzi · Aya Ait El Cadi · Mame Diarra NDIAYE**