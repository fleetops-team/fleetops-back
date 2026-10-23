
---
name: spring-backend-feature
description: Créer ou modifier une fonctionnalité backend Spring Boot dans FleetOps en respectant l'architecture, les conventions REST, la validation et les tests.
---

# Skill — Développement backend Spring Boot pour FleetOps

## 1. Objectif

Ce Skill guide un agent IA dans le développement de fonctionnalités backend pour FleetOps, une application de gestion de flotte et de livraisons.

L'objectif est de produire du code maintenable, testé et conforme aux conventions du projet.

## 2. Quand utiliser ce Skill ?

Utiliser ce Skill pour :
- Créer une nouvelle fonctionnalité backend.
- Développer des opérations CRUD.
- Ajouter ou modifier des endpoints REST.
- Ajouter des règles métier à un module existant.
- Développer les tests associés à une fonctionnalité.

## 3. Technologies utilisées

- Java 17
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven
- JUnit 5
- Mockito
- MockMvc

## 4. Architecture à respecter

Chaque fonctionnalité doit suivre l'organisation :

src/main/java/com/fleetops/
  nomfonctionnalite/
    controller/
    dto/
    entity/
    repository/
    service/

Architecture en couches :

Controller → Service → Repository → PostgreSQL

Responsabilités :
- Controller : gérer les requêtes et réponses HTTP.
- Service : appliquer les règles métier.
- Repository : accéder aux données.
- Entity : représenter les données persistantes.
- DTO : définir les données échangées par l'API.

Ne jamais placer la logique métier dans les Controllers.

## 5. Étapes de développement

Pour chaque nouvelle fonctionnalité :

1. Examiner le code existant du projet.
2. Comprendre le besoin et identifier les règles métier.
3. Identifier les entités et leurs relations.
4. Créer ou adapter l'entité JPA.
5. Créer le Repository.
6. Créer les DTO de requête et de réponse avec des Java Records.
7. Développer les méthodes du Service.
8. Créer les endpoints REST dans le Controller.
9. Ajouter les validations nécessaires.
10. Réutiliser la gestion globale des exceptions.
11. Écrire les tests unitaires du Service.
12. Écrire les tests du Controller avec MockMvc.
13. Exécuter les tests avec `mvn test`.
14. Corriger les erreurs éventuelles.
15. Présenter les fichiers modifiés et les résultats.

## 6. Conventions REST

Respecter les conventions suivantes :

- GET : récupérer une ressource, HTTP 200.
- POST : créer une ressource, HTTP 201.
- PUT : modifier une ressource, HTTP 200.
- DELETE : supprimer une ressource, HTTP 204.
- Données invalides : HTTP 400.
- Ressource inexistante : HTTP 404.

Utiliser des URLs avec des noms de ressources au pluriel.

Exemple : `/api/customers`

Ne pas exposer directement les entités JPA dans les réponses API.

## 7. Validation et gestion des erreurs

- Utiliser `@Valid` pour valider les requêtes.
- Utiliser les annotations Jakarta Bean Validation.
- Réutiliser `ResourceNotFoundException`.
- Réutiliser `GlobalExceptionHandler`.
- Retourner des messages d'erreur compréhensibles.
- Ne pas exposer les stack traces aux utilisateurs.

## 8. Tests

Pour chaque fonctionnalité :

- Tester les cas de réussite.
- Tester les ressources inexistantes.
- Tester les données invalides.
- Tester les règles métier importantes.
- Utiliser JUnit 5 et Mockito pour les tests unitaires.
- Utiliser MockMvc pour les tests des Controllers.
- Exécuter `mvn test` avant de terminer.

Ne jamais annoncer qu'un test a réussi sans l'avoir exécuté.

## 9. Bonnes pratiques

- Écrire les noms de classes, méthodes et variables en anglais.
- Utiliser camelCase pour les variables et méthodes Java.
- Respecter le principe de responsabilité unique.
- Éviter la duplication du code.
- Utiliser les Streams lorsque cela améliore la lisibilité.
- Ne pas ajouter de dépendances inutiles.
- Ne pas modifier les fonctionnalités sans rapport avec la demande.
- Ne jamais exposer ni committer les secrets ou le fichier `.env`.

## 10. Module de référence

Avant de créer une fonctionnalité, examiner :

`src/main/java/com/fleetops/customer/`

et

`src/test/java/com/fleetops/customer/`

Le module Customer sert d'exemple pour :
- L'architecture.
- Les DTO.
- La validation.
- Les exceptions.
- Les tests unitaires.
- Les tests des Controllers.

## 11. Vérification finale

Avant de terminer une fonctionnalité, vérifier que :

- Le code compile.
- La fonctionnalité demandée est implémentée.
- L'architecture est respectée.
- Les conventions REST sont respectées.
- Les erreurs sont correctement gérées.
- Les tests nécessaires sont présents.
- La commande `mvn test` réussit.

Fournir un résumé des modifications et des résultats des tests.
