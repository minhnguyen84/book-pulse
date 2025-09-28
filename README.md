# Book Pulse

**Book Pulse** est un micro-service en **Java Spring Boot** qui agrège les likes provenant de différentes plateformes sociales via **Kafka**, et expose des métriques d’engagement par livre (total et par plateforme) via une API REST.

---

## Fonctionnalités
- Consommation des événements de likes depuis un topic Kafka.
- Agrégation des likes par **livre** (identifié par son nom et auteur) et par **plateforme**.
- Exposition des données agrégées via une API REST JSON.
- Création et consultation des livres via l'API REST.

---

## Stack technique
- **Java 25**
- **Spring Boot 3+** (Web, Kafka, Data JPA)
- **Spring Cloud Stream**
- **Apache Kafka** 
- **PostgreSQL** ou **H2** (stockage des agrégations)
- **Docker / Docker Compose**

---

##  Architecture
```mermaid
sequenceDiagram
  participant TW as Platform
  participant K as Kafka (topic: book-likes)
  participant C as Book Pulse - KafkaConsumer
  participant S as AggregationService
  participant D as DB
  participant A as REST API Client

  TW->>K: produce LikeEvent(bookId, platform)
  C-->>K: subscribe & poll
  C->>S: process(event)
  S->>D: upsert counts (bookId, platform, total)
  A->>S: GET /books/{id}/likes
  S->>D: read aggregates
  S-->>A: { totalLikes, byPlatform }


```
