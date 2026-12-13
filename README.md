# Tasca S4.01 - Introducció a Spring Boot

An introduction to Spring Boot through a small REST API for managing users (`userapi`). The exercise is split into three levels, each one building on the previous one, from a single health-check endpoint to a layered architecture with unit and integration tests.

## Levels

| Level | Folder | Summary |
|---|---|---|
| Level 1 | [`nivell1`](nivell1/userapi/README.md) | First Spring Boot application with a `GET /health` endpoint. |
| Level 2 | [`nivell2`](nivell2/userapi/README.md) | In-memory user CRUD (`/users`): list, filter by name, get by id and create. |
| Level 3 | [`nivell3`](nivell3/userapi/README.md) | Refactoring into a layered architecture (controller, service, repository), unique email rule, Mockito tests and JaCoCo code coverage. |

Each level is a self-contained Maven project located in `nivellX/userapi`.

## Tech stack

- **Java 25**
- **Spring Boot 4.2.0** (Spring Web MVC, DevTools)
- **Maven** (Maven Wrapper included)
- **JUnit 5**, **MockMvc** and **Mockito** for testing
- **Jakarta Bean Validation** (level 3)
- **JaCoCo** for code coverage (level 3)

## Requirements

- JDK 25
- No local Maven installation is required, as each project ships with the Maven Wrapper (`mvnw`).

## Running a level

```bash
cd nivell3/userapi      # or nivell1/userapi, nivell2/userapi
./mvnw spring-boot:run
```

The application starts on port **9000**, so you can check it with:

```bash
curl http://localhost:9000/health
```

## Running the tests

```bash
cd nivell3/userapi
./mvnw test
```

## Licence

This project is licensed under the MIT Licence. See [LICENSE](LICENSE) for details.
