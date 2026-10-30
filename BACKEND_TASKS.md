# FleetOps — Répartition et suivi des tâches Backend

**Technologies :** Java 17, Spring Boot 3.1.3, Spring Data JPA, Hibernate, PostgreSQL, Maven, Docker Compose.

**Date limite :** 30 octobre 2026.

**Dernière validation backend :** 181 tests réussis, 0 échec, 0 erreur, 0 test ignoré.

## 1. Yousra — Customer, Incident et Skill IA

### Customer — Terminé

- [x] Entité et Repository Customer.
- [x] DTO de création, modification et réponse.
- [x] Service métier et validations.
- [x] Controller REST et opérations CRUD.
- [x] Tests unitaires et Controller.
- [x] Gestion des erreurs communes.

### Incident — Terminé

- [x] Entité Incident et relation avec les tournées.
- [x] DTO de création, modification et réponse.
- [x] IncidentRepository.
- [x] IncidentService.
- [x] IncidentController.
- [x] Création et consultation des incidents.
- [x] Recherche par tournée et par statut.
- [x] Gestion des statuts OPEN, IN_PROGRESS et RESOLVED.
- [x] Gestion de la date de résolution.
- [x] Validation des transitions métier.
- [x] Tests unitaires du Service.
- [x] Tests REST du Controller.
- [x] Test d'intégration PostgreSQL avec Testcontainers.

### Skill IA — Réalisé

- [x] Création du fichier `.agents/skills/spring-backend-feature/SKILL.md`.
- [x] Définition des conventions d'architecture Spring Boot.
- [x] Documentation des étapes de développement et de validation.
- [x] Référence au Skill dans le README.
- [ ] Compléter, si nécessaire, le bilan détaillé des prompts et interventions humaines de chaque membre.

## 2. Adam — Order

### Module Order — Terminé

- [x] Entité Order et relation avec Customer.
- [x] DTO de création, modification, statut et réponse.
- [x] OrderRepository.
- [x] OrderService.
- [x] OrderController.
- [x] CRUD des commandes.
- [x] Vérification de l'existence du client.
- [x] Gestion des statuts PENDING, CONFIRMED et CANCELLED.
- [x] Contrôle des transitions autorisées.
- [x] Interdiction de supprimer une commande associée à une livraison.
- [x] Gestion des erreurs métier avec HTTP 409.
- [x] Tests unitaires du Service.
- [x] Tests REST du Controller.
- [x] Test d'intégration HTTP et PostgreSQL.

### Corrections d'intégration

- [x] Harmonisation des exceptions métier avec `BusinessRuleException`.
- [x] Conservation de HTTP 400 pour les statuts invalides.
- [x] Utilisation de HTTP 409 pour les transitions interdites et suppressions bloquées.
- [x] Adaptation des tests concernés.

## 3. Aya — Delivery

### Module Delivery — Terminé

- [x] Entité Delivery et relations métier.
- [x] DTO de création, modification, affectation, statut et réponse.
- [x] DeliveryRepository.
- [x] DeliveryService.
- [x] DeliveryController.
- [x] Création et consultation des livraisons.
- [x] Modification des livraisons.
- [x] Affectation d'un chauffeur et d'un véhicule.
- [x] Vérification de la commande confirmée.
- [x] Contrôle de l'unicité de livraison par commande.
- [x] Vérification de la disponibilité des ressources.
- [x] Détection des conflits horaires.
- [x] Gestion des transitions de statut.
- [x] Protection contre la suppression d'une livraison en cours ou livrée.
- [x] Tests unitaires du Service.
- [x] Tests REST du Controller.

### Corrections d'intégration

- [x] Ajout de `DeliveryRepository.existsInRoute()`.
- [x] Vérification de la présence d'une livraison dans `route_stops`.
- [x] Interdiction de supprimer une livraison associée à une tournée.
- [x] Réponse HTTP 409 en cas de conflit.
- [x] Ajout d'un test unitaire de la règle métier.
- [x] Ajout d'un test REST de l'erreur HTTP 409.
- [x] Création de `DeliveryRepositoryIntegrationTest`.
- [x] Validation de la requête Repository avec PostgreSQL et Testcontainers.

## 4. Diarra — Driver et Vehicle

### Driver — Terminé

- [x] Entité Driver.
- [x] DTO de création, modification, disponibilité et réponse.
- [x] DriverRepository.
- [x] DriverService.
- [x] DriverController.
- [x] Création, consultation et modification des chauffeurs.
- [x] Consultation des chauffeurs disponibles.
- [x] Modification de la disponibilité.
- [x] Suppression logique.
- [x] Gestion des doublons et erreurs métier.
- [x] Tests unitaires et REST.

### Vehicle — Terminé

- [x] Entité Vehicle.
- [x] DTO de création, modification, statut et réponse.
- [x] VehicleRepository.
- [x] VehicleService.
- [x] VehicleController.
- [x] Création, consultation et modification des véhicules.
- [x] Consultation des véhicules disponibles.
- [x] Gestion des statuts AVAILABLE, IN_USE et MAINTENANCE.
- [x] Suppression logique.
- [x] Gestion des doublons et erreurs métier.
- [x] Tests unitaires et REST.

### Intégration

- [x] Tests d'intégration Driver et Vehicle.
- [x] Vérification de la compatibilité avec les relations SQL.

## 5. Architecture et conventions communes

- [x] Architecture Controller → Service → Repository.
- [x] Séparation des règles métier et de la couche HTTP.
- [x] Utilisation de DTO pour les échanges REST.
- [x] Utilisation de Java Records dans les DTO.
- [x] Utilisation des Streams Java dans les Services.
- [x] Utilisation de Jakarta Validation.
- [x] Gestion centralisée des exceptions.
- [x] Codes HTTP REST adaptés aux opérations.
- [x] Transactions Spring sur les opérations concernées.
- [x] Tests unitaires et Controller.
- [x] Tests d'intégration PostgreSQL.
- [x] Vérification de la suite complète Maven.

## 6. Base de données et Docker

- [x] Création de `database/schema.sql`.
- [x] Création de `database/data.sql`.
- [x] Définition des clés primaires, étrangères et contraintes.
- [x] Configuration PostgreSQL 16 dans `docker-compose.yml`.
- [x] Configuration du volume persistant PostgreSQL.
- [x] Montage des scripts SQL dans `/docker-entrypoint-initdb.d/`.
- [x] Vérification de `docker compose config`.
- [x] Validation de l'initialisation sur un conteneur temporaire.
- [x] Vérification des 12 tables SQL.
- [x] Vérification des 30 enregistrements de démonstration.
- [x] Conservation de la base principale sans réinitialisation.

**Remarque :** les scripts d'initialisation automatique ne sont exécutés que lorsque le répertoire de données PostgreSQL est vide.

## 7. Tests et qualité

### Vérifications effectuées

- [x] Tests Customer.
- [x] Tests Order.
- [x] Tests Delivery.
- [x] Tests Driver.
- [x] Tests Vehicle.
- [x] Tests Incident.
- [x] Tests des exceptions et validations.
- [x] Tests des transitions métier.
- [x] Tests des règles de suppression.
- [x] Tests d'intégration PostgreSQL avec Testcontainers.
- [x] Validation de `existsInRoute()` sur une base PostgreSQL temporaire.
- [x] Exécution de `mvn clean test`.

### Dernier résultat

```text
Tests run: 181, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Date : 30 octobre 2026.

## 8. Organisation GitHub

Dépôt backend :

`https://github.com/fleetops-team/fleetops-back`

Branches de travail utilisées :

- `yousra/backend-setup`
- `yousra/incident`
- `adam/order`
- `aya/delivery`
- `diarra/driver-vehicle`

Les fonctionnalités sont intégrées via Pull Requests après revue et validation des tests.

### Finalisation de la branche backend

- [x] Corrections techniques Order et Delivery.
- [x] Validation des tests Maven.
- [x] Validation PostgreSQL et Docker.
- [ ] Vérifier le diff Git final.
- [ ] Créer le commit de finalisation.
- [ ] Pousser la branche après validation.
- [ ] Vérifier la Pull Request avant toute fusion.

## 9. Fonctionnalités hors du périmètre implémenté

Les éléments suivants ne sont pas à considérer comme terminés dans cette version du backend :

- [ ] Authentification et autorisation JWT.
- [ ] Controllers et Services complets pour les tournées.
- [ ] Optimisation automatique des tournées.
- [ ] Notifications.
- [ ] Documentation Swagger/OpenAPI.
- [ ] Pipeline CI/CD GitHub Actions.

Les tables SQL correspondantes à certaines fonctionnalités peuvent déjà exister, sans que les API associées soient implémentées.

Ces éléments sont des évolutions possibles et non des fonctionnalités validées.

## 10. Critères de validation

Un module backend est considéré comme validé lorsque :

1. Ses endpoints REST sont implémentés.
2. Les données sont persistées correctement.
3. Les validations et erreurs métier sont gérées.
4. Les relations entre ressources sont respectées.
5. Les tests associés réussissent.
6. Son fonctionnement est documenté.

**Bilan : les six modules métier principaux sont développés et la suite backend de 181 tests est validée.**