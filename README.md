# LoyaltyLoop

## Plateforme digitale de fidélisation client

LoyaltyLoop est une application de fidélisation client basée sur une architecture de microservices avec Spring Boot.

La plateforme permet aux commerces de gérer leurs offres promotionnelles, aux clients de bénéficier de cartes de fidélité et de cumuler des visites afin de recevoir des récompenses.

Le système utilise une architecture distribuée avec communication REST synchrone et communication asynchrone via RabbitMQ.

---

## 1. Objectifs du projet

Les principaux objectifs de LoyaltyLoop sont :

- Gérer les commerces et leurs offres de fidélité.
- Gérer les informations des clients.
- Créer et suivre les cartes de fidélité.
- Enregistrer les visites des clients.
- Générer automatiquement des récompenses lorsque le seuil d'une offre est atteint.
- Envoyer des notifications après l'obtention d'une récompense.
- Sécuriser l'application avec une authentification JWT.

---

## 2. Architecture du projet

Le projet est organisé sous forme de Maven Multi-Module.

Il contient cinq microservices indépendants :

| Microservice | Port | Responsabilité |
|---|---:|---|
| Business Service | 8081 | Gestion des commerces et des offres |
| Customer Service | 8082 | Gestion des clients |
| Auth Service | 8083 | Inscription, connexion et JWT |
| Loyalty Service | 8084 | Cartes de fidélité, visites et récompenses |
| Notification Service | 8085 | Réception des événements et notifications |

### Structure du projet

```text
LoyaltyLoop/
│
├── pom.xml
│
├── business-service/
├── customer-service/
├── auth-service/
├── loyalty-service/
├── notification-service/
│
├── api-gateway/
├── config-server/
├── discovery-server/
│
└── README.md
```

Les trois dossiers api-gateway, config-server et discovery-server ne sont pas actuellement déclarés comme modules dans le POM Maven principal. Les cinq microservices du tableau constituent le périmètre fonctionnel intégré.

---

## 3. Technologies utilisées

### Backend
- Java 21
- Spring Boot 4.0.11
- Spring Web MVC
- Spring Data JPA
- Hibernate
- Spring Security

### Bases de données
- PostgreSQL 17
- Spring Data JPA
- Flyway pour les migrations SQL

### Communication
- REST API pour les communications synchrones
- RabbitMQ pour les communications asynchrones
- Spring AMQP
- Jackson JSON Message Converter

### Sécurité
- Spring Security
- JSON Web Token (JWT)

### Tests
- JUnit 5
- Mockito
- Spring Boot Test
- Maven Surefire

### Environnement
- Maven
- Docker
- IntelliJ IDEA / Visual Studio Code

---

## 4. Fonctionnement des microservices

### 4.1 Business Service

Ce service gère les commerces et leurs offres.

Fonctionnalités :
- Créer un commerce.
- Consulter les commerces.
- Supprimer un commerce.
- Créer une offre.
- Consulter les offres.
- Rechercher les offres d'un commerce.
- Consulter les offres actives.

Base de données : loyaltyloop_db

Port : 8081

### 4.2 Customer Service

Ce service gère les informations des clients.

Fonctionnalités :
- Ajouter un client.
- Consulter tous les clients.
- Consulter un client par identifiant.
- Modifier les informations d'un client.
- Supprimer un client.

Base de données : loyaltyloop_customer_db

Port : 8082

### 4.3 Auth Service

Ce service gère l'authentification et la sécurité.

Fonctionnalités :
- Inscription des utilisateurs.
- Connexion des utilisateurs.
- Génération de tokens JWT.
- Protection des routes nécessitant une authentification.

Le token JWT est utilisé pour authentifier les requêtes vers les routes protégées.

Durée de validité configurée : 24 heures.

Base de données : loyaltyloop_auth_db

Port : 8083

### 4.4 Loyalty Service

Ce service constitue le cœur de la plateforme de fidélisation.

Fonctionnalités :
- Vérifier l'existence d'un client.
- Récupérer une offre commerciale.
- Créer une carte de fidélité.
- Enregistrer les visites.
- Calculer la progression vers une récompense.
- Générer une récompense lorsque le seuil de visites est atteint.
- Publier un événement RabbitMQ après la création d'une récompense.

Base de données : loyaltyloop_loyalty_db

Port : 8084

### 4.5 Notification Service

Ce service traite les événements de récompense reçus depuis RabbitMQ.

Fonctionnement :
1. Le service écoute la file RabbitMQ.
2. Il reçoit un événement RewardCreatedEvent.
3. Il récupère l'identifiant du client et la description de la récompense.
4. Il crée une notification.
5. La notification est enregistrée avec le statut UNREAD.

Exemple de notification :

"Congratulations! You earned a reward: Un cafe gratuit"

Base de données : loyaltyloop_notification_db

Port : 8085

---

## 5. Communication entre microservices

### 5.1 Communication synchrone

Le Loyalty Service communique avec :

- Customer Service pour vérifier l'existence d'un client.
- Business Service pour récupérer les informations d'une offre.

Ces communications utilisent des appels REST.

### 5.2 Communication asynchrone avec RabbitMQ

RabbitMQ permet de transmettre les événements de récompense sans coupler directement le Loyalty Service au Notification Service.

Flux de communication :

```text
Customer
   |
   v
Loyalty Service
   |
   | Création d'une récompense
   v
RewardCreatedEvent
   |
   v
RabbitMQ
   |
   | Queue: notification.reward.created
   v
Notification Service
   |
   v
PostgreSQL
   |
   v
Notification enregistrée
```

La file utilisée est :

notification.reward.created

L'événement contient :

- rewardId
- customerId
- businessId
- offerId
- description

---

## 6. Gestion des bases de données et Flyway

Chaque microservice possède sa propre base de données PostgreSQL.

| Microservice | Base de données |
|---|---|
| Business Service | loyaltyloop_db |
| Customer Service | loyaltyloop_customer_db |
| Auth Service | loyaltyloop_auth_db |
| Loyalty Service | loyaltyloop_loyalty_db |
| Notification Service | loyaltyloop_notification_db |

Flyway assure la gestion des migrations de bases de données.

Les migrations SQL sont stockées dans :

```text
src/main/resources/db/migration/
```

La configuration utilise :

```yaml
spring:
  flyway:
    enabled: true
    locations: classpath:db/migration

  jpa:
    hibernate:
      ddl-auto: validate
```

Flyway crée et met à jour le schéma selon les migrations. Hibernate vérifie ensuite la cohérence du schéma.

---

## 7. API REST

### Business Service — Port 8081

| Méthode | Endpoint | Description |
|---|---|---|
| POST | /api/businesses | Créer un commerce |
| GET | /api/businesses | Lister les commerces |
| GET | /api/businesses/{id} | Consulter un commerce |
| DELETE | /api/businesses/{id} | Supprimer un commerce |
| POST | /api/offers | Créer une offre |
| GET | /api/offers | Lister les offres |
| GET | /api/offers/{id} | Consulter une offre |
| GET | /api/offers/business/{businessId} | Offres d'un commerce |
| GET | /api/offers/business/{businessId}/active | Offres actives |
| DELETE | /api/offers/{id} | Supprimer une offre |

### Customer Service — Port 8082

| Méthode | Endpoint | Description |
|---|---|---|
| POST | /api/customers | Créer un client |
| GET | /api/customers | Lister les clients |
| GET | /api/customers/{id} | Consulter un client |
| PUT | /api/customers/{id} | Modifier un client |
| DELETE | /api/customers/{id} | Supprimer un client |

### Auth Service — Port 8083

| Méthode | Endpoint | Description |
|---|---|---|
| POST | /api/auth/register | Inscription |
| POST | /api/auth/login | Connexion |
| GET | /api/auth/test | Tester l'authentification JWT |

La route /api/auth/test nécessite un token JWT valide.

### Loyalty Service — Port 8084

| Méthode | Endpoint | Description |
|---|---|---|
| POST | /api/loyalty/cards | Créer une carte |
| POST | /api/loyalty/cards/{cardId}/visits | Enregistrer une visite |
| GET | /api/loyalty/customers/{customerId}/cards | Consulter les cartes d'un client |

### Notification Service — Port 8085

Le service reçoit les événements via RabbitMQ. Aucun contrôleur REST de notification n'est actuellement documenté dans cette version.

---

## 8. Installation et configuration

### Prérequis

- JDK 21
- Maven
- Docker Desktop
- PostgreSQL 17
- RabbitMQ

### Infrastructure

Le projet nécessite :

**PostgreSQL**
- Hôte : localhost
- Port : 5433
- Utilisateur : loyaltyuser

Bases de données nécessaires :
- loyaltyloop_db
- loyaltyloop_customer_db
- loyaltyloop_auth_db
- loyaltyloop_loyalty_db
- loyaltyloop_notification_db

**RabbitMQ**
- Hôte : localhost
- Port AMQP : 5672
- Port Management : 15672

Les identifiants doivent correspondre à la configuration locale des services.

Les conteneurs Docker et les bases de données doivent être créés et disponibles avant le lancement des applications.

### Vérifier les conteneurs

```powershell
docker ps -a
```

Démarrer les conteneurs déjà créés :

```powershell
docker start loyaltyloop-db
docker start loyaltyloop-rabbitmq
```

Vérifier PostgreSQL :

```powershell
docker exec loyaltyloop-db pg_isready -U loyaltyuser -d loyaltyloop_db
```

---

## 9. Compilation et tests

Depuis le dossier racine LoyaltyLoop :

### Vérifier la compilation

```powershell
mvn -f pom.xml clean compile
```

### Exécuter tous les tests

```powershell
mvn -f pom.xml clean test
```

### Construire le projet

```powershell
mvn -f pom.xml clean package
```

### Résultats des tests

Les cinq microservices ont été testés avec succès.

| Microservice | Tests réussis |
|---|---:|
| Business Service | 1 |
| Customer Service | 9 |
| Auth Service | 10 |
| Loyalty Service | 11 |
| Notification Service | 3 |
| **Total** | **34** |

Résultat de la dernière exécution globale :

- 34 tests réussis.
- 0 échec.
- 0 erreur.
- BUILD SUCCESS.

---

## 10. Lancement des microservices

Démarrer PostgreSQL et RabbitMQ avant les applications.

Depuis le dossier racine, ouvrir cinq terminaux PowerShell distincts.

**Terminal 1 — Business Service**

```powershell
mvn -f business-service/pom.xml spring-boot:run
```

**Terminal 2 — Customer Service**

```powershell
mvn -f customer-service/pom.xml spring-boot:run
```

**Terminal 3 — Auth Service**

```powershell
mvn -f auth-service/pom.xml spring-boot:run
```

**Terminal 4 — Notification Service**

```powershell
mvn -f notification-service/pom.xml spring-boot:run
```

**Terminal 5 — Loyalty Service**

```powershell
mvn -f loyalty-service/pom.xml spring-boot:run
```

Laisser les cinq terminaux ouverts pendant l'exécution.

---

## 11. Scénario de démonstration

Le scénario principal permet de démontrer le fonctionnement de la fidélisation.

1. Créer ou inscrire un client.
2. Créer un commerce.
3. Définir une offre de fidélité avec un seuil de visites.
4. Créer une carte de fidélité pour le client.
5. Enregistrer les visites successives.
6. Atteindre le seuil défini par l'offre.
7. Vérifier la génération de la récompense.
8. Vérifier la publication de l'événement RabbitMQ.
9. Vérifier la réception de l'événement par Notification Service.
10. Vérifier l'enregistrement de la notification dans PostgreSQL.

Un test d'authentification peut également être présenté avec l'inscription, la connexion et l'accès à une route protégée par JWT.

---

## 12. Sécurité et bonnes pratiques

Les secrets ne doivent pas être publiés dans le dépôt Git.

Avant toute publication :
- Externaliser les mots de passe PostgreSQL.
- Externaliser les identifiants RabbitMQ.
- Externaliser la clé de signature JWT.
- Utiliser des variables d'environnement.
- Ne jamais versionner les tokens ou les fichiers contenant des secrets.

---

## 13. Auteur et contexte académique

**Projet :** LoyaltyLoop
**Type :** Application backend basée sur une architecture microservices
**Framework :** Spring Boot
**Langage :** Java 21
**Architecture :** Maven Multi-Module

---

## Conclusion

LoyaltyLoop met en œuvre une architecture distribuée composée de cinq microservices indépendants.

Le projet intègre les communications synchrones REST, les événements asynchrones RabbitMQ, la sécurisation JWT, la gestion des bases de données avec PostgreSQL et les migrations avec Flyway.

Les cinq microservices disposent de tests automatisés et la suite globale a été exécutée avec succès.
