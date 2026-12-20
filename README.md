# Paladin

**Identity & Access Management Service**

![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white) ![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4.x-6DB33F?logo=springboot&logoColor=white) ![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white) ![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white) ![Status](https://img.shields.io/badge/Status-In%20Development-orange)

Paladin is the identity and access management (IAM) microservice of a gaming-focused social platform. It owns private account identities, credentials, account lifecycle rules, and platform-level roles. It will become the central OAuth 2.0 Authorization Server and OpenID Connect (OIDC) identity provider for the web application, future mobile app, and platform microservices.

> **Development checkpoint — December 20, 2026:** Account registration, single-use email verification, verification resend, database-backed role mapping and session-based login have been implemented and manually exercised. The OAuth 2.0 server configuration and local RSA signing keystore now allow the application to start. End-to-end token issuance and OIDC remain unverified/in development. This service is not production-ready.

## Table of contents

- [Features](#features)
- [Technology stack](#technology-stack)
- [Architecture](#architecture)
- [Service boundaries](#service-boundaries)
- [Project structure](#project-structure)
- [Getting started](#getting-started)
- [Database design](#database-design)
- [API reference](#api-reference)
- [Email verification](#email-verification)
- [Authentication and authorization](#authentication-and-authorization)
- [Security considerations](#security-considerations)
- [Manual verification and testing](#manual-verification-and-testing)
- [Development roadmap](#development-roadmap)
- [Naming conventions](#naming-conventions)

## Features

### Implemented

- Account registration with normalized email, password encoding, and default `USER` role assignment.
- Account lifecycle states: `PENDING_VERIFICATION`, `ACTIVE`, `SUSPENDED`, and `DEACTIVATED`.
- Cryptographically random, single-use email verification tokens stored as SHA-256 hashes.
- Token expiration (24 hours), consumption, and revocation.
- Resend verification with a 60-second cooldown and replacement of outstanding tokens.
- Email delivery via Spring Mail and transaction-bound application events.
- Local email capture through Mailpit.
- Database-backed Spring Security `UserDetailsService` and role-to-authority mapping.
- Username/password authentication through `DaoAuthenticationProvider` and the existing password encoder.
- Spring Security form login and server-side sessions.
- Protected current-account endpoint for authentication validation.
- Flyway migrations and Actuator health endpoint.

### In progress / planned

- OAuth 2.0 Authorization Server and OpenID Connect configuration.
- Registered web client, Authorization Code Flow with PKCE, access and identity tokens, and stable account subject identifiers.
- Signing keys and persistent OAuth authorization/consent state.
- Frontend verification links, password recovery, token lifecycle, and revocation.
- Production security, abuse prevention, reliable mail delivery, and automated testing.

## Technology stack

| Technology | Purpose |
| --- | --- |
| Java 21 | Application language |
| Spring Boot 4.x | Application framework |
| Spring Security | Authentication, authorization, and password encoding |
| Spring Authorization Server | OAuth 2.0 / OIDC (dependency present; configuration in progress) |
| Spring Data JPA / Hibernate | Persistence, dirty checking, and locking |
| PostgreSQL 17 | Relational database |
| Flyway | Versioned database migrations |
| Spring Mail | SMTP email delivery |
| Mailpit | Local SMTP capture and email inspection |
| Jakarta Validation | Request validation |
| Lombok | Boilerplate reduction |
| Maven Wrapper | Build and dependency management |
| Docker Compose | Shared local infrastructure |
| Spring Boot Actuator | Operational health endpoint |

## Architecture

Paladin uses **package by feature with layered organization within each feature**. Domain entities encapsulate business operations, services coordinate transactional workflows, repositories manage persistence, and controllers expose API contracts.

```mermaid
flowchart LR
    B[Browser and API client] --> API[Paladin REST endpoints]
    B --> Login[Spring Security form login]
    API --> Reg[Registration and verification services]
    Reg --> DB[(pld_db)]
    Reg --> Event[After-commit email listener]
    Event --> Mail[EmailService and SMTP]
    Mail --> MP[Mailpit - local]
    Login --> Auth[DaoAuthenticationProvider]
    Auth --> UDS[PaladinUserDetailsService]
    UDS --> DB
    Login --> Session[SecurityContext and HTTP session]
    API -. Planned .-> OAuth[OAuth 2.0 / OIDC]
    OAuth -. Planned tokens .-> Clients[Web and mobile clients]
    Clients -. Planned API access .-> RS[Protected resource services]
```

Solid connections represent the implemented foundation; dashed connections represent planned integrations. The session-based login is the foundation for the authorization server, not a replacement for OAuth access tokens.

## Service boundaries

| Paladin owns | Other services own (planned) |
| --- | --- |
| Private account identity and email | Public gaming profiles — Blue Mage |
| Password credentials and verification | Publisher memberships and publishing permissions — Orator |
| Account lifecycle and platform roles | Creator and streamer capabilities — Dancer |
| User authentication and token issuance | External gaming account connections — Summoner |
| Account security and recovery | API routing — Sentinel; gaming content and social features |

Other microservices must not directly read or write Paladin's database. Future integrations will use explicit API contracts, verified access tokens, and domain events. Publisher and streamer capabilities are separate from the current general platform roles.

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
    │   │   │   ├── controller/       # CurrentAccountController
    │   │   │   ├── entity/           # Account
    │   │   │   ├── enums/            # AccountStatus
    │   │   │   └── repository/
    │   │   ├── authentication/
    │   │   │   ├── registration/     # Registration workflow
    │   │   │   └── service/          # PaladinUserDetailsService
    │   │   ├── authorization/
    │   │   │   ├── entity/           # Role, AccountRole, AccountRoleId
    │   │   │   ├── enums/            # RoleType
    │   │   │   ├── repository/
    │   │   │   └── config/           # Registered-client configuration (in progress)
    │   │   ├── common/
    │   │   ├── notification/
    │   │   │   └── service/          # EmailService
    │   │   ├── security/
    │   │   │   ├── config/           # SecurityConfig, AuthenticationProviderConfig
    │   │   │   └── validation/
    │   │   └── verification/
    │   │       ├── controller/
    │   │       ├── dto/
    │   │       ├── entity/
    │   │       ├── event/
    │   │       ├── exception/
    │   │       ├── listener/
    │   │       ├── repository/
    │   │       └── service/          # EmailVerificationService
    │   └── resources/
    │       ├── application.yaml
    │       ├── application-local.yaml
    │       └── db/migration/
    │           ├── V1__create_accounts_table.sql
    │           ├── V2__create_roles_table.sql
    │           ├── V3__create_account_roles_table.sql
    │           ├── V4__seed_default_roles.sql
    │           └── V5__create_email_verification_tokens_table.sql
    └── test/java/
```

This is a feature-level overview of the current design, not an exhaustive list of every source file. Authorization Server configuration is still being developed.

## Getting started

### Prerequisites

- JDK 21
- Git
- Docker with Docker Compose v2
- Access to the shared `bartz-infrastructure` repository

The repository includes the Maven Wrapper, so a separate Maven installation is not required.

### 1. Start local infrastructure

From `bartz-infrastructure`, configure the local `.env` file. Replace placeholders with local credentials; never commit real passwords.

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

```bash
docker compose up -d postgres mailpit
docker compose ps
```

| Dependency | Local address | Purpose |
| --- | --- | --- |
| `bartz-postgres` | `localhost:5432` | Paladin database |
| `bartz-mailpit` (SMTP) | `localhost:1025` | Capture outgoing mail |
| Mailpit web inbox | `http://localhost:8025` | Inspect captured verification emails |

PostgreSQL initialization scripts run when the database volume is first initialized. Existing volumes require explicit provisioning for new databases or roles. Mailpit should remain local-only; it is not a production mail provider.

### 2. Configure Paladin

The local database settings established for Paladin are:

| Variable | Local default |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `local` |
| `PLD_DB_HOST` | `localhost` |
| `PLD_DB_PORT` | `5432` |
| `PLD_DB_NAME` | `pld_db` |
| `PLD_DB_USER` | `pld_user` |
| `PLD_DB_PASSWORD` | Required; no committed password |

```bash
export SPRING_PROFILES_ACTIVE=local
export PLD_DB_PASSWORD='<local-paladin-password>'
```

Check the exact property/environment-variable bindings in `application-local.yaml` for your branch. The infrastructure Compose `.env` file is not automatically loaded by a separately running Spring Boot process.

Local mail configuration (merge into the existing YAML):

```yaml
spring:
  mail:
    host: localhost
    port: 1025
    properties:
      "[mail.smtp.auth]": false
      "[mail.smtp.starttls.enable]": false
      "[mail.smtp.connectiontimeout]": 5000
      "[mail.smtp.timeout]": 5000
      "[mail.smtp.writetimeout]": 5000

paladin:
  mail:
    from: no-reply@paladin.test
```

SMTP authentication and TLS are disabled only for the local Mailpit setup. Configure secured SMTP separately for deployment.

### 3. Configure the local signing keystore

Create a persistent RSA key pair once per local development machine (skip if the keystore already exists):

```bash
mkdir -p ~/.paladin
chmod 700 ~/.paladin
keytool -genkeypair -alias paladin-signing \
  -keyalg RSA -keysize 3072 -sigalg SHA256withRSA \
  -storetype PKCS12 -keystore ~/.paladin/paladin-signing.p12 \
  -validity 3650 -dname "CN=Paladin Local Signing"
chmod 600 ~/.paladin/paladin-signing.p12
```

Choose a strong password when prompted. Keep the keystore outside the repository. Merge the following settings into the existing local configuration:

```yaml
paladin:
  authorization:
    issuer: http://localhost:8081
    signing-key:
      location: file:${user.home}/.paladin/paladin-signing.p12
      alias: paladin-signing
      password: ${PLD_SIGNING_KEY_PASSWORD}
```

**Required whenever a new terminal session is opened (macOS/Zsh):**

```zsh
read -rs 'PLD_SIGNING_KEY_PASSWORD?Enter keystore password: '
export PLD_SIGNING_KEY_PASSWORD
```

Enter the existing keystore password; input is hidden. Run Maven from that same terminal. The exported variable is inherited by child processes, but does not persist across terminal sessions. The keystore file itself persists; do not regenerate it merely because a terminal was closed. A missing variable causes a `PlaceholderResolutionException` at startup. Never commit the password or private key.

### 4. Run Paladin

```bash
./mvnw clean compile
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

```text
Application: http://localhost:8081
JDBC URL:    jdbc:postgresql://localhost:5432/pld_db?currentSchema=pld
Schema:      pld
User:        pld_user
```

Flyway applies pending migrations and Hibernate validates the mapped schema. If Paladin later runs inside `bartz-network`, use the Compose service hostnames `postgres` and `mailpit` instead of `localhost`.

Verify startup:

```bash
curl -i http://localhost:8081/actuator/health
```

Expected health status: `UP`.

Check the public signing-key endpoint:

```bash
curl -i http://localhost:8081/oauth2/jwks
```

Expected: HTTP 200 and an RSA public JWK, with no private-key parameters. Successful application startup has been reported; the endpoint and full authorization code flow still require verification.

## Database design

| Property | Value |
| --- | --- |
| Database | `pld_db` |
| Schema | `pld` |
| Database role | `pld_user` |
| Docker network | `bartz-network` |
| Persistent volume | `bartz-postgres-data` |

```mermaid
erDiagram
    ACCOUNTS ||--o{ ACCOUNT_ROLES : receives
    ROLES ||--o{ ACCOUNT_ROLES : assigned_as
    ACCOUNTS ||--o{ EMAIL_VERIFICATION_TOKENS : owns
    ACCOUNTS {
        uuid id PK
        varchar email UK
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
    EMAIL_VERIFICATION_TOKENS {
        uuid id PK
        uuid account_id FK
        varchar token_hash UK
        timestamptz created_at
        timestamptz expires_at
        timestamptz consumed_at
        timestamptz revoked_at
        bigint version
    }
```

### Database conventions

- UUID primary keys for accounts, roles, and verification tokens.
- Account email is normalized using `strip()` and `toLowerCase(Locale.ROOT)`.
- Explicit account-role join entity using a composite primary key and assignment timestamp.
- Default role codes: `USER`, `MODERATOR`, `ADMIN`.
- Optimistic locking with JPA `@Version` and `BIGINT` columns.
- A partial unique index permits only one outstanding (not consumed or revoked) verification token per account; expired tokens remain outstanding until replaced or otherwise invalidated.
- Flyway owns schema changes; Hibernate uses `ddl-auto: validate`.

Never modify an applied versioned migration; add a new migration instead. Do not remove the shared PostgreSQL volume unless data loss is intentional.

## API reference

Base URL: `http://localhost:8081`

| Method | Path | Access | Expected success |
| --- | --- | --- | --- |
| POST | `/api/v1/accounts/register` | Public | Successful 2xx registration response |
| POST | `/api/v1/accounts/verify-email` | Public | `204 No Content` |
| POST | `/api/v1/accounts/resend-verification` | Public | `204 No Content` |
| GET | `/login` | Public | Generated login page |
| POST | `/login` | Form login, CSRF protected | Redirect on successful login |
| GET | `/api/v1/accounts/me` | Authenticated session | `200 OK` (plain-text email) |
| GET | `/actuator/health` | Public | Health status |

### Register an account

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

Registration persists an account in `PENDING_VERIFICATION`, assigns the `USER` role, creates a verification token, and requests an email after commit. The API must not return the raw verification token or password hash. Refer to the current registration DTO/controller for the exact response shape and status code.

### Verify an email address

```http
POST /api/v1/accounts/verify-email
Content-Type: application/json
```

```json
{
  "token": "<original-token-from-mailpit>"
}
```

A successful request returns `204 No Content`, consumes the token, and activates the account. Invalid, expired, consumed, or revoked tokens are rejected with `400 Bad Request`.

### Resend verification

```http
POST /api/v1/accounts/resend-verification
Content-Type: application/json
```

```json
{
  "email": "player@example.com"
}
```

For a valid pending account outside the 60-second cooldown, a new token replaces the outstanding token and a new email is requested. The API also returns a generic `204` for nonexistent accounts, already verified accounts, and cooldown-blocked requests. This response does **not** guarantee an email was sent.

### Get the current account

Visit `/login` in a browser and sign in using a verified account. With no saved request, successful login redirects to `/api/v1/accounts/me`.

```http
GET /api/v1/accounts/me
```

The current response is a plain-text email, for example:

```text
player@example.com
```

This endpoint validates session authentication and currently returns no other account attributes. Its final contract may evolve or be superseded by OIDC UserInfo for identity use cases.

## Email verification

```mermaid
sequenceDiagram
    participant U as User
    participant P as Paladin
    participant D as PostgreSQL
    participant M as SMTP / Mailpit
    U->>P: POST /register
    P->>D: Save account and default role
    P->>D: Save hashed verification token
    Note over P,D: Same database transaction
    P->>D: Commit
    P->>M: Send original token (after commit)
    U->>P: POST /verify-email with original token
    P->>D: Lock account, look up and validate hash
    P->>D: Consume token and activate account
    P->>D: Commit both updates
    P-->>U: 204 No Content
```

The generator uses 32 secure random bytes encoded as URL-safe Base64. Only the SHA-256 hash is stored in PostgreSQL. Tokens are valid for 24 hours and can be consumed only once. Reissuing a token revokes the previous outstanding token.

Token creation and verification coordinate via account-level pessimistic locking. Revocation is explicitly flushed before insertion to satisfy the outstanding-token unique index; that flush does not commit. Verification changes managed entities using Hibernate dirty checking and commits them together.

`EmailVerificationRequestedEvent` is published within the transaction and handled using `@TransactionalEventListener(AFTER_COMMIT)`. This prevents mail from being sent for a rolled-back account or token. The current mechanism is synchronous, in-memory, and best-effort; if SMTP fails after commit or the process stops, delivery is not guaranteed. Reliable delivery/retry remains planned.

The current email contains a raw token suitable for local testing. The intended product experience is a one-time verification link to a web page that submits a POST confirmation; the frontend route and link generation are not implemented yet.

## Authentication and authorization

### Current authentication flow

```mermaid
flowchart LR
    A[Login form] --> M[AuthenticationManager]
    M --> P[DaoAuthenticationProvider]
    P --> U[PaladinUserDetailsService]
    U --> R[Account and AccountRole repositories]
    P --> E[PasswordEncoder]
    P --> S[Authenticated SecurityContext]
    S --> H[HTTP session]
```

`PaladinUserDetailsService` loads account credentials and assigned roles, exposing them through Spring Security's `UserDetails` contract. Active, verified accounts are eligible to authenticate with a valid password; suspended, inactive, and unverified accounts are rejected. Role codes are mapped into Spring Security `GrantedAuthority` values.

| Database role | Authority | Intended responsibility |
| --- | --- | --- |
| `USER` | `ROLE_USER` | Standard user |
| `MODERATOR` | `ROLE_MODERATOR` | Moderation |
| `ADMIN` | `ROLE_ADMIN` | Platform administration |

Role mapping is implemented; feature-specific moderator/admin authorization endpoints are not yet implemented. The current browser login uses a server-side session (`JSESSIONID`), not a JWT.

### Target authorization server

Paladin will issue access tokens and OIDC identity tokens to registered applications. The proposed first client is `paladin-web`, a React public client using Authorization Code Flow with PKCE. The local callback `http://localhost:5173/auth/callback` is a proposed frontend route, not yet available. A permanent Postman OAuth client is not required. The final web session/token storage architecture (including a possible backend-for-frontend) and production client persistence are still design decisions.

## Security considerations

- Keep passwords, password hashes, raw verification tokens, session identifiers, and signing keys out of logs and API responses.
- Passwords use the existing Spring Security password encoder. Do not compare raw passwords with custom hashing logic.
- Default roles are assigned by the server; do not allow clients to self-assign elevated roles.
- Apply authorization rules explicitly and deny unmatched requests. The current account endpoint requires authentication.
- Selective CSRF exclusions apply only to stateless registration, verification and resend POST routes; form login retains CSRF protection.
- The generic resend response reduces direct account enumeration but does not eliminate timing side channels.
- The 60-second resend cooldown is not comprehensive abuse protection. Add per-account and network-level rate limits, production email security, safe error handling and monitoring.
- Before deployment, review account pre-hijacking protections, verified registration ownership, password recovery, session invalidation, and role-change/token revocation semantics.
- For future OAuth/OIDC, use stable account UUIDs as subject identifiers, explicit audience and scope validation, HTTPS, and durable signing key and authorization management.

## Manual verification and testing

The following flows have been manually exercised during development using Postman, Mailpit, PostgreSQL, and the browser: registration, email delivery, successful verification, rejection of a reused token, resend behavior, default role assignment, and session login redirect to `/me`.

Recommended regression checks:

1. Register a new account; inspect Mailpit and confirm the database account is pending verification.
2. Verify using the original token; confirm `ACTIVE`, `email_verified = true`, and non-null `consumed_at`.
3. Submit the same token again; expect `400`.
4. For a separate pending account, request a resend before and after 60 seconds; confirm that only eligible requests produce new tokens and that the old token is revoked.
5. Sign in as a verified user; confirm the `/me` response. In a separate private browser session, confirm `/me` requires login. Check rejection of wrong passwords and ineligible accounts.

Example database inspection (no raw secrets or token hashes selected):

```sql
SELECT a.email, a.status, a.email_verified, r.code
FROM pld.accounts a
LEFT JOIN pld.account_roles ar ON ar.account_id = a.id
LEFT JOIN pld.roles r ON r.id = ar.role_id;

SELECT account_id, created_at, expires_at, consumed_at, revoked_at
FROM pld.email_verification_tokens
ORDER BY created_at DESC;
```

Automated unit and integration tests have been deferred during initial implementation. The Maven commands for running configured tests are:

```bash
./mvnw test
./mvnw clean verify
```

Manual testing and successful compilation do not establish full integration coverage or production readiness.

## Development roadmap

| Milestone | Status |
| --- | --- |
| PostgreSQL and Mailpit infrastructure | Implemented |
| Account, role, and token migrations | Implemented |
| Registration and default roles | Implemented; manually exercised |
| Email verification and resend | Implemented; manually exercised |
| Transaction-aware email delivery | Implemented; best-effort local delivery |
| UserDetailsService and authority mapping | Implemented |
| Session-based login and current-account endpoint | Implemented; manually exercised |
| Registered OAuth client design | Configured locally; flow unverified |
| Separate Authorization Server filter chain and issuer settings | Implemented; local startup confirmed |
| Local persistent RSA signing key and JWK source | Implemented; local startup confirmed |
| OIDC and OAuth 2.0 access/ID token issuance | In progress; flow unverified |
| Authorization Code with PKCE and stable subject claim | Planned |
| React registration, verification and login integration | Planned |
| Protected downstream resource server integration | Planned |
| Persistent authorization state, key management, and token revocation | Planned |
| Password recovery and reliable email delivery | Planned |
| Centralized error handling and security hardening | Planned |
| Unit, integration, concurrency and security testing | Deferred |

The next milestone is the minimum viable OAuth 2.0/OIDC implementation, followed by React and the gaming profile service. Additional identity features can then evolve alongside the rest of the platform.

## Naming conventions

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

Paladin is under active development. This document describes the current project checkpoint and target architecture, not a claim of production readiness.
