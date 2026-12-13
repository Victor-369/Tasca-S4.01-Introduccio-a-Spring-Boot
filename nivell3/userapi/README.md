# Level 3 - Layered architecture

Refactoring of the Level 2 API into a layered architecture. In Level 2 the `UserController` handled HTTP requests, contained the business logic and accessed the data directly, breaking the **Single Responsibility** and **Dependency Inversion** principles. In this level each responsibility lives in its own layer:

- **Controller** (`UserController`): receives HTTP requests, validates the input and delegates to the service.
- **Service** (`UserService` / `UserServiceImpl`): contains the business logic and rules, such as the unique email check.
- **Repository** (`UserRepository` / `InMemoryUserRepository`): accesses the data, currently an in-memory list.

Each layer depends on the **interface** of the layer below, injected through the constructor, so the implementation can be replaced (for example, with a database) without changing the rest of the application.

### Creating a user, step by step

```
Client ──POST /users──▶ UserController ──createUser(name, email)──▶ UserServiceImpl
                                                                        │
                                                   existsByEmail(email) ▼
                                                              UserRepository
                                                                        │
                           email exists → EmailAlreadyExistsException (409 Conflict)
                           email is new → new UUID → save(user) → 201 Created
```

## Project structure

```
src/main/java/cat/itacademy/s04/t01/userapi
├── UserapiApplication.java
├── controllers
│   ├── ApiExceptionHandler.java         # @RestControllerAdvice: exceptions -> ProblemDetail
│   ├── HealthController.java            # GET /health
│   └── UserController.java              # /users endpoints, delegates to UserService
├── dtos
│   ├── CreateUserDto.java               # Request body for POST /users (validated)
│   └── HealthDto.java
├── exceptions
│   ├── EmailAlreadyExistsException.java # Mapped to 409 Conflict
│   └── UserNotFoundException.java       # Mapped to 404 Not Found
├── models
│   └── User.java                        # Immutable record; validates its fields and normalises the email
├── repositories
│   ├── UserRepository.java              # Data access contract
│   └── InMemoryUserRepository.java      # @Repository backed by a list
└── services
    ├── UserService.java                 # Use cases
    └── UserServiceImpl.java             # @Service with the business rules
```

## Endpoints

| Method | Path | Description | Response |
|---|---|---|---|
| `GET` | `/health` | Health check | `200 OK` - `{"status": "OK"}` |
| `GET` | `/users` | Lists every user | `200 OK` - JSON array |
| `GET` | `/users?name=jo` | Lists users whose name contains the text (case-insensitive) | `200 OK` - JSON array |
| `GET` | `/users/{id}` | Returns the user with that id | `200 OK` or `404 Not Found` |
| `POST` | `/users` | Creates a user with a new `UUID` | `201 Created`, `400 Bad Request` (invalid data) or `409 Conflict` (email already registered) |

`ApiExceptionHandler` turns `UserNotFoundException` (`404`) and `EmailAlreadyExistsException` (`409`) into responses in the standard **Problem Details** format (RFC 9457).

### Business rules

- `name` and `email` are mandatory and the email must have a valid format (`@NotBlank`, `@Email` on `CreateUserDto`).
- Emails are normalised (trimmed and lower-cased) and must be unique: creating a user with an existing email throws `EmailAlreadyExistsException`.
- The service generates the `UUID` of every new user.

### Example

```bash
curl -i -X POST http://localhost:9000/users \
     -H "Content-Type: application/json" \
     -d '{"name": "Ada", "email": "ada@example.com"}'
```

## How to run

```bash
./mvnw spring-boot:run
```

## Tests

```bash
./mvnw test
```

| Test class | Type | What it checks |
|---|---|---|
| `HealthControllerTest` | Integration (`@SpringBootTest` + `@AutoConfigureMockMvc`) | `GET /health` returns `status = "OK"`. |
| `UserControllerTest` | Integration (`@SpringBootTest` + `@AutoConfigureMockMvc`) | End-to-end flow through controller, service and repository: creation, listing, filtering, `404`, `400` and `409` responses. |
| `UserServiceImplTest` | Unit (Mockito) | The repository is mocked with `@Mock` / `@InjectMocks`: an existing email throws `EmailAlreadyExistsException` and `save()` is never called; a new email saves the user with a generated id. |
| `InMemoryUserRepositoryTest` | Unit | Every repository method, including case-insensitive searches and the immutability of the returned list. |
| `UserTest` | Unit | The `User` record rejects null or blank emails. |

The service tests were written following **TDD**: first the test for the unique email rule, then the code that makes it pass.

## Code coverage with JaCoCo

The project includes the **JaCoCo** Maven plugin (`jacoco-maven-plugin` 0.8.16) in `pom.xml`.

### What is it for?

JaCoCo (Java Code Coverage) measures **which parts of the code are executed while the tests run**. It reports coverage for classes, methods, lines and branches (each path of an `if`, `switch` or `?:`), which makes it easy to:

- Spot code that no test exercises, such as untested error paths.
- Check that the business rules, especially the conditional branches, are covered.
- Decide where it is worth adding extra tests after a refactoring.

Bear in mind that high coverage shows that code has been *executed*, not that it has been *verified*: the quality of the assertions still matters.

### How it is configured

| Execution | Goal | What it does |
|---|---|---|
| `prepare-agent` | `prepare-agent` | Attaches the JaCoCo agent to the JVM that runs the tests, so it can record which instructions are executed. |
| `report` | `report` (`test` phase) | Generates the coverage report as soon as the tests have finished. |

### Generating the report

```bash
./mvnw test
```

Then open the HTML report in a browser:

```
target/site/jacoco/index.html
```

The report also includes `jacoco.xml` and `jacoco.csv` in the same folder, which CI tools or services such as SonarQube can use.
