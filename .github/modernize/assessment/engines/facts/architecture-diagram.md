# Architecture Diagram

QuickBite is a Spring Boot food-ordering and delivery application with customer, admin, restaurant, and delivery-partner portals. The diagrams summarize the runtime architecture and the main component interactions.

## Application Architecture

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
~~~mermaid
flowchart TD
    subgraph ClientLayer["Client Layer"]
        Browser["Web browser"]
    end
    subgraph ApplicationLayer["Application Layer - Spring Boot 3.5.16"]
        Web["Spring MVC"]
        Pages["Thymeleaf pages"]
        Access["Session role interceptor"]
        Services["Application services"]
        JPA["Spring Data JPA"]
    end
    subgraph DataLayer["Data Layer"]
        Postgres[("PostgreSQL and PostGIS")]
        Redis[("Redis Geo")]
        Kafka[("Kafka")]
    end
    subgraph ExternalLayer["External Services"]
        OSRM["OSRM routing API"]
        AI["Optional OpenAI ETA"]
        Google["Google OAuth2"]
    end
    subgraph RealtimeLayer["Realtime Layer"]
        Socket["Spring WebSocket STOMP"]
    end

    Browser -->|"HTTP requests"| Web
    Web -->|"renders"| Pages
    Web -->|"checks role"| Access
    Access -->|"authorized requests"| Services
    Services -->|"repository calls"| JPA
    JPA -->|"SQL and spatial queries"| Postgres
    Services -->|"driver locations"| Redis
    Services -->|"order events"| Kafka
    Kafka -->|"routes new orders"| Services
    Services -->|"road route lookup"| OSRM
    Services -.->|"optional ETA refinement"| AI
    Web -->|"OAuth2 login"| Google
    Services -->|"live status and location"| Socket
    Socket -->|"browser updates"| Browser
~~~

### Technology Stack Summary

| Layer | Technology | Version | Purpose |
|---|---|---|---|
| Runtime | Java | 25 | Application runtime |
| Application | Spring Boot | 3.5.16 | Dependency injection and web application |
| Presentation | Spring MVC and Thymeleaf | Spring Boot managed | Server-rendered pages and HTTP endpoints |
| Authentication | Spring Security and OAuth2 Client | Spring Boot managed | Session login, role checks, Google OAuth2 |
| Persistence | Spring Data JPA and Hibernate Spatial | Spring Boot managed | Repository access and spatial entity mapping |
| Schema management | Flyway | 11.x | Versioned PostgreSQL schema migrations |
| Database | PostgreSQL and PostGIS | PostgreSQL 16, PostGIS 3.x | Relational and geospatial data |
| Geospatial cache | Redis Geo | Redis 7 | Live driver-location lookup |
| Messaging | Apache Kafka | 3.7 | Asynchronous order routing |
| Realtime | Spring WebSocket STOMP | Spring Boot managed | Order and driver-location updates |
| Routing | OSRM-compatible API | External | Road travel-time estimates |
| ETA refinement | Spring AI OpenAI | 1.0.0, optional | Optional ETA refinement; heuristic fallback is used by default |
| Payments | Demo payment simulator | In application | Simulates approved and declined checkout outcomes |

### Data Storage & External Services

PostgreSQL stores users, admins, restaurants, drivers, products, orders, and payment metadata in the `public` schema. PostGIS supports restaurant and delivery coordinates; Flyway owns schema changes. Redis Geo holds live driver positions, while Kafka carries new-order events for asynchronous driver assignment. OSRM supplies optional road routes. OpenAI ETA refinement is disabled by default, so the app uses heuristic estimates without an API key. Google OAuth2 is an optional customer sign-in path.

### Key Architectural Decisions

- Uses Spring MVC controllers, service classes, and Spring Data repositories to separate presentation, business logic, and persistence.
- Enforces portal access with session roles and a route interceptor; partner accounts are provisioned by admins.
- Models order progression as explicit states and uses Kafka for asynchronous delivery routing; checkout payments are simulated locally.

## Component Relationships

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
~~~mermaid
flowchart LR
    subgraph cPresentation["Presentation"]
        cPages["Thymeleaf role portals"]
        cControllers["MVC and REST controllers"]
    end
    subgraph cBusiness["Business Logic"]
        cAccounts["User and partner account services"]
        cOrders["Order and state services"]
        cCart["Cart and demo payment"]
        cRouting["Order routing consumer"]
        cLocation["Driver location service"]
        cETA["Delivery estimate service"]
        cMap["Map routing client"]
    end
    subgraph cData["Data Access"]
        cRepos["Spring Data repositories"]
        cEntities["JPA entities"]
    end
    subgraph cInfrastructure["Infrastructure"]
        cAccess["Role access interceptor"]
        cBroker["Kafka"]
        cDatabase[("PostgreSQL and PostGIS")]
        cGeo[("Redis Geo")]
        cRealtime["WebSocket configuration"]
        cAI["Optional OpenAI"]
        cOSRM["OSRM API"]
    end

    cPages -->|"HTTP forms"| cControllers
    cAccess -.->|"guards protected routes"| cControllers
    cControllers -->|"delegates"| cAccounts
    cControllers -->|"reads and updates orders"| cOrders
    cControllers -->|"checkout"| cCart
    cControllers -->|"delivery coordinates"| cLocation
    cControllers -->|"ETA requests"| cETA
    cCart -->|"creates orders"| cOrders
    cCart -->|"publishes order event"| cBroker
    cBroker -->|"consumed by"| cRouting
    cRouting -->|"assigns drivers and updates states"| cOrders
    cRouting -->|"nearby driver search"| cGeo
    cLocation -->|"updates live position"| cGeo
    cLocation -->|"persists driver snapshot"| cRepos
    cOrders -->|"loads and saves"| cRepos
    cAccounts -->|"loads and saves"| cRepos
    cRepos -->|"maps"| cEntities
    cRepos -->|"SQL and spatial access"| cDatabase
    cOrders -->|"broadcasts order status"| cRealtime
    cLocation -->|"broadcasts driver position"| cRealtime
    cETA -->|"requests road duration"| cMap
    cMap -->|"route lookup"| cOSRM
    cETA -.->|"optional prediction"| cAI
~~~

### Component Inventory

| Component | Layer | Type | Responsibility |
|---|---|---|---|
| Thymeleaf role portals | Presentation | Server-rendered views | Customer, admin, restaurant, and delivery screens |
| MVC and REST controllers | Presentation | Spring controllers | Handle login, account, product, order, and location requests |
| Role access interceptor | Infrastructure | MVC interceptor | Restrict protected routes by session role and driver identity |
| User and partner account services | Business Logic | Services | Validate credentials, hash passwords, and manage accounts |
| Order and state services | Business Logic | Services | Query orders, assign drivers, and enforce order transitions |
| Cart and demo payment | Business Logic | Controller and service | Calculate checkout and simulate payment success or decline |
| Order routing consumer | Business Logic | Kafka listener | Assign nearby available drivers to new orders |
| Driver location service | Business Logic | Service | Update Redis Geo, persist last location, and publish updates |
| Delivery estimate service | Business Logic | Service | Calculate heuristic ETA and optionally refine with AI |
| Map routing client | Business Logic | HTTP client | Retrieve road travel durations with fallback behavior |
| Spring Data repositories | Data Access | JPA repositories | Read and write users, products, partners, and orders |
| JPA entities | Data Access | Persistence models | Map accounts, restaurants, drivers, products, and orders |
| Kafka | Infrastructure | Message broker | Decouple order placement from driver routing |
| PostgreSQL and PostGIS | Infrastructure | Database | Store durable relational and geospatial data |
| Redis Geo | Infrastructure | Geospatial cache | Find nearby drivers from live positions |
| WebSocket configuration | Infrastructure | Spring configuration | Broadcast order and driver updates to subscribed clients |
| OSRM API | Infrastructure | External service | Supply road route duration estimates |
| Optional OpenAI | Infrastructure | External service | Refine delivery estimates when explicitly enabled |
