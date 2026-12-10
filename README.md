# Student Studio — Java / Angular full-stack portfolio

A personal demonstration of a secure student directory. The goal is to illustrate maintainable software delivery, not to operate a real student information system. Use fictional data only.

## Stack and capabilities

- Java 21, Spring Boot 4.1.3, REST and OpenAPI
- Angular 21, TypeScript, reactive forms, accessible responsive interface
- Hexagonal-style architecture: domain record and input/output ports, Spring application service, JPA persistence adapter and HTTP adapter
- PostgreSQL, H2 for isolated tests, validation and HTTP error mapping
- Keycloak OAuth2 / OpenID Connect, authorization code with PKCE, JWT issuer/audience checks, reader/editor access control
- JUnit, Mockito, MockMvc, Testcontainers and Playwright
- Docker Compose, GitHub Actions CI and browser-level checks

## Run the local demonstration

Prerequisites: Docker with Compose, Bash and OpenSSL. Clone the repository, select the intended branch, then:

```bash
bash scripts/setup-local.sh
docker compose up --build -d
```

Open [Student Studio](http://localhost:4200/). Keycloak authenticates the user. The two fictional accounts are `editor` (create/read/update/delete) and `reader` (read-only). Their randomly generated local passwords are in your ignored `.env` file, under `DEMO_EDITOR_PASSWORD` and `DEMO_READER_PASSWORD`. The admin console is at [localhost:8081](http://localhost:8081/). Open [Swagger UI](http://localhost:8080/swagger-ui.html) for the API description. API calls require a valid access token for the student API. All published ports are loopback-only.

Stop services with `docker compose down`. PostgreSQL data persists in the local volume; `docker compose down -v` additionally deletes the demonstration database. The Keycloak development container imports the realm on startup.

## Architecture

```mermaid
flowchart LR
  UI[Angular UI] -->|OIDC authorization code + PKCE| KC[Keycloak]
  UI -->|REST + access token| WEB[HTTP adapter / Spring Security]
  WEB --> IN[StudentUseCases]
  IN --> APP[StudentService]
  APP --> DOMAIN[StudentData]
  APP --> OUT[StudentStore]
  OUT --> JPA[JPA persistence adapter]
  JPA --> DB[(PostgreSQL)]
  WEB -. JWT verification .-> KC
```

The domain model and ports do not depend on JPA or HTTP. The application service uses Spring transaction boundaries. The persistence adapter owns entity conversion. The original repository package spelling is retained to avoid unnecessary migration.

| Method | Path | Expected response |
| --- | --- | --- |
| GET | /api/v1/students | 200 list (reader/editor) |
| GET | /api/v1/students/{id} | 200 / 404 |
| POST | /api/v1/students | 201 / 400 / 409 (editor) |
| PUT | /api/v1/students/{id} | 200 / 400 / 404 / 409 (editor) |
| DELETE | /api/v1/students/{id} | 204 / 404 (editor) |

Legacy GET /all and GET /id?studentId=1 remain available. Requests without a token receive 401; insufficient roles receive 403.

## Validation

```bash
mvn -B -ntp clean verify
cd frontend
npm install
npm run build
```

The backend suite exercises the application service, web adapter, authorization and database. PostgreSQL Testcontainers requires Docker. With the Compose stack running, install Chromium with `npx playwright install chromium`, export the demo passwords from your local .env, then run `npm run test:e2e` inside frontend. CI builds the images, verifies OpenAPI and unauthenticated access, and runs editor/reader browser journeys. Consult the CI results for the exact commit before relying on the application.

## Security scope

This is a local development demonstration: Keycloak runs in development mode, the API uses HTTP on loopback, and the dev database uses Hibernate schema update. Use real TLS, supported hardened images, database migrations, secret management, authorization review, dependency auditing and monitoring before any production use. The explicit local-demo profile disables authentication for local synthetic-data tests and binds to loopback by default; do not expose it. The default profile and Compose require JWT authentication. Do not commit .env or reuse old database credentials. Previously committed secrets, if real, require rotation and history remediation independently of this change.

## Portfolio context

This repository is a personal project improved with AI-assisted development. It is not client or employer code. The architecture, tests and documented setup are intended as a technical discussion example; no deployment or customer outcome is claimed.
