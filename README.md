# 🌟 MyVolunteer — Community Volunteer Management Platform

[![Java 21](https://img.shields.io/badge/Java-21%20LTS-007396?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/Apache%20Maven-3.9+-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.4%20LTS-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![FlatLaf](https://img.shields.io/badge/UI-FlatLaf%203.5-brightgreen)](https://www.formdev.com/flatlaf/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Theme](https://img.shields.io/badge/Theme-Sky%20Blue-38BDF8)](https://github.com/)

**MyVolunteer** is a full-stack volunteer management platform designed to connect passionate volunteers with verified non-profit organizations, charities, and community initiatives.

The application offers both an **interactive, responsive web application** (Sky-Blue design system with Light/Dark themes and sparkle intro experience) and a **native Java Swing desktop client** powered by a shared pooled MySQL persistence layer and RESTful service architecture.

---

## 🚀 Review 2 Updates & Architectural Enhancements

The following upgrades were implemented for **Review 2** (Project Structure, OOP Architecture, Database Design & Connectivity, and Responsive UI/UX):

### 1. Advanced OOP, Polymorphism & Interface-Driven Design
- **Domain Contracts (`com.volunteer.model.contract`)**:
  - `Identifiable<ID>`: Typed identifier contract implemented by `User`, `Opportunity`, `Signup`, `VolunteerHours`, and `Message`.
  - `PortalCapable`: Polymorphic portal routing, dashboard titles, badge tokens, and role capability checks implemented across `Admin`, `Organization`, and `Volunteer` (plus `canManageOrganization(Long)`).
  - `Reportable`: Uniform summary-line and structured map export contract implemented across domain models.
- **Registry-Based Portal Routing & Template-Method DAOs**:
  - `PortalNavigator` replaces role `switch` statements in `LoginFrame` with polymorphic lookup via `User.getPortalKey()`.
  - `AbstractJdbcDAO<T, ID>`, `RowMapper<T>`, and `StatementBinder` centralize `try-with-resources` JDBC execution and `SQLException` translation (extended by `OrganizationDAO`).
- **Polymorphic Smart-Match Engine (`com.volunteer.service.strategy`)**:
  - `OpportunityScoringStrategy` + `ScoringStrategyFactory` + `OpportunityMatch` with three interchangeable strategies:
    - `CompositeImpactScoringStrategy` (*Balanced Impact*)
    - `UrgencyFirstScoringStrategy` (*Urgency First*)
    - `AvailabilityBalanceScoringStrategy` (*High Availability*)
  - Exposed via `GET /api/opportunities/recommended?strategy=...` and showcased in `OopDemo`.

### 2. Custom Domain Exceptions (Zero Generic `catch (Exception)` Blocks)
- **Polymorphic Exception Hierarchy (`com.volunteer.exception`)**:
  - `PlatformException` now defines `getHttpStatusCode()` and `getDomainErrorCode()`, overridden polymorphically across all domain exceptions: `ValidationException` (`400`), `AuthenticationException` (`401`), `UnauthorizedException` (`403`), `ResourceNotFoundException` (`404`), `DuplicateResourceException` (`409`), `CapacityExceededException` (`409`), `InvalidStateTransitionException` (`422`), `DatabaseException` (`500`), and `ConfigurationException` (`500`).
- **Centralized Error Mapping**:
  - `WebServer` uses a Template Method `BaseApiHandler` to translate `PlatformException` and malformed JSON/date errors into semantic HTTP JSON responses without generic `catch (Exception)` blocks.
  - `UIExceptionHandler` handles `InterruptedException` and `ExecutionException` across all Swing `SwingWorker` callbacks.

### 3. Try-With-Resources & Pooled MySQL Connectivity
- **JDBC Connection Pool (`DatabaseConnection`)**: Thread-safe `ArrayBlockingQueue` connection pool (`MAX_POOL_SIZE = 10`) returning `try-with-resources`-compatible proxy `Connection` handles, connection health validation, latency measurement (`measureLatencyMs()`), pool telemetry (`getPoolMetrics()`), and JVM shutdown cleanup.
- **Stream Safety**: `WebServer.StaticFileHandler` wraps both disk `FileInputStream` and classpath `InputStream` resources in `try-with-resources`.
- **Database Schema & Fresh Seeding**: Added `CHECK` constraints (`chk_opp_capacity`, `chk_hours_range`) and `vw_opportunity_availability` view in [`sql/schema.sql`](sql/schema.sql), plus future-relative seed dates in `DatabaseInitializer`.

### 4. UI/UX Aesthetics, Responsiveness & Intro Gate Fix
- **User-Controlled Intro Splash (`Enter Platform →`)**:
  - The **Enter Platform →** button (`.btn-skip-splash`) is immediately visible, styled, and clickable from initial page load (`opacity: 1`).
  - Removed automatic splash dismissal so the platform only enters the UI after tapping **Enter Platform →**, triggering a smooth `.splash-hidden` fade transition.
- **Smart Match Ranking UI**: Interactive strategy pills (*Balanced Impact*, *Urgency First*, *High Availability*) render match `%` badges and matching rationale directly on opportunity cards.
- **Live DB Connectivity Pill**: Header telemetry badge polls `/api/health` to show live MySQL status and query latency (`ms`).
- **Mobile Drawer & Theme Toggle**: Responsive slide-down navigation drawer below `900px` and persistent Light/Dark mode toggle (`🌙 / ☀️`).

---

## 📸 Key Highlights & Features

### ✨ 1. Brand Experience & Sparkle Sweep Intro
- **Dynamic Intro Animation**: Sweeping sparkle wand illuminates and writes `MyVolunteer` character-by-character from left to right with particle trails and glowing text shadows, waiting for the user to click **Enter Platform →**.
- **Sparkle Replay Button (`✨`)**: Replay trigger in the navigation bar to experience the intro animation at any time.
- **Sky-Blue Design System**: Curated color palette (`#0284C7`, `#38BDF8`, `#0F172A`) with glassmorphism, responsive cards, Dark/Light themes, and mobile drawer navigation.

---

### 👥 2. Dedicated 4-Role Portal Architecture

| Role | Portal Capabilities |
| :--- | :--- |
| **Volunteer** | • Discover vetted community causes across categories (Environment, Healthcare, Education, Relief) ranked by Smart Match strategy<br>• **Full Program Registration Modal** (Emergency contact, phone, skills, accessibility notes, safety agreement)<br>• Manage active signups with instant **Cancel Registration** & slot release<br>• Log completed service hours for nonprofit validation |
| **Organization** | • Create and publish community volunteer opportunities with capacity limits<br>• Real-time applicant roster monitoring<br>• **Working Accept & Reject Hours Queue**: Verify or decline submitted volunteer service hours with immediate stat recalculation |
| **System Admin** | • Governance console and security oversight<br>• **Working Listing Moderation Queue**: Accept & publish listings to live search or reject listings with custom/preset feedback reasons<br>• Platform user accounts directory and system analytics |
| **Public Guest** | • Instant 1-click guest exploration to search initiatives and inspect community impact without credentials |

---

### 🔐 3. Dual Authentication & Security
- **Email & Password**: Salted and securely hashed using **BCrypt**.
- **One-Time Passcode (OTP)**: 6-digit challenge flow with countdown expiry, attempt limits, and single-use invalidation.
- **Strict Post-Logout Security**: Session state is cleared upon sign-out; users must re-authenticate to re-enter protected routes.

---

## 🛠️ Technology Stack

- **Backend & Core Logic**: Java 21 LTS, Embedded `com.sun.net.httpserver.HttpServer`
- **Persistence & Connectivity**: MySQL 8.4 LTS, Pooled JDBC (`DatabaseConnection`)
- **Security**: jBCrypt (0.4) for password hashing
- **Serialization**: Google Gson (2.11.0)
- **Frontend Web UI**: Vanilla HTML5, Modern CSS3 (Sky Blue & Dark Mode Tokens, Keyframe Animations), Vanilla ES6 JavaScript
- **Desktop UI**: Java Swing with FlatLaf (3.5.4) Modern Theme
- **Build & Dependency Management**: Apache Maven 3.9+
- **Testing**: JUnit 5 (Jupiter 5.10.2)

---

## 📂 Project Structure

```plaintext
volunteer/
├── pom.xml                                       # Maven configuration (Java 21, dependencies, assembly fat-JAR)
├── start.bat                                     # One-click Windows CMD launcher
├── run.ps1                                       # PowerShell launcher with port & MySQL checks
├── docs/
│   └── REVIEW2_ARCHITECTURE.md                   # Review 2 ER diagram, OOP class diagrams & architecture spec
├── sql/
│   ├── schema.sql                                # 3NF MySQL schema, CHECK constraints & availability view
│   └── seed.sql                                  # Seed data (demo users, opportunities, organizations)
├── src/
│   ├── main/
│   │   ├── java/com/volunteer/
│   │   │   ├── app/                              # Main, OopDemo, ConnectionTest, DaoIntegrationTest
│   │   │   ├── config/                           # UserSession
│   │   │   ├── dao/                              # BaseDAO, AbstractJdbcDAO, RowMapper, StatementBinder & DAOs
│   │   │   ├── exception/                        # Polymorphic PlatformException hierarchy
│   │   │   ├── model/                            # Entities & contract interfaces (Identifiable, PortalCapable, Reportable)
│   │   │   ├── service/                          # Service contracts, implementations & OpportunityScoringStrategy
│   │   │   ├── util/                             # Pooled DatabaseConnection, DatabaseConfig, DatabaseInitializer, PasswordHasher
│   │   │   ├── view/                             # FlatLaf Swing UI, PortalNavigator & UIExceptionHandler
│   │   │   └── web/WebServer.java                # Embedded HTTP Web Server & BaseApiHandler REST endpoints
│   │   └── resources/
│   │       └── application.properties            # MySQL connection credentials
│   └── test/java/com/volunteer/service/
│       ├── BusinessRulesTest.java                # JUnit 5 service & database business rule tests
│       └── OopAndExceptionArchitectureTest.java  # JUnit 5 OOP, strategy, exception & pool tests
└── web/                                          # Single source of truth for Web SPA (packaged into target/classes/web)
    ├── index.html                                # Single-page web application UI
    ├── css/style.css                             # Design tokens, Light/Dark theme, responsive queries, Sparkle keyframes
    └── js/app.js                                 # State management, API sync, Smart Match, DB health & Sparkle intro
```

---

## 🚀 Quick Start Guide

### 1. Prerequisites
- **Java Development Kit (JDK) 21+** (`java -version`)
- **Apache Maven 3.9+** (`mvn -version`)
- **MySQL Server 8.0+** running locally on port `3306`

### 2. Database Setup (First Time Only)
Verify your MySQL credentials in [`src/main/resources/application.properties`](src/main/resources/application.properties), then either run [`sql/schema.sql`](sql/schema.sql) and [`sql/seed.sql`](sql/seed.sql) in MySQL or run the built-in initializer:

```powershell
# PowerShell (quote -D flags containing dots)
mvn compile exec:java "-Dexec.arguments=--init-db"
```

### 3. Launching the Website on Localhost
- **Maven (Recommended — compiles and starts `--web`):**
  ```powershell
  mvn clean compile exec:java
  ```
- **Or PowerShell launcher:** `.\run.ps1`
- **Or Windows Batch launcher:** `start.bat`

Open **`http://localhost:8080`** in your browser. Click **Enter Platform →** on the intro screen to enter the portal.

### 4. Running the Desktop Swing UI
```powershell
mvn exec:java "-Dexec.arguments="
```

---

## 🔑 Pre-Configured Demo Accounts

| Portal Role | Email | Password | Primary Functions |
| :--- | :--- | :--- | :--- |
| **Volunteer** | `alice.johnson@example.com` | `Password@123` | Register for programs, cancel signups, log service hours |
| **Organization** | `contact@greenearth.org` | `Password@123` | Publish events, verify/reject volunteer hours |
| **Admin** | `admin@platform.com` | `Password@123` | Approve/reject listings with feedback, audit users |
| **Public Guest** | *(No credentials required)* | — | Browse live community causes & impact statistics |

---

## 📡 REST API Reference

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/health` | Live MySQL connection status, query latency (`ms`), and pool telemetry |
| `GET` | `/api/stats` | Platform-wide metrics (volunteers, hours, causes) |
| `POST` | `/api/auth/login` | Authenticate using email and BCrypt password |
| `POST` | `/api/auth/register` | Register new Volunteer or Organization account |
| `GET` | `/api/opportunities` | Retrieve live volunteer opportunities with filters |
| `GET` | `/api/opportunities/recommended` | Polymorphic smart-match opportunity ranking (`balanced`, `urgency`, `availability`) |
| `POST` | `/api/opportunities/moderate` | Admin approve/reject opportunity listing |
| `GET` | `/api/organizations` | List registered partner organizations |
| `POST` | `/api/signups` | Register volunteer for an opportunity (`POST /api/signups/cancel` to cancel) |
| `GET` | `/api/signups?volunteerId={id}` | Retrieve signups for a specific volunteer |
| `GET` | `/api/hours?volunteerId={id}` | Retrieve logged hours history |
| `POST` | `/api/hours` | Submit volunteer hours (`POST /api/hours/verify` for org verification) |
| `GET` | `/api/users` | Retrieve platform user accounts (`POST /api/users/status` to toggle status) |

---

## 🧪 Running Automated Tests

Run the full JUnit 5 suite (`BusinessRulesTest` + `OopAndExceptionArchitectureTest`):
```powershell
mvn test
```

---

## 📐 Review 2 Architecture & Design Specification

See [docs/REVIEW2_ARCHITECTURE.md](docs/REVIEW2_ARCHITECTURE.md) for the complete Review 2 Mermaid ER diagram, OOP class & interface hierarchy, custom domain exception mapping, connection pooling, and responsive UI/UX specification.

---

## 📄 License

This project is licensed under the [MIT License](LICENSE) — see the LICENSE file for details.
