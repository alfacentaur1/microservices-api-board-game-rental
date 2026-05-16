# Board Game Rental - Microservices Project

Distribuovaný systém pro pronajímání deskovních her s mikroslužbami, Elasticsearch, Kafka, OAuth2 a design patterns.

---

## 📋 Přehled Projektu

### Mikroservices

| Service | Port | Popis |
|---------|------|-------|
| **API Gateway** | 8080 | Entry point, routing, security |
| **Discovery Server** (Eureka) | 8761 | Service registry |
| **User Service** | 8081 | User management, authentication |
| **Catalog Service** | 8082 | Board games, categories, reviews |
| **Warehouse Service** | 8083 | Inventory management |
| **Loan Service** | 8084 | Loan requests, payments |

---

## 🚀 Jak Vybuildit a Spustit

### Předpoklady
- Java 21+
- Maven 3.8+
- Docker & Docker Compose
- Git

### 1. Clone Repository
```bash
git clone <repository-url>
cd boardgamerental
```

### 2. Build All Services
```bash
# Kompilace a balení všech modulů (bez testů)
./mvnw.cmd clean package -DskipTests

# Nebo konkrétní modul:
./mvnw.cmd -pl services/catalog-service clean package -DskipTests
```

### 3. Spuštění s Docker Compose

⚠️ **DŮLEŽITÉ:** Pořadí spuštění služeb je kritické!

```bash
# Spustit všechny služby (Keycloak, Elasticsearch, Kafka, microservices)
docker-compose up --build

# Spustit bez rebuild
docker-compose up

# Spustit v Background
docker-compose up -d

# Zastavit services
docker-compose down
```

**Pořadí spuštění (automaticky zajišťuje docker-compose skrz `depends_on`):**

1. **Keycloak** (Auth Server) - Port 8080 (Auth URL)
2. **Elasticsearch** - Port 9200 (Search engine)
3. **Kafka** + **Zookeeper** - Port 9092 (Event streaming)
4. **Discovery Server** (Eureka) - Port 8761 - *NEJDŘÍV se musí spustit!*
5. **API Gateway** - Port 8080 - *Poté se registruje do Euréky*
6. **User Service** - Port 8081 - *Poté ostatní services*
7. **Catalog Service** - Port 8082
8. **Warehouse Service** - Port 8083
9. **Loan Service** - Port 8084

**Čekací doba:** Počítejte s 15-30 sekundami, než se všechny služby inicializují a zaregistrují v Discovery Server.

**Pokud se služby nepokončují korektně:**
```bash
# Zastavit vše
docker-compose down

# Očistit volume data (postgres, elasticsearch, kafka)
docker-compose down -v

# Znovu spustit
docker-compose up --build
```

### 4. Ověření, zda běží
```powershell
# Check Discovery Server (Eureka)
curl http://localhost:8761

# Check API Gateway
curl http://localhost:8080/actuator/health

# Check Elasticsearch
curl http://localhost:9200/_cluster/health

# Check Kafka
docker exec boardgamerental-kafka-1 kafka-topics --bootstrap-server localhost:9092 --list
```

### 5. Logy Services
```bash
# Sledovat logy všech kontejnerů
docker-compose logs -f

# Logy konkrétní služby
docker-compose logs -f catalog-service

# Logy posledních 100 řádků
docker-compose logs --tail=100 user-service
```

---

## 🔐 Security & Authentication

### OAuth2 s Keycloak

**Konfigurace:**
- **Keycloak URL**: `http://localhost:8080/realms/boardgamerental`
- **Realm**: `boardgamerental`
- **Default User**: 
  - Username: `testuser`
  - Password: `password`

**Soubory s konfigurací:**
- `infra/application.yml` - Keycloak server (Auth provider)
- `services/*/src/main/java/**/config/SecurityConfig.java` - Per-service security

**Implementace Security (JWT + OAuth2 Resource Server):**

#### API Gateway (`services/api-gateway/src/main/java/cz/cvut/fel/nss/api_gateway/config/SecurityConfig.java`)
```java
// Gateway performs centralized authentication/authorization
// Routes authenticated requests to backend services
.authorizeHttpRequests(auth -> auth
    .requestMatchers(
        "/api/auth/**",       // Public auth endpoints
        "/api/users/register", // Public registration
        "/v3/api-docs/**",    // Swagger docs
        "/swagger-ui/**"      // Swagger UI
    ).permitAll()
    .anyRequest().authenticated()
)
.oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(...)))
```

#### Backend Services
```java
// Each service verifies JWT independently
.authorizeHttpRequests(auth -> auth
    .requestMatchers(
        "/api/auth/**",
        "/api/loans/**",      // Public loan endpoints (no hasRole)
        "/api/catalog",
        "/api/catalog/board-games/**",
        "/v3/api-docs/**",
        "/swagger-ui/**"
    ).permitAll()
    .anyRequest().authenticated()
)
```

**Role-Based Access Control (RBAC):**
```java
@PreAuthorize("hasRole('ADMIN')")           // Only ADMIN role
public ResponseEntity<...> addBoardGame(...) { ... }

@PreAuthorize("hasRole('USER')")            // USER or ADMIN
public ResponseEntity<...> addReview(...) { ... }
```

---

## 📍 Endpointy & Use Cases

Vybrané endpointy jsou **schválně veřejné**, aby šly jednoduše volat při kontrole, demo ukázce a základním testování bez složitého nastavování tokenu u každého kroku.

| Endpoint | Metoda | Popis |
|---|:---:|---|
| `POST /api/auth/register` | POST | Registrace nového uživatele (PUBLIC) |
| `POST /api/auth/login` | POST | Přihlášení / získání JWT tokenu (PUBLIC) |
| `GET /api/catalog` | GET | Získání seznamu všech deskových her (PUBLIC) |
| `GET /api/catalog/board-games/search?category=<kategorie>` | GET | Public full-text / filtrovací vyhledávání (PUBLIC) |

Krátké příklady (PowerShell):

```powershell
# 1) Registrace
curl -X POST http://localhost:8080/api/auth/register -H 'Content-Type: application/json' -d '{"username":"john_doe","password":"password123","email":"john@example.com","userRole":"USER"}'

# 2) Přihlášení (vrátí JWT v odpovědi)
curl -X POST http://localhost:8080/api/auth/login -H 'Content-Type: application/json' -d '{"username":"john_doe","password":"password123"}'

# 3) Vypsání všech her (bez tokenu)
curl -X GET http://localhost:8080/api/catalog

# 4) Vyhledávání podle kategorie (např. Strategy)
curl -X GET "http://localhost:8080/api/catalog/board-games/search?category=Strategy"
```

Poznámka: Response z loginu bude obsahovat access token; ten poté přidejte do hlavičky `Authorization` pro chráněné požadavky.
```

---

### UC2: Get All Board Games (Public Browse)
**Use Case**: Uživatel si prohlížegn všechny dostupné deskovní hry - žádná autentizace.

| Endpoint | Metoda | Popis | Role | Soubor |
|----------|--------|-------|------|--------|
| `GET /api/catalog` | GET | Vypis všechny hry | PUBLIC | `catalog-service/CatalogController.java:167` |
| `GET /api/catalog/board-games/{gameId}` | GET | Detaily jedné hry | PUBLIC | `catalog-service/CatalogController.java:95` |
| `GET /api/catalog/reviews` | GET | Vypis všechny recenze | PUBLIC | `catalog-service/CatalogController.java:177` |

**CURL Příklady:**
```bash
# 1. Vypis všechny hry (bez tokenu - VEŘEJNÉ!)
curl -X GET http://localhost:8080/api/catalog

# Response: 200 OK
# [
#   {"id": 1, "name": "Catan", "manufacturer": "Catan Studios", "price": 49.99},
#   {"id": 2, "name": "Risk", "manufacturer": "Hasbro", "price": 39.99}
# ]

# 2. Detaily konkrétní hry
curl -X GET http://localhost:8080/api/catalog/board-games/1

# Response: 200 OK
# {
#   "id": 1,
#   "name": "Catan",
#   "description": "Resource trading game",
#   "manufacturer": "Catan Studios",
#   "price": 49.99,
#   "categories": ["Strategy", "Trading"],
#   "warehouseItems": [
#     {"id": 101, "serialNumber": "CATAN001", "available": true}
#   ]
# }

# 3. Vypis všechny recenze
curl -X GET http://localhost:8080/api/catalog/reviews

# Response: 200 OK
# [
#   {"id": 1, "comment": "Great game!", "value": 5, "boardGameId": 1},
#   {"id": 2, "comment": "Fun for family", "value": 4, "boardGameId": 2}
# ]
```

---

### UC3: Search Board Games by Category (Elasticsearch Public Search)
**Use Case**: Uživatel vyhledává hry podle kategorie - full-text search bez přihlášení.

| Endpoint | Metoda | Popis | Role | Soubor |
|----------|--------|-------|------|--------|
| `GET /api/catalog/board-games/search?category=Strategy` | GET | Vyhledej hry v kategorii | PUBLIC | `catalog-service/CatalogController.java:152` |

**Elasticsearch Implementace:**
- **Index**: `board_games`
- **Document Mapping**: `BoardGameDocument.java` (43 řádků)
  - `id` (Long)
  - `name` (Text, standard analyzer) - Full-text search
  - `manufacturer` (Keyword) - Exact match
  - `price` (Double) - Range queries
  - `categories` (Keyword) - Filtering
- **Repository Methods**: `BoardGameSearchRepository.java` (38 řádků)
  - `findByCategories(String)` - Hledej po kategorii
  - `findByNameContainingIgnoreCase(String)` - Textové hledání
  - `findByManufacturer(String)` - Přesné hledání
  - `findByPriceBetween(BigDecimal, BigDecimal)` - Range query
- **Service**: `ElasticBoardGameSearchService.java` (108 řádků)
  - Implementuje `BoardGameSearchInterface`
  - Error handling s try-catch
  - Logging pro debugging

**CURL Příklady:**
```bash
# 1. Vyhledej hry v kategorii "Strategy"
curl -X GET "http://localhost:8080/api/catalog/board-games/search?category=Strategy"

# Response: 200 OK
# {
#   "data": [
#     {"id": 1, "name": "Catan", "categories": ["Strategy", "Trading"], "price": 49.99},
#     {"id": 3, "name": "Chess", "categories": ["Strategy", "Classic"], "price": 19.99}
#   ]
# }

# 2. Přímý přístup k Elasticsearch (pro debug)
curl -X GET "http://localhost:9200/board_games/_search" \
  -H "Content-Type: application/json" \
  -d '{"query": {"match": {"categories": "Strategy"}}}'

# 3. Full-text vyhledávání po názvu
curl -X GET "http://localhost:9200/board_games/_search" \
  -H "Content-Type: application/json" \
  -d '{"query": {"match": {"name": "Catan"}}}'

# 4. Range query - cena mezi 20-60
curl -X GET "http://localhost:9200/board_games/_search" \
  -H "Content-Type: application/json" \
  -d '{"query": {"range": {"price": {"gte": 20, "lte": 60}}}}'
```

**Kde je Elasticsearch použit:**
- **Config**: `services/catalog-service/src/main/resources/application.properties:2`
  ```
  spring.elasticsearch.uris=http://localhost:9200
  ```
- **Dependency**: `services/catalog-service/pom.xml:63` - `spring-boot-starter-data-elasticsearch`
- **Docker**: `docker-compose.yml` - Elasticsearch na port 9200
- **Inicializace**: Automatická při `save()` - nemusíš nic dělat manuálně

---

### UC4: Create Loan Request (Public Loan Creation)
**Use Case**: Uživatel si vytvoří žádost o pronájem hry - bez autorizace, Kafka event published.

Stejně jako u dalších kontrolních endpointů jsou i zde veřejné volby ponechané záměrně, aby šlo Kafka flow snadno ověřit ručně.

| Endpoint | Metoda | Popis | Role | Soubor |
|----------|--------|-------|------|--------|
| `POST /api/loans/request` | POST | Vytvoř žádost o pronájem | PUBLIC | `loan-service/BoardGameLoanController.java:45` |
| `GET /api/loans/requests` | GET | Vypis všechny žádosti | PUBLIC | `loan-service/BoardGameLoanController.java:63` |

**Kafka Implementace:**
- **Producer**: `services/loan-service/src/main/java/fel/cvut/nss/loan_service/kafka/LoanEventProducer.java`
  ```java
  public void publishAfterCommit(LOAN_EVENT_TYPE type, BoardGameLoan loan, BigDecimal price)
  ```
- **Topics**:
  - `loan-events` - Loan lifecycle (CREATED, APPROVED, REJECTED, RETURNED)
  - `payment-events` - Payment saga (triggered by LOAN_REQUEST_APPROVED)
- **Consumer**: `services/loan-service/src/main/java/fel/cvut/nss/loan_service/kafka/LoanSagaEventListener.java`
  ```java
  @KafkaListener(topics = "payment-events", groupId = "loan-service-group")
  public void listenPaymentEvents(PaymentEventMessage message)
  ```
- **Events Emitted**:
  - `LOAN_REQUEST_CREATED` → Když POST /api/loans/request
  - `LOAN_REQUEST_APPROVED` → Při PUT /api/loans/requests/{id}/approve (admin)
  - `LOAN_REQUEST_REJECTED` → Při PUT /api/loans/requests/{id}/reject (admin)
  - `LOAN_RETURNED` → Při PUT /api/loans/{id}/return

**CURL Příklady:**
```bash
# 1. Vytvoř žádost o pronájem
curl -X POST http://localhost:8080/api/loans/request \
  -H "Content-Type: application/json" \
  -d '{
    "boardGameId": 1,
    "dueDate": "2026-06-15",
    "paymentMethodId": 1,
    "note": "3 týdny pronájmu"
  }'

# Response: 201 Created
# {
#   "data": {
#     "id": 1,
#     "userId": 123,
#     "boardGameId": 1,
#     "status": "PENDING",
#     "requestedAt": "2026-05-17",
#     "dueDate": "2026-06-15",
#     "note": "3 týdny pronájmu"
#   }
# }

# ✅ KAFKA EVENT: LOAN_REQUEST_CREATED je publikován!

# 2. Vypis všechny žádosti
curl -X GET http://localhost:8080/api/loans/requests

# Response: 200 OK
# {
#   "data": [
#     {"id": 1, "userId": 123, "boardGameId": 1, "status": "PENDING"},
#     {"id": 2, "userId": 456, "boardGameId": 2, "status": "APPROVED"}
#   ]
# }

# 3. Sleduj Kafka messages (loan-events topic)
docker exec boardgamerental-kafka-1 kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic loan-events \
  --from-beginning

# Output:
# {"eventType": "LOAN_REQUEST_CREATED", "loanId": 1, "timestamp": "..."}

# 4. Sleduj payment-events topic (když je loan schválen - ADMIN operace)
docker exec boardgamerental-kafka-1 kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic payment-events \
  --from-beginning

# Output:
# {"eventType": "PAYMENT_INITIATED", "loanId": 1, "amount": 49.99, "..."}
```

**Config Kafka:**
- `services/loan-service/src/main/resources/application.yml:12`
  ```yaml
  kafka:
    bootstrap-servers: localhost:9092
    admin:
      auto-create: false
    producer/consumer config...
  ```
- **Docker**: `docker-compose.yml` - Kafka na port 9092
- **Topics**: Vytvořeny automaticky nebo manuálně:
  ```bash
  docker exec boardgamerental-kafka-1 kafka-topics --create \
    --bootstrap-server localhost:9092 \
    --topic loan-events \
    --partitions 1
  ```

---

## 💾 Caching

### Implementace

**Active Cache** (Inline caching s `@Cacheable` a `@CacheEvict`)

| Service | Metoda | Cache Name | Soubor | Řádek |
|---------|--------|-----------|--------|-------|
| CatalogService | `getAllBoardGames()` | `boardGames` | `catalog-service/CatalogService.java` | 235 |
| CatalogService | `getAllReviews()` | `reviews` | `catalog-service/CatalogService.java` | 248 |
| WarehouseService | `getFilteredBoardGameItems(Long)` | `boardGameItems` | `warehouse-service/WarehouseService.java` | 104 |

**Konfigurační Soubory:**
- `services/catalog-service/src/main/java/**/CachingConfig.java` - Hazelcast setup
- `infra/application.yml` - Global caching config (Distributed cache)

**Ověření Cache:**
```bash
# 1. Vypis všechny hry (MISS - load z DB)
curl -X GET http://localhost:8080/api/catalog

# (Odpověď z databáze, zaznamená se do cache)

# 2. Znovu vypis hry (HIT - vráceno z cache)
curl -X GET http://localhost:8080/api/catalog

# 3. Vytvoř novou hru (EVICT - cache se vyčistí)
curl -X POST http://localhost:8080/api/catalog/board-games \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name": "Risk", ...}'

# 4. Znovu vypis (MISS - znovu z DB)
curl -X GET http://localhost:8080/api/catalog
```

**Hazelcast Dashboard:**
- URL: `http://localhost:8080` (exposeddo skrz gateway)
- Monitoring: `docker-compose logs -f catalog-service | grep -i cache`

---

## 🎯 Design Patterns Implementace

### 1. Factory Pattern
**Soubor:** `services/user-service/src/main/java/fel/cvut/nss/user_service/factory/UserFactory.java`
**Umístění:** V `user-service` balíčku `factory` (NE v separátním `patterns`)
**Popis:** Centralizovaný vytváření objektů `User` z různých zdrojů (Keycloak, DTOs).
**Použití:**
```java
// UserService.java
User user = userFactory.fromKeycloak(keycloakRepresentation);
User user = userFactory.createFromDTO(userDTO);
```

### 2. Strategy Pattern
**Soubor:** `services/user-service/src/main/java/fel/cvut/nss/user_service/service/`
- `KarmaAdjustmentStrategy.java` (interface)
- `IncreaseKarmaStrategy.java` (implementace)
- `DecreaseKarmaStrategy.java` (implementace)

**Umístění:** V `user-service` balíčku `service` (NE v separátním `patterns`)
**Popis:** Variabilní chování pro úpravu karmy - zvýšení nebo snížení.
**Použití:**
```java
// UserService.java
KarmaAdjustmentStrategy strategy = isPositive ? 
    new IncreaseKarmaStrategy() : 
    new DecreaseKarmaStrategy();
strategy.adjustKarma(user, delta);
```

### 3. Template Method Pattern
**Soubor:** `services/catalog-service/src/main/java/fel/cvut/nss/catalog_service/sync/`
- `AbstractBoardGameSearchSyncTemplate.java` (abstract)
- `BoardGameSearchSyncService.java` (konkrétní implementace)

**Umístění:** V `catalog-service` balíčku `sync` (NE v separátním `patterns`)
**Popis:** Definuje skelet pro synchronizaci hry do Elasticsearch.
**Použití:**
```java
// BoardGameSearchSyncService.java extends AbstractBoardGameSearchSyncTemplate
@Override
protected void validate(BoardGame bg) { ... }
@Override
protected void transform(BoardGame bg) { ... }
@Override
protected void persistToSearch(BoardGame bg) { ... }
```

### 4. Interface/Adapter Pattern
**Soubory:**
- `services/catalog-service/src/main/java/fel/cvut/nss/catalog_service/service/CatalogServiceInterface.java`
- `services/user-service/src/main/java/fel/cvut/nss/user_service/service/UserServiceInterface.java`
- `services/warehouse-service/src/main/java/fel/cvut/nss/warehouse_service/service/WarehouseServiceInterface.java`
- `services/loan-service/src/main/java/fel/cvut/nss/loan_service/service/LoanServiceInterface.java`
- `services/catalog-service/src/main/java/fel/cvut/nss/catalog_service/search/BoardGameSearchInterface.java`

**Umístění:** V každém `service` balíčku (dělení zodpovědnosti)
**Popis:** Abstrakce business logiky. Controllery volají interface, ne konkrétní implementaci.
**Použití:**
```java
// CatalogController.java
private final CatalogServiceInterface catalogService;  // Interface, ne CatalogService třída
public CatalogController(CatalogServiceInterface catalogService) { ... }
```

**Přínosy:**
- ✅ Testovatelnost (mock interface)
- ✅ Flexibility (snadná výměna implementace)
- ✅ Loose coupling

### 5. Observer Pattern
**Soubory:**
- `services/loan-service/src/main/java/fel/cvut/nss/loan_service/observer/LoanObserver.java` (interface)
- `services/loan-service/src/main/java/fel/cvut/nss/loan_service/observer/LoanObservable.java` (interface)
- `services/loan-service/src/main/java/fel/cvut/nss/loan_service/observer/LoanEventObserver.java` (konkrétní implementace)

**Umístění:** V `loan-service` balíčku `observer` (NE v separátním `patterns`)
**Popis:** 
- Decouples loan state changes od event handling
- Quando se změní stav půjčení, všichni registrovaní observeři jsou notifikováni
- Konkrétní observer `LoanEventObserver` reaguje publikováním Kafka eventů

**Použití:**
```java
// Observable interface - manage observers
public interface LoanObservable {
    void addObserver(LoanObserver observer);
    void removeObserver(LoanObserver observer);
    void notifyObservers(String eventType);
}

// Observer interface - react to changes
public interface LoanObserver {
    void onLoanStateChanged(BoardGameLoan loan, String eventType);
}

// Concrete observer
@Component
public class LoanEventObserver implements LoanObserver {
    @Override
    public void onLoanStateChanged(BoardGameLoan loan, String eventType) {
        // React to changes - publish Kafka events
    }
}
```

**Výhody:**
- ✅ Event-driven architecture
- ✅ Low coupling
- ✅ Snadno přidat nové observers bez změny služby
- ✅ Multiple concerns na jedné acti

### 6. State Pattern
**Soubory:**
- `services/loan-service/src/main/java/fel/cvut/nss/loan_service/state/LoanState.java` (interface)
- `services/loan-service/src/main/java/fel/cvut/nss/loan_service/state/PendingLoanState.java`
- `services/loan-service/src/main/java/fel/cvut/nss/loan_service/state/ApprovedLoanState.java`
- `services/loan-service/src/main/java/fel/cvut/nss/loan_service/state/InBorrowLoanState.java`
- `services/loan-service/src/main/java/fel/cvut/nss/loan_service/state/ReturnedLoanState.java`
- `services/loan-service/src/main/java/fel/cvut/nss/loan_service/state/RejectedLoanState.java`
- `services/loan-service/src/main/java/fel/cvut/nss/loan_service/state/CancelledLoanState.java`
- `services/loan-service/src/main/java/fel/cvut/nss/loan_service/state/LoanStateManager.java` (orchestrator)

**Umístění:** V `loan-service` balíčku `state` (NE v separátním `patterns`)
**Popis:**
- Encapsulates state-specific behavior pro različite stave půjčky
- Každý stav ví, jaké přechody jsou povoleny (PENDING→APPROVED/REJECTED, APPROVED→IN_BORROW/CANCELLED, atd.)
- Stav specifické logiky (např. nastavení `borrowedAt` když se zadává IN_BORROW)

**Stavy & Přechody:**
```
┌─────────────┐
│   PENDING   │ (Nová půjčka, čeká na schválení)
└──────┬──────┘
       │ approve() | reject()
  ┌────┴─────┐
  │           │
  ↓           ↓
APPROVED   REJECTED (Terminal)
  │           
  │ payment_captured | payment_failed
  ├───┬────────────────────┐
  │   │                    │
  ↓   ↓                    ↓
IN_BORROW           CANCELLED (Terminal)
  │
  │ return()
  ↓
RETURNED (Terminal)
```

**Použití:**
```java
// LoanState interface
public interface LoanState {
    boolean canTransitionTo(LOAN_STATUS targetStatus);
    void onEnter(BoardGameLoan loan);
    void onExit(BoardGameLoan loan);
    LOAN_STATUS getStatus();
    String getDescription();
}

// Concrete state examples
@Slf4j
public class PendingLoanState implements LoanState {
    @Override
    public boolean canTransitionTo(LOAN_STATUS targetStatus) {
        return targetStatus == LOAN_STATUS.APPROVED || targetStatus == LOAN_STATUS.REJECTED;
    }
    
    @Override
    public void onEnter(BoardGameLoan loan) {
        log.info("Loan {} entered PENDING state", loan.getId());
    }
}

// Manager for orchestration
@Component
public class LoanStateManager {
    public boolean isValidTransition(LOAN_STATUS currentStatus, LOAN_STATUS targetStatus) {
        LoanState currentState = getState(currentStatus);
        return currentState.canTransitionTo(targetStatus);
    }
}
```

**Výhody:**
- ✅ State-specific logic v odděleních třídách
- ✅ Snadné přidání nových stavů bez velkých změn
- ✅ Validace přechodů na jednom místě
- ✅ Lifecycle callbacks (`onEnter`, `onExit`)

---

## 🔗 Interceptory

### HTTP Client Interceptor (Token Relay)

**Soubor:** `services/api-gateway/src/main/java/cz/cvut/fel/nss/api_gateway/interceptor/JwtTokenRelayInterceptor.java`

**Popis:** Interceptor na API Gateway,  který:
1. Přijme JWT token z klienta
2. Přidá ho do outgoing requestu na backend services
3. Services ověří token a pokračují v zpracování

**Konfigurace:**
```java
@Component
public class JwtTokenRelayInterceptor implements ClientHttpRequestInterceptor {
    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) {
        String token = SecurityContextHolder.getContext()
            .getAuthentication()
            .getCredentials()  // Extraktuj token
            .toString();
        
        request.getHeaders().set("Authorization", "Bearer " + token);
        return execution.execute(request, body);
    }
}
```

**Registrace v Gateway:**
```java
// WebClientConfig.java
@Bean
public WebClient webClient(JwtTokenRelayInterceptor interceptor) {
    return WebClient.builder()
        .interceptors(list -> list.add(interceptor))
        .build();
}
```

**Flow:**
```
Client --JWT--> API Gateway --JWT (relay)--> Loan Service
                                              ↓
                                        Verify Token
                                        (SecurityConfig)
                                              ↓
                                        Proceed
```

### Logging Interceptor (Optional)

**Soubor:** `services/*/src/main/java/**/interceptor/LoggingInterceptor.java` (custom, pokud implementován)

**Popis:** Zaloguje všechny incoming HTTP requesty a responses (pro debugging).

```java
@Component
public class LoggingInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        log.info("Request: {} {}", request.getMethod(), request.getRequestURI());
        return true;
    }
    
    @Override
    public void afterCompletion(...) {
        log.info("Response: {}", response.getStatus());
    }
}
```

---

## 📊 Project Structure & Files

```
boardgamerental/
├── services/
│   ├── api-gateway/
│   │   ├── src/main/java/cz/cvut/fel/nss/api_gateway/
│   │   │   ├── config/SecurityConfig.java             # Gateway security
│   │   │   ├── interceptor/JwtTokenRelayInterceptor.java # Token relay
│   │   │   └── ApiGatewayApplication.java
│   │   └── pom.xml
│   ├── user-service/
│   │   ├── src/main/java/fel/cvut/nss/user_service/
│   │   │   ├── config/SecurityConfig.java             # OAuth2 validation
│   │   │   ├── controller/AuthController.java         # UC1 endpoints
│   │   │   ├── service/UserServiceInterface.java      # Interface pattern
│   │   │   ├── service/UserService.java               # Implementation
│   │   │   ├── factory/UserFactory.java               # Factory pattern
│   │   │   ├── service/KarmaAdjustmentStrategy.java   # Strategy interface
│   │   │   ├── service/IncreaseKarmaStrategy.java     # Strategy impl
│   │   │   └── service/DecreaseKarmaStrategy.java     # Strategy impl
│   │   └── pom.xml
│   ├── catalog-service/
│   │   ├── src/main/java/fel/cvut/nss/catalog_service/
│   │   │   ├── config/SecurityConfig.java             # OAuth2 validation
│   │   │   ├── controller/CatalogController.java      # UC2 endpoints
│   │   │   ├── service/CatalogServiceInterface.java   # Interface pattern
│   │   │   ├── service/CatalogService.java            # Implementation
│   │   │   ├── search/BoardGameSearchInterface.java   # Search abstraction
│   │   │   ├── search/ElasticBoardGameSearchService.java # Elasticsearch impl
│   │   │   ├── search/BoardGameSearchRepository.java  # ES queries
│   │   │   ├── search/BoardGameDocument.java          # ES document
│   │   │   ├── sync/AbstractBoardGameSearchSyncTemplate.java # Template Method
│   │   │   ├── sync/BoardGameSearchSyncService.java   # Template impl
│   │   │   └── src/main/resources/application.yml     # ES URI config
│   │   └── pom.xml
│   ├── warehouse-service/
│   │   ├── src/main/java/fel/cvut/nss/warehouse_service/
│   │   │   ├── config/SecurityConfig.java             # OAuth2 validation
│   │   │   ├── controller/WarehouseController.java    # Endpoints
│   │   │   ├── service/WarehouseServiceInterface.java # Interface pattern
│   │   │   └── service/WarehouseService.java          # Implementation
│   │   └── pom.xml
│   ├── loan-service/
│   │   ├── src/main/java/fel/cvut/nss/loan_service/
│   │   │   ├── config/SecurityConfig.java             # OAuth2 validation
│   │   │   ├── controller/BoardGameLoanController.java # UC4 endpoints
│   │   │   ├── service/LoanServiceInterface.java      # Interface pattern
│   │   │   ├── service/BoardGameLoanService.java      # Implementation
│   │   │   ├── kafka/LoanEventProducer.java           # Kafka producer
│   │   │   ├── kafka/LoanSagaEventListener.java       # Kafka consumer
│   │   │   ├── saga/PaymentSagaProcessor.java         # Saga pattern
│   │   │   ├── observer/LoanObserver.java             # Observer interface
│   │   │   ├── observer/LoanObservable.java           # Observable interface
│   │   │   ├── observer/LoanEventObserver.java        # Concrete observer
│   │   │   ├── state/LoanState.java                   # State interface
│   │   │   ├── state/LoanStateManager.java            # State manager
│   │   │   ├── state/PendingLoanState.java            # Concrete states
│   │   │   ├── state/ApprovedLoanState.java           # ...
│   │   │   ├── state/InBorrowLoanState.java           # ...
│   │   │   ├── state/ReturnedLoanState.java           # ...
│   │   │   ├── state/RejectedLoanState.java           # ...
│   │   │   ├── state/CancelledLoanState.java          # ...
│   │   │   └── src/main/resources/application.yml     # Kafka config
│   │   └── pom.xml
│   └── discovery-server/
│       ├── src/main/java/...
│       └── pom.xml
├── infra/
│   ├── application.yml                                # Keycloak config
│   ├── nginx.conf                                     # Reverse proxy
│   └── docker-compose.yml                             # All services
├── docker-compose.yml                                 # Root compose file
├── pom.xml                                            # Parent POM
└── README_PROJEKT.md                                  # This file
```

---

## 🧪 Testing & Validation Checklist

### Unit Tests (Per Service)
```bash
# Run all tests
./mvnw.cmd test

# Run specific module
./mvnw.cmd -pl services/catalog-service test

# Run single test class
./mvnw.cmd -pl services/user-service test -Dtest=UserServiceTest
```

### Integration Tests
```bash
# Test catalog with Elasticsearch
./mvnw.cmd -pl services/catalog-service failsafe:integration-test

# Test loan service with embedded Kafka
./mvnw.cmd -pl services/loan-service failsafe:integration-test
```

### Manual Testing Flow

> Kontrolní endpointy níže jsou záměrně veřejné, aby bylo možné rychle ověřit funkčnost jednotlivých use cases a Kafka flow.

1. **UC1: Auth & Registration**
   ```bash
   # Register user
   curl -X POST http://localhost:8080/api/auth/register
   
   # Login
   curl -X POST http://localhost:8080/api/auth/login
   
   # Verify token works
   curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/catalog
   ```

2. **UC2: Catalog**
   ```bash
   # Create category
   curl -X POST http://localhost:8080/api/catalog/categories
   
   # Create board game
   curl -X POST http://localhost:8080/api/catalog/board-games
   
   # List all games
   curl -X GET http://localhost:8080/api/catalog
   
   # Verify caching (retrieve twice, check logs)
   ```

3. **UC3: Elasticsearch**
   ```bash
   # Search by category
   curl -X GET "http://localhost:8080/api/catalog/board-games/search?category=Strategy"
   
   # Verify ES index was created
   curl http://localhost:9200/board_games/_doc/_search
   ```

4. **UC4: Loan & Kafka**
   ```bash
   # Create loan request
   curl -X POST http://localhost:8080/api/loans/request
   
   # Monitor Kafka producer (event published)
   docker exec boardgamerental-kafka-1 kafka-console-consumer --bootstrap-server localhost:9092 --topic loan-events --from-beginning
   
   # Approve loan
   curl -X PUT http://localhost:8080/api/loans/requests/1/approve
   
   # Monitor Kafka consumer (payment event consumed)
   docker exec boardgamerental-kafka-1 kafka-console-consumer --bootstrap-server localhost:9092 --topic payment-events --from-beginning
   ```

---

## 🛠️ Quick Troubleshooting

### Elasticsearch Issues
```bash
curl http://localhost:9200/_cluster/health      # Check ES
curl http://localhost:9200/_cat/indices         # List indexes
curl -X DELETE http://localhost:9200/board_games # Reset
docker-compose restart catalog-service
```

### Kafka Issues
```bash
docker-compose logs kafka
docker exec boardgamerental-kafka-1 kafka-topics --bootstrap-server localhost:9092 --list
docker exec boardgamerental-kafka-1 kafka-topics --create --bootstrap-server localhost:9092 --topic loan-events --partitions 1
```

### JWT Token Problems
```bash
curl http://localhost:8080/realms/boardgamerental/.well-known/openid-configuration
# Decode token on jwt.io - verify 'iss' matches issuer-uri
```

### Services Not in Eureka
```bash
curl http://localhost:8761  # Dashboard
docker-compose logs user-service | grep -i eureka
```

### Cache Not Working
```bash
grep -r "@Cacheable" services/
docker-compose logs catalog-service | grep -i cache
```

---