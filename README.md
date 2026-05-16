# Board Game Rental

Krátký README pro kontrolu v GitLabu. Detailní popis je v `README_PROJEKT.md`.

## Použité technologie
- **Jazyk / platforma:** Java 21
- **Framework:** Spring Boot / Spring Cloud
- **API:** REST
- **DB:** relační databáze přes Spring Data JPA + H2
- **Security:** OAuth2 / JWT přes Keycloak
- **Messaging:** Kafka
- **Cache:** Hazelcast
- **Search:** Elasticsearch
- **Architektura:** microservices + event-driven komunikace (Kafka)

## Jak projekt vybuildit a spustit
### Build
```powershell
.\mvnw.cmd clean package -DskipTests
```

### Testy
```powershell
.\mvnw.cmd test
```

### Spuštění infrastruktury a služeb
```powershell
docker-compose up -d
```

### Zastavení / vyčištění
```powershell
docker-compose down
docker-compose down -v
```

### Poznámky k inicializaci
- Keycloak admin účet je v `docker-compose.yml`: `admin / admin`
- Startuje se přes `docker-compose.yml` a `infra/application.yml`
- Po prvním spuštění se doménová data zakládají přes API nebo testy; v repu není `data.sql`

## Kde co najdeš v kódu
- `services/api-gateway` – gateway, routování, OAuth2, token relay
- `services/user-service` – registrace, login, správa uživatelů
- `services/catalog-service` – katalog her, recenze, Elasticsearch, cache, logging interceptor
- `services/warehouse-service` – sklad, položky, integrace na katalog/loan
- `services/loan-service` – žádosti o půjčku, Kafka producer/consumer, state machine
- `services/discovery-server` – Eureka registry

## Povinné body zadání – co je hotové a kde to je
| Požadavek | Stav | Kde to hledat |
|---|:---:|---|
| Vhodná technologie a jazyk | ✅ | `pom.xml`, `services/*/pom.xml` |
| README s popisem co je hotové | ✅ | tento soubor + `README_PROJEKT.md` |
| Použití DB | ✅ | `services/*/src/main/java/.../model`, `repository`, `pom.xml` |
| Vhodná architektura | ✅ | microservices + Kafka event-driven flow |
| Inicializační postup | ✅ | `docker-compose.yml`, sekce výše |
| 4 use cases implementované | ✅ | UC1–UC4 níže |
| Min. 5 design patternů | ✅ | viz sekce níže |

## Volitelné body – stav
| Požadavek | Stav | Kde to hledat |
|---|:---:|---|
| Cache | ✅ | `services/catalog-service/.../service/CatalogService.java`, `services/warehouse-service/.../service/WarehouseService.java`, `HazelcastConfig.java` |
| Messaging (Kafka/JMS) | ✅ | `services/loan-service/.../kafka`, `services/user-service/.../kafka`, `services/warehouse-service/.../kafka` |
| Security | ✅ | `services/*/src/main/resources/application.yml`, `services/*/config/SecurityConfig.java` |
| REST | ✅ | všechny controllery |
| Elasticsearch | ✅ | `services/catalog-service/.../search`, `services/catalog-service/pom.xml` |
| Interceptor | ✅ | `services/catalog-service/.../interceptor/LoggingInterceptor.java` + `config/WebMvcConfig.java` |

## Endpointy, které máš volat pro kontrolu
Vybrané endpointy jsou **schválně veřejné**, aby šly jednoduše volat při kontrole, ukázce a testování bez složitého nastavování tokenu u každého kroku.

### UC1 – registrace a login
- `POST /api/auth/register`
- `POST /api/auth/login`

**Kde:** `services/user-service/src/main/java/.../controller/AuthController.java`

### UC2 – prohlížení katalogu
- `GET /api/catalog`
- `GET /api/catalog/board-games/{gameId}`
- `GET /api/catalog/reviews`

**Kde:** `services/catalog-service/src/main/java/.../controller/CatalogController.java`

### UC3 – vyhledávání přes Elasticsearch
- `GET /api/catalog/board-games/search?category=Strategy`

**Kde:** `services/catalog-service/src/main/java/.../search`, `services/catalog-service/src/main/resources/application.yml`

### UC4 – půjčka + Kafka
- `POST /api/loans/request` – producer event do `loan-events`
- `GET /api/loans/requests` – kontrola žádostí
- `PUT /api/loans/requests/{loanId}/approve` – spustí saga a `payment-events`
- `PUT /api/loans/requests/{loanId}/reject`
- `PUT /api/loans/{loanId}/return`

**Kde:** `services/loan-service/src/main/java/.../controller/BoardGameLoanController.java`, `.../kafka/LoanEventProducer.java`, `.../kafka/LoanSagaEventListener.java`

## Cache – aktivní GET body ke kontrole
Aktivní cache je přes `@Cacheable`.
- `GET /api/catalog` → cache `boardGames`
- `GET /api/catalog/reviews` → cache `reviews`

Další cacheované metody jsou v servisech:
- `services/catalog-service/src/main/java/.../service/CatalogService.java`
- `services/warehouse-service/src/main/java/.../service/WarehouseService.java`

Pasivní cache zde není implementovaná.

## Kafka – jak ověřit producer/consumer
I tady jsou kontrolní endpointy nastavené tak, aby se daly snadno vyvolat ručně; samotná Kafka je pak vidět v topicu a v konzumentských logách.

### Producer
1. Zavolej `POST /api/loans/request`
2. Sleduj topic `loan-events`

### Consumer
1. Zavolej `PUT /api/loans/requests/{loanId}/approve`
2. Sleduj topic `payment-events`
3. Konzumenti jsou i v:
   - `services/user-service/src/main/java/.../kafka/LoanEventListener.java`
   - `services/warehouse-service/src/main/java/.../kafka/LoanEventListener.java`
   - `services/loan-service/src/main/java/.../kafka/LoanSagaEventListener.java`

## Security
- Implementace: **OAuth2 Resource Server + JWT přes Keycloak**
- Konfigurace: `services/*/src/main/resources/application.yml`
- Security třídy: `services/*/src/main/java/.../config/SecurityConfig.java`
- Gateway: `services/api-gateway/src/main/java/cz/cvut/fel/nss/api_gateway/config/SecurityConfig.java`

## Interceptor
- Logging interceptor: `services/catalog-service/src/main/java/fel/cvut/nss/catalog_service/interceptor/LoggingInterceptor.java`
- Registrace: `services/catalog-service/src/main/java/fel/cvut/nss/catalog_service/config/WebMvcConfig.java`
- Co dělá: loguje incoming request a response status

## Design patterns
Bez separátního `patterns` balíčku, vše je tam, kde se používá.

- **Factory** – `services/user-service/src/main/java/fel/cvut/nss/user_service/factory/UserFactory.java`
- **Strategy** – `services/user-service/src/main/java/fel/cvut/nss/user_service/service/*Karma*Strategy.java`
- **Template Method** – `services/catalog-service/src/main/java/fel/cvut/nss/catalog_service/template/AbstractBoardGameSearchSyncTemplate.java`
- **Observer** – `services/loan-service/src/main/java/fel/cvut/nss/loan_service/observer/*`
- **State** – `services/loan-service/src/main/java/fel/cvut/nss/loan_service/state/*`
- **Interface/abstrakce** – `services/*/src/main/java/.../service/*Interface.java`

## Use cases implementované
- **UC1:** registrace + login uživatele
- **UC2:** prohlížení katalogu her
- **UC3:** vyhledávání her přes Elasticsearch
- **UC4:** vytvoření / schválení / zamítnutí půjčky a Kafka flow

## GitLab checklist
Tohle má být v GitLabu k odevzdání a kontrole:
- feature větve
- merge requesty
- release větev s verzí
- commity od každého člena týmu

---

Pokud chceš detailní vysvětlení endpointů nebo flow, otevři `README_PROJEKT.md`.

