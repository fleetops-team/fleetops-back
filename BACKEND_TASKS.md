# FleetOps — Répartition des tâches Backend

**Technologies :** Java 17, Spring Boot, Spring Data JPA, Hibernate, PostgreSQL, Maven  
**Date limite :** 30 octobre 2026

## 1. Yousra — Customer et Incident

**Module Customer — déjà développé**
- Vérifier le CRUD clients et ses validations.
- Maintenir les tests existants.

**Module Incident — à développer**
- `incident/entity/Incident.java` : définir les champs et la relation avec Delivery.
- `incident/dto/` : créer les DTO de création, modification et réponse.
- `incident/repository/IncidentRepository.java` : gérer l'accès aux incidents.
- `incident/service/IncidentService.java` : déclarer, consulter, modifier et résoudre un incident.
- `incident/controller/IncidentController.java` : exposer les endpoints REST.
- `src/test/java/com/fleetops/incident/service/IncidentServiceTest.java` : tests unitaires.
- `src/test/java/com/fleetops/incident/controller/IncidentControllerTest.java` : tests des endpoints.

**Skill IA**
- Utiliser `.agents/skills/spring-backend-feature/SKILL.md` pour développer une fonctionnalité.
- Documenter son utilisation dans le README.

## 2. Adam — Order

- `order/entity/Order.java` : champs, statut et relation avec Customer.
- `order/dto/` : DTO de création, modification et réponse.
- `order/repository/OrderRepository.java` : accès aux commandes.
- `order/service/OrderService.java` : CRUD et règles métier.
- `order/controller/OrderController.java` : endpoints REST.
- `src/test/java/com/fleetops/order/service/OrderServiceTest.java` : tests unitaires.
- `src/test/java/com/fleetops/order/controller/OrderControllerTest.java` : tests REST.

**Fonctionnalités :** créer une commande pour un client, consulter les commandes, modifier une commande et gérer ses statuts.

## 3. Aya — Delivery

- `delivery/entity/Delivery.java` : champs et relations avec Order, Driver et Vehicle.
- `delivery/dto/` : DTO de création, modification et réponse.
- `delivery/repository/DeliveryRepository.java` : accès aux livraisons.
- `delivery/service/DeliveryService.java` : création, affectation et suivi.
- `delivery/controller/DeliveryController.java` : endpoints REST.
- `src/test/java/com/fleetops/delivery/service/DeliveryServiceTest.java` : tests unitaires.
- `src/test/java/com/fleetops/delivery/controller/DeliveryControllerTest.java` : tests REST.

**Fonctionnalités :** créer une livraison, affecter un chauffeur et un véhicule disponibles, modifier son statut et enregistrer la livraison effective.

## 4. Diarra — Driver et Vehicle

**Module Driver**
- `driver/entity/Driver.java` : informations et disponibilité du chauffeur.
- `driver/dto/` : DTO de création, modification et réponse.
- `driver/repository/DriverRepository.java` : accès aux chauffeurs.
- `driver/service/DriverService.java` : CRUD et disponibilité.
- `driver/controller/DriverController.java` : endpoints REST.
- `src/test/java/com/fleetops/driver/service/DriverServiceTest.java`
- `src/test/java/com/fleetops/driver/controller/DriverControllerTest.java`

**Module Vehicle**
- `vehicle/entity/Vehicle.java` : immatriculation, modèle, capacité et disponibilité.
- `vehicle/dto/` : DTO de création, modification et réponse.
- `vehicle/repository/VehicleRepository.java` : accès aux véhicules.
- `vehicle/service/VehicleService.java` : CRUD et disponibilité.
- `vehicle/controller/VehicleController.java` : endpoints REST.
- `src/test/java/com/fleetops/vehicle/service/VehicleServiceTest.java`
- `src/test/java/com/fleetops/vehicle/controller/VehicleControllerTest.java`

## 5. Règles communes

- Respecter l'architecture `controller → service → repository → entity`.
- Utiliser des DTO pour les échanges REST.
- Utiliser Jakarta Validation pour les données entrantes.
- Réutiliser la gestion globale des exceptions.
- Prévoir les relations entre les entités.
- Ne pas modifier les modules des autres sans coordination.
- Valider ensemble les noms de champs, statuts et endpoints avant l'implémentation.
- Ajouter des tests unitaires pour chaque module.
- Réaliser au moins un test d'intégration backend.
- Maintenir les scripts SQL et le README à jour.
- Exécuter `mvn test` avant chaque Pull Request.

## 6. Organisation GitHub

Chaque membre travaille sur une branche créée depuis `main` à jour :

- Yousra : `yousra/incident`
- Adam : `adam/order`
- Aya : `aya/delivery`
- Diarra : `diarra/driver-vehicle`

Chaque membre pousse sa branche et ouvre une Pull Request vers `main`. Les modifications sont relues et testées avant fusion.

## 7. Critères de validation

Un module est terminé lorsque ses endpoints REST fonctionnent, que les données sont persistées dans PostgreSQL, que les erreurs sont gérées, que les tests passent et que son fonctionnement est documenté.