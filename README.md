# Student API — Spring Boot testing practice

A personal Java exercise combining a small REST API with unit and persistence testing. This repository is a learning project, not a production-ready application.

## Stack

- Java 17 and Spring Boot 3.2.4
- Spring Web, Spring Data JPA and Jakarta Validation
- JUnit 5, AssertJ and H2 for testing
- Maven

## What the repository contains

The student API is organized into controller, service and repository layers. It includes a list operation, a lookup by ID, student creation with a duplicate-email check, and deletion with an existence check.

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/v1/students/all` | List students |
| GET | `/api/v1/students/id?studentId=1` | Return the student's ID |
| POST | `/api/v1/students` | Add a student |
| DELETE | `/api/v1/students/{studentId}` | Delete a student |

The existing tests illustrate a basic calculator unit test and a repository test for email existence.

## Run locally

Prerequisites: JDK 17 and Maven. Review the local database settings in `src/main/resources` before running the application. Never reuse or commit real database credentials; use environment variables for sensitive configuration.

```bash
mvn clean test
mvn spring-boot:run
```

The default configuration references an in-memory H2 database. The development profile references PostgreSQL and requires appropriate local configuration.

## Current limitations and next steps

- The repository test currently combines two Spring test bootstrap annotations; simplify the test configuration and verify the suite.
- Add negative cases, service-level tests and controller-level integration tests.
- Externalize sensitive configuration and validate the application startup.
- Improve error responses, dependency version management and add continuous integration.

The commands above are intended for local validation; this documentation does not claim that the current build or tests pass.
