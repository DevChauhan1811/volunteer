# Review 2 — Project Architecture, Database Design & UI/UX Specification

This document outlines the project planning, layered architecture, OOP interface-driven design, exception hierarchy, MySQL connectivity, and responsive UI/UX principles implemented in **MyVolunteer**.

---

## 1. Layered Project Structure

```
volunteer/
├── pom.xml                                  # Maven build, Java 21 LTS, JUnit 5, Assembly fat-JAR
├── sql/
│   ├── schema.sql                           # Normalized 3NF MySQL schema + CHECKs + availability view
│   └── seed.sql                             # Initial sample data for all 4 portals
├── docs/
│   └── REVIEW2_ARCHITECTURE.md              # Review 2 planning, ER diagram & OOP specification
├── src/main/java/com/volunteer/
│   ├── app/                                 # Entry points & diagnostics (Main, OopDemo, ConnectionTest)
│   ├── config/                              # Session management (UserSession)
│   ├── dao/                                 # BaseDAO, AbstractJdbcDAO, RowMapper, StatementBinder & DAOs
│   ├── exception/                           # Polymorphic PlatformException hierarchy (400/401/403/404/409/422/500)
│   ├── model/                               # Domain entities + contract interfaces (Identifiable, PortalCapable, Reportable)
│   ├── service/                             # Service interfaces, implementations & OpportunityScoringStrategy
│   ├── util/                                # Pooled DatabaseConnection, DatabaseConfig, PasswordHasher, ValidationUtil
│   ├── view/                                # FlatLaf Swing Desktop UI + PortalNavigator + UIExceptionHandler
│   └── web/                                 # Embedded HttpServer with Template-Method BaseApiHandler
├── src/test/java/com/volunteer/             # Automated JUnit 5 unit & OOP architecture tests
└── web/                                     # Single source of truth for responsive Web SPA (HTML/CSS/JS)
```

---

## 2. Database Design (ER Diagram & Normalization)

All tables follow **Third Normal Form (3NF)** with `InnoDB` foreign keys, cascading/restrictive referential integrity, `CHECK` constraints (`chk_opp_capacity`, `chk_hours_range`), covering indexes, and the `vw_opportunity_availability` aggregation view.

```mermaid
erDiagram
    USERS ||--o| ORGANIZATIONS : "1:1 profile (ORGANIZATION role)"
    ORGANIZATIONS ||--o{ OPPORTUNITIES : "1:N hosts"
    USERS ||--o{ SIGNUPS : "1:N registers"
    OPPORTUNITIES ||--o{ SIGNUPS : "1:N receives"
    USERS ||--o{ VOLUNTEER_HOURS : "1:N logs"
    OPPORTUNITIES ||--o{ VOLUNTEER_HOURS : "1:N tracks"
    ORGANIZATIONS ||--o{ VOLUNTEER_HOURS : "verifies"
    USERS ||--o{ MESSAGES : "sends/receives"
    OPPORTUNITIES ||--o{ MESSAGES : "context"
    USERS ||--o{ SYSTEM_SETTINGS : "updates"

    USERS {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar password_hash
        enum role
        enum account_status
    }
    ORGANIZATIONS {
        bigint id PK
        bigint user_id FK
        varchar organization_name
        text description
        varchar contact_information
    }
    OPPORTUNITIES {
        bigint id PK
        bigint organization_id FK
        varchar title
        varchar category
        date event_date
        int capacity
        enum approval_status
    }
    SIGNUPS {
        bigint id PK
        bigint volunteer_id FK
        bigint opportunity_id FK
        enum registration_status
    }
    VOLUNTEER_HOURS {
        bigint id PK
        bigint volunteer_id FK
        bigint opportunity_id FK
        decimal hours_worked
        date work_date
        enum verification_status
        bigint verified_by FK
    }
```

### Database Connectivity & Try-With-Resources
- **`DatabaseConnection`**: Thread-safe JDBC connection pool (`ArrayBlockingQueue`, `MAX_POOL_SIZE = 10`) returning dynamic proxy `Connection` handles compatible with `try-with-resources`. Calling `conn.close()` validates health, restores `autoCommit`, and recycles the physical socket into the idle pool.
- **`AbstractJdbcDAO<T, ID>`**: Template-method JDBC base class wrapping every `Connection`, `PreparedStatement`, `ResultSet`, and generated-key cursor inside `try-with-resources`, translating `SQLException` to `DatabaseException`.
- **`SignupDAO.registerWithCapacityLock`**: Uses `SELECT ... FOR UPDATE` pessimistic row locking inside an explicit ACID transaction with rollback on domain failures.

---

## 3. Advanced OOP, Polymorphism & Interface-Driven Design

```mermaid
classDiagram
    class Identifiable~ID~ {
        <<interface>>
        +getId() ID
        +setId(ID)
    }
    class PortalCapable {
        <<interface>>
        +getPortalKey() String
        +getDashboardTitle() String
        +getDashboardWelcomeMessage() String
        +getPermittedCapabilities() List~String~
        +canPerformAction(String) boolean
        +getRoleBadgeColorHex() String
    }
    class Reportable {
        <<interface>>
        +toSummaryLine() String
        +toSummaryMap() Map
    }
    class User {
        <<abstract>>
        +canManageOrganization(Long) boolean
    }
    class OpportunityScoringStrategy {
        <<interface>>
        +getStrategyKey() String
        +getDisplayName() String
        +score(Opportunity, User) double
        +getMatchReason(Opportunity, User) String
    }

    Identifiable <|.. User
    PortalCapable <|.. User
    Reportable <|.. User
    User <|-- Admin
    User <|-- Organization
    User <|-- Volunteer
    Identifiable <|.. Opportunity
    Reportable <|.. Opportunity
    OpportunityScoringStrategy <|.. UrgencyFirstScoringStrategy
    OpportunityScoringStrategy <|.. AvailabilityBalanceScoringStrategy
    OpportunityScoringStrategy <|.. CompositeImpactScoringStrategy
```

### Key Design Patterns
1. **Strategy Pattern (`OpportunityScoringStrategy`)**: Polymorphic matchmaking engine ranking opportunities via *Urgency First*, *High Availability*, or *Balanced Impact* (`ScoringStrategyFactory` registry lookup, exposed at `GET /api/opportunities/recommended`).
2. **Template Method (`BaseApiHandler` & `AbstractJdbcDAO`)**: Eliminates duplicated HTTP CORS/exception plumbing in `WebServer` and duplicated JDBC boilerplate in DAOs.
3. **Polymorphic Portal Routing (`PortalNavigator`)**: Registry-backed Swing dashboard factory keyed by `User.getPortalKey()`, removing role `switch` chains.

---

## 4. Custom Domain Exception Hierarchy

Every domain error inherits from `PlatformException` and polymorphically provides its HTTP status code (`getHttpStatusCode()`) and stable domain error code (`getDomainErrorCode()`), replacing generic `catch (Exception)` blocks across the web server, DAOs, services, and Swing workers (`UIExceptionHandler`).

| Exception Class | HTTP Status | Domain Error Code |
| :--- | :---: | :--- |
| `ValidationException` | `400` | `VALIDATION_ERROR` |
| `AuthenticationException` | `401` | `AUTHENTICATION_FAILED` |
| `UnauthorizedException` | `403` | `ACCESS_DENIED` |
| `ResourceNotFoundException` | `404` | `RESOURCE_NOT_FOUND` |
| `DuplicateResourceException` | `409` | `DUPLICATE_RESOURCE` |
| `CapacityExceededException` | `409` | `CAPACITY_EXCEEDED` |
| `InvalidStateTransitionException` | `422` | `INVALID_STATE_TRANSITION` |
| `DatabaseException` | `500` | `DATABASE_ERROR` |
| `ConfigurationException` | `500` | `CONFIGURATION_ERROR` |

---

## 5. UI/UX Aesthetics, Responsiveness & Innovation

- **Design System**: Sky-Blue token palette (`#0284C7`, `#38BDF8`, `#0F172A`), glassmorphism surfaces, accessible focus states, and smooth Dark/Light mode switching (`[data-theme="dark"]`).
- **Responsive Breakpoints**: Adaptive grid layouts, mobile slide-down navigation drawer below `900px`, touch-friendly modals, and fluid typography.
- **Innovation Highlights**:
  - **Smart Match Strategy Switcher**: Live polymorphic opportunity ranking (`Balanced Impact`, `Urgency First`, `High Availability`) displaying real-time match percentage badges and rationale on every opportunity card.
  - **Live Database Connectivity Telemetry**: Header/footer status pill polling `/api/health` to display MySQL connection state, latency (`ms`), and active/idle JDBC pool capacity.
  - **Sparkle Sweep Intro & Replay**: Signature animated brand reveal with one-click replay (`✨`).
