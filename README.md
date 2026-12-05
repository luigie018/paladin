# Paladin (PLD)

**Identity & Access Management Service**

![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white) ![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4.x-6DB33F?logo=springboot&logoColor=white) ![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white) ![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white) ![Status](https://img.shields.io/badge/Status-In%20Development-orange)

Paladin is the identity and access management microservice for a gaming-focused social platform. It provides the foundation for account registration, authentication, account lifecycle management, and platform-level authorization using Spring Security and Spring Authorization Server.

Paladin owns private account identities and credentials. Public gaming profiles, publisher permissions, creator capabilities, and external gaming account integrations belong to separate services.

> **Development status:** The database, account domain, repositories, password validation, and registration service are implemented according to the current development checkpoint. Public registration endpoints, email verification, and OAuth 2.0 / OpenID Connect flows are not yet available.

## Table of contents

- [Architecture](#architecture)
- [Technology stack](#technology-stack)
- [Service boundaries](#service-boundaries)
- [Project structure](#project-structure)
- [Getting started](#getting-started)
- [Database design](#database-design)
- [Account registration](#account-registration)
- [Security principles](#security-principles)
- [Testing](#testing)
- [Development roadmap](#development-roadmap)

## Architecture

Paladin uses a feature-oriented package structure, a dedicated PostgreSQL database within shared local infrastructure, and version-controlled schema migrations. Its domain entities encapsulate account lifecycle rules instead of exposing unrestricted setters.

```mermaid
flowchart LR
    Client[Web / Mobile] -. Planned .-> Gateway[Sentinel API Gateway]
    Gateway -. Planned .-> API[Paladin REST API]
    API -. Planned .-> Registration[Registration Service]
    Registration --> Encoder[Password Encoder]
    Registration --> Repositories[JPA Repositories]
    Repositories --> DB[(pld_db)]
    OAuth[OAuth 2.0 / OIDC Server] -. Planned .-> DB
    Registration -. Future outbox .-> Kafka[Kafka]
    Kafka -. Future events .-> Profile[Blue Mage]
```

Solid lines represent the current internal registration and persistence design; dashed lines represent planned integrations or endpoints.

## Technology stack

| Technology | Purpose |
| --- | --- |
| Java 21 | Application language |
| Spring Boot 4.x | Application framework |
| Spring Security | Password encoding and security foundation |
| Spring Authorization Server | Planned OAuth 2.0 and OpenID Connect authorization server |
| Spring Data JPA / Hibernate | Persistence and optimistic locking |
| PostgreSQL 17 | Relational database |
| Flyway | Versioned database migrations |
| Jakarta Validation | Request validation |
| Lombok | Boilerplate reduction |
| Maven | Dependency management and build |
| Docker Compose | Shared local database infrastructure |
| Spring Boot Actuator | Operational endpoints |

## Service boundaries

| Paladin owns | Other services own |
| --- | --- |
| Private account identity and email | Public player profiles — Blue Mage |
| Password credentials | Publisher memberships and permissions — Orator |
| Account lifecycle | Creator capabilities — Dancer |
| Platform roles and assignments | Gaming account integrations — Summoner |
| Authentication and token issuance (planned) | API routing — Sentinel |
| Verification and recovery (planned) | Gaming content and social features |

Other services must not directly read or write Paladin's database. Integration will use explicit API contracts and domain events.

## Project structure

```text
paladin/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── README.md
└── src/
    ├── main/
    │   ├── java/com/xyz/job/paladin/
    │   │   ├── PaladinApplication.java
    │   │   ├── account/
    │   │   │   ├── entity/
    │   │   │   ├── enums/
    │   │   │   └── repository/
    │   │   ├── authentication/registration/
    │   │   │   ├── dto/
    │   │   │   ├── exception/
    │   │   │   └── service/
    │   │   ├── authorization/
    │   │   │   ├── entity/
    │   │   │   ├── enums/
    │   │   │   └── repository/
    │   │   ├── security/
    │   │   │   ├── config/
    │   │   │   └── validation/
    │   │   └── common/
    │   │       ├── config/
    │   │       └── exception/
    │   └── resources/
    │       ├── application.yaml
    │       ├── application-local.yaml
    │       └── db/migration/
    │           ├── V1__create_accounts_table.sql
    │           ├── V2__create_roles_table.sql
    │           ├── V3__create_account_roles_table.sql
    │           └── V4__seed_default_roles.sql
    └── test/
        └── java/
```

The tree reflects the agreed implementation structure, excluding future packages until they are introduced.

## Getting started

### Prerequisites

- JDK 21
- Docker with Docker Compose v2
- Access to the shared `bartz-infrastructure` repository
- Git

Maven Wrapper is used for builds; a separate Maven installation is not required when the wrapper is present.

### 1. Start PostgreSQL

From the local `bartz-infrastructure` repository, configure its `.env` file with the PostgreSQL administrator and Paladin database credentials. Do not commit real passwords.

```dotenv
POSTGRES_USER=postgres
POSTGRES_PASSWORD=<local-admin-password>
POSTGRES_DB=postgres
POSTGRES_PORT=5432
PLD_DB_NAME=pld_db
PLD_DB_SCHEMA=pld
PLD_DB_USER=pld_user
PLD_DB_PASSWORD=<local-paladin-password>
```

Replace the placeholder values before starting the infrastructure.

```bash
docker compose up -d postgres
docker compose ps
```

The shared PostgreSQL container is named `bartz-postgres`. Its initialization script provisions Paladin's database, role and schema when the PostgreSQL data volume is first initialized. Existing volumes require explicit provisioning for new databases or configuration changes.

### 2. Configure Paladin

From the Paladin repository root, configure the following environment variables. The database password must match the infrastructure configuration.

| Variable | Local default | Description |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | `local` (default profile) | Runtime environment |
| `PLD_DB_HOST` | `localhost` | PostgreSQL host |
| `PLD_DB_PORT` | `5432` | Published PostgreSQL port |
| `PLD_DB_NAME` | `pld_db` | Database name |
| `PLD_DB_USER` | `pld_user` | Database login |
| `PLD_DB_PASSWORD` | None | Required database password |

For example, in a local shell:

```bash
export SPRING_PROFILES_ACTIVE=local
export PLD_DB_PASSWORD='<local-paladin-password>'
```

The infrastructure Compose `.env` file is not automatically loaded by a separately running Spring Boot application. Configure the variables in your shell or IDE run configuration.

Default connection settings:

```text
Application: http://localhost:8081
JDBC URL:    jdbc:postgresql://localhost:5432/pld_db?currentSchema=pld
Schema:      pld
User:        pld_user
```

If Paladin is containerized later and joins `bartz-network`, use the Compose service hostname `postgres` instead of `localhost`.

### 3. Build and run

```bash
./mvnw clean compile
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

On startup, Flyway applies pending migrations and Hibernate validates the mapped database schema. Check the application logs for successful startup on port `8081`.

If Actuator health is exposed and permitted by the current security configuration:

```bash
curl -i http://localhost:8081/actuator/health
```

A protected endpoint may require authentication until explicit security filter chains are configured.

### 4. Verify the database

```bash
docker exec -it bartz-postgres psql -U pld_user -d pld_db
```

```sql
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'pld'
ORDER BY table_name;

SELECT version, description, success
FROM pld.flyway_schema_history
ORDER BY installed_rank;

SELECT code, description
FROM pld.roles
ORDER BY code;
```

The expected business tables are `accounts`, `roles`, and `account_roles`, along with `flyway_schema_history`. Default roles are `USER`, `MODERATOR`, and `ADMIN`.

## Database design

| Property | Value |
| --- | --- |
| Container | `bartz-postgres` |
| Database | `pld_db` |
| Schema | `pld` |
| Database role | `pld_user` |
| Docker network | `bartz-network` |
| Local persistent volume | `bartz-postgres-data` |

```mermaid
erDiagram
    ACCOUNTS ||--o{ ACCOUNT_ROLES : receives
    ROLES ||--o{ ACCOUNT_ROLES : assigned_as
    ACCOUNTS {
        uuid id PK
        varchar email
        varchar password_hash
        varchar status
        boolean email_verified
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    ROLES {
        uuid id PK
        varchar code UK
        varchar description
        timestamptz created_at
    }
    ACCOUNT_ROLES {
        uuid account_id PK,FK
        uuid role_id PK,FK
        timestamptz assigned_at
    }
```

### Database conventions

- UUID primary keys for accounts and roles.
- Case-insensitive email uniqueness via a unique index on `LOWER(email)`.
- Explicit account-role association with a composite primary key.
- UTC-oriented timestamp handling using Java `Instant` and PostgreSQL `TIMESTAMPTZ`.
- Optimistic locking with `@Version` mapped to Java `Long` and PostgreSQL `BIGINT`.
- Flyway owns schema changes; Hibernate uses `ddl-auto: validate`.

Do not edit an already-applied versioned migration. Add a new migration instead. Do not remove the shared Docker volume unless all stored data is intentionally being discarded.

### Account lifecycle

```mermaid
stateDiagram-v2
    [*] --> PENDING_VERIFICATION : Register
    PENDING_VERIFICATION --> ACTIVE : Verify email
    ACTIVE --> SUSPENDED : Suspend
    SUSPENDED --> ACTIVE : Reactivate verified account
    PENDING_VERIFICATION --> DEACTIVATED : Deactivate
    ACTIVE --> DEACTIVATED : Deactivate
    SUSPENDED --> DEACTIVATED : Deactivate
```

These states are modeled in the account domain. External verification, suspension and recovery workflows still require implementation.

## Account registration

The internal registration service performs email normalization, password validation, duplicate account checks, password encoding, account persistence, and default `USER` role assignment. Account creation and role assignment share a database transaction. The database unique index protects against concurrent duplicate registrations.

### Planned REST contract

> The controller and security configuration are pending. This contract is illustrative and is not yet a callable endpoint.

```http
POST /api/v1/accounts/register
Content-Type: application/json
```

```json
{
  "email": "player@example.com",
  "password": "Example-Only-Password-2026"
}
```

Proposed response — `201 Created`:

```json
{
  "id": "b4dd9e12-92ef-4ed4-a30c-456796212abc",
  "email": "player@example.com",
  "status": "PENDING_VERIFICATION",
  "emailVerified": false,
  "createdAt": "2026-12-05T05:00:00Z"
}
```

The response contract and duplicate-email behavior will be reviewed for account enumeration risks before public deployment. Registration does not issue access or refresh tokens.

## Security principles

- Passwords are encoded using Spring Security's `DelegatingPasswordEncoder`; the current BCrypt-based validator enforces a minimum of 15 Unicode code points and a maximum of 72 UTF-8 bytes.
- Raw passwords, password hashes, and signing secrets must not appear in API responses or logs.
- Public registration must never accept privileged roles from clients.
- Account state changes use explicit domain operations.
- Credentials are provided through environment configuration, not committed source files.
- Planned OAuth 2.0 / OIDC support will use established Spring authorization server facilities, Authorization Code with PKCE, persistent signing keys, and controlled token lifecycles.
- Production readiness requires verification and recovery flows, rate limiting, abuse protections, session/token revocation, appropriate CSRF handling, security testing, and a review of password hashing policy.

## Testing

```bash
./mvnw test
./mvnw clean verify
```

These commands run the tests configured in the repository. Dedicated registration unit tests and PostgreSQL integration tests are planned; a successful compile or application startup is not evidence that the full registration flow has passed integration testing.

## Development roadmap

| Milestone | Status |
| --- | --- |
| Shared PostgreSQL infrastructure | Implemented |
| Flyway migrations and default roles | Implemented |
| Account and authorization entities | Implemented |
| JPA repositories and auditing | Implemented |
| Password encoding and validation | Implemented |
| Registration DTOs and transactional service | Implemented |
| Centralized HTTP exception handling | Next |
| Registration controller and security filter chains | Planned |
| Registration unit and integration tests | Planned |
| Email verification and account recovery | Planned |
| OAuth 2.0 / OIDC server and client configuration | Planned |
| Persistent authorizations, consent and signing keys | Planned |
| Token claims, refresh and revocation | Planned |
| Transactional outbox and Kafka integration | Planned |
| Containerized application and production hardening | Planned |

## Naming conventions

The service uses an internal job-themed codename. Database identifiers use its abbreviated form, while Java packages and application identifiers use the full service name.

```text
Service          paladin
Base package     com.xyz.job.paladin
Database         pld_db
Schema           pld
Database user    pld_user
Env prefix       PLD_
Application port 8081
```

---

Paladin is under active development. This README describes the current implementation checkpoint and intended architecture; it does not imply production readiness.
