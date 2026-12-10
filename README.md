# Student API — Java 21 & Spring Boot

A personal backend portfolio project demonstrating a layered REST API, validation, automated tests and containerized delivery. This is a learning and demonstration project, not a production-ready student management system.

## Technology

- Java 21, Spring Boot 3.5.16, Maven
- Spring MVC, Spring Data JPA, Bean Validation
- H2 for disposable local data, PostgreSQL for the development profile
- JUnit 5, Mockito, MockMvc, AssertJ, Testcontainers
- OpenAPI/Swagger UI, Docker

The Spring Boot 3.5 line is used here as an intermediate migration from 3.2. It has reached the end of open-source support; upgrade to a supported Spring Boot generation before production use.

## Run locally

Requires JDK 21 and Maven. The default profile uses an in-memory H2 database and recreates the schema on restart. Use synthetic data only.

```bash
mvn -B -ntp clean verify
mvn spring-boot:run
```

Open [Swagger UI](http://localhost:8080/swagger-ui.html) or the [OpenAPI document](http://localhost:8080/v3/api-docs).

## REST API

| Method | Path | Expected response |
| --- | --- | --- |
| GET | /api/v1/students/all | 200 — students |
| GET | /api/v1/students/id?studentId=1 | 200 — ID, or 404 |
| POST | /api/v1/students | 201 — created; 400 invalid input; 409 duplicate email |
| DELETE | /api/v1/students/{studentId} | 204 — deleted, or 404 |

Example:

```bash
curl -X POST http://localhost:8080/api/v1/students \
  -H 'Content-Type: application/json' \
  -d '{"name":"Alex","email":"alex@example.test","gender":"OTHER"}'
curl http://localhost:8080/api/v1/students/all
```

## PostgreSQL development profile

Set `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` in your local environment. For example, the URL format is `jdbc:postgresql://localhost:5432/studentdb`. Never commit real credentials. The optional `DB_DDL_AUTO` defaults to `update` for local development only.

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Tests

`mvn clean verify` runs the unit, web-layer and repository tests. The PostgreSQL test uses Testcontainers and is skipped if Docker is unavailable. Use a running Docker engine for full validation.

## Docker

```bash
docker build -t student-api:local .
docker run --rm -p 127.0.0.1:8080:8080 student-api:local
```

The default container uses disposable H2 data and runs as an unprivileged user. The API has no authentication and must not be exposed publicly or used with personal data.

## Structure

```text
src/main/java/org/popinsky/unittest/
  controller/    HTTP endpoints and request validation
  service/       Business rules and transaction boundaries
  repositiory/   Spring Data persistence
  model/         Student entity
  exception/     Domain errors mapped to HTTP statuses
src/test/java/   Service, MVC, JPA and PostgreSQL test cases
```

## Further improvements

- Migrate to a supported Spring Boot generation.
- Add database migrations, authentication and authorization.
- Handle concurrent duplicate-email inserts with a consistent error response.
- Extend validation, pagination and integration coverage.
- Verify build, tests and Docker image in CI before presenting the project as validated.

The project intentionally preserves the original API paths and existing learning exercise.
