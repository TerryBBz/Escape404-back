# Escape404 - Backend API

Application backend d'escape game numérique développée avec Spring Boot dans le cadre d'un projet de Concepteur Développeur d'Applications.

## Description

Escape404 est une application backend d'escape game mono-utilisateur. Le système gère des parcours d'énigmes via des manifests JSON et expose une API REST.

### Fonctionnalités principales

- Parcours d'énigmes configurables (QCM, saisie libre, booléen)
- API REST avec CORS
- Base de données H2 intégrée
- Chargement automatique des parcours au démarrage

## Technologies

- **Java 17**
- **Spring Boot 3.2.1**
- **Spring Data JPA**
- **Base de données H2** (file-based)
- **Maven** (gestionnaire de dépendances)
- **Logback** (logging avancé)

## Prérequis

- Java 17 ou supérieur
- Maven 3.6+
- Un navigateur web (pour H2 Console)

### Vérification de l'environnement

```bash
java -version
mvn -version
```

## Installation

### 1. Récupération du projet

```bash
git clone <url-du-repo>
cd projet-escape404-back
```

### 2. Installation des dépendances

```bash
./mvnw clean install
```

### 3. Démarrage de l'application

```bash
./mvnw spring-boot:run
```

L'application sera accessible sur `http://localhost:8080`

### 4. Accès aux services

- **API Parcours** : `http://localhost:8080/parcours`
- **API Puzzles** : `http://localhost:8080/puzzles`
- **Console H2** : `http://localhost:8080/h2-console`
  - JDBC URL : `jdbc:h2:file:./data/escape404db`
  - Username : `admin`
  - Password : `admin`

## Configuration

### Base de données H2

Configuration par défaut dans `application.properties` :

```properties
spring.application.name=escape404-back
spring.datasource.url=jdbc:h2:file:./data/escape404db
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=admin
spring.datasource.password=admin

spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.h2.console.enabled=true
```

### Chargement automatique des données

Au démarrage, l'application charge automatiquement tous les parcours depuis `src/main/resources/dataParcours/` via leurs fichiers `manifest.json` avec validation des schémas et vérification de l'intégrité des routes.

## Ajout de parcours

Pour ajouter un nouveau parcours :

1. Créer un dossier `src/main/resources/dataParcours/mon_parcours/`
2. Ajouter un fichier `manifest.json` avec la structure :

```json
{
  "schemaVersion": 1,
  "id": "mon_parcours",
  "title": "Titre du Parcours",
  "author": "Auteur",
  "start": "p1",
  "puzzles": {
    "p1": {
      "type": "qcm",
      "prompt": "Question ?",
      "image": "images/enigme1.png",
      "choices": ["Option A", "Option B"],
      "routes": {
        "Option A": "p2",
        "Option B": "end_win"
      }
    }
  }
}
```

3. Ajouter les images dans `mon_parcours/images/`
4. Redémarrer l'application

**Types supportés** : `qcm`, `text`, `boolean`
**Routes** : `"*"` pour joker, `end_win`/`end_lose` pour fin de parcours

## API Endpoints

L'application expose une API REST sur `http://localhost:8080` :

- **CORS activé** pour `http://localhost:4200`
- **Endpoints principaux** :
  - `GET /parcours` - Liste des parcours
  - `GET /puzzles/{id}` - Énigme spécifique
  - `GET /puzzles/image/{parcoursId}/{filename}` - Images

## Tests

```bash
# Exécuter tous les tests
./mvnw test
```

Le projet dispose de tests unitaires et d'intégration couvrant les controllers, services, et le chargement des manifests JSON.

## Développement

### Console H2
Accessible sur `http://localhost:8080/h2-console` pour visualiser les données :
- **URL** : `jdbc:h2:file:./data/escape404db`
- **User** : `admin` / **Password** : `admin`

## Contraintes techniques

- **Mono-utilisateur** : Pas de gestion multi-joueurs
- **Interface simple** : Pas de graphismes complexes
- **Architecture extensible** : Facilité d'ajout de nouveaux types d'énigmes
- **Testabilité** : Structure claire pour les tests

## Notes de développement

Ce projet a été développé dans le cadre d'une formation Concepteur Développeur d'Applications en suivant une approche agile avec micro-sprints. L'intelligence artificielle a été utilisée pour assister dans la création des tests unitaires et d'intégration ainsi que dans le développement du système de bootstrap automatique des données.

## Licence

Projet académique - Formation Concepteur Développeur d'Applications