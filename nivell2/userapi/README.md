# Level 2 - User management in memory

Extension of the Level 1 application with a `/users` resource that lets you create, list, search and retrieve users. Data is kept in an in-memory list inside the controller, so it is lost whenever the application restarts.

## Objectives

- Handle path variables (`@PathVariable`), query parameters (`@RequestParam`) and request bodies (`@RequestBody`).
- Model a `User` entity with a `UUID` identifier generated on creation.
- Return `404 Not Found` through a custom exception annotated with `@ResponseStatus`.
- Hide stack traces from error responses.
- Test the endpoints with `@WebMvcTest` and `MockMvc`.

## Project structure

```
src/main/java/cat/itacademy/s04/t01/userapi
├── UserapiApplication.java
├── controllers
│   ├── HealthController.java         # GET /health
│   └── UserController.java           # /users endpoints + in-memory list
├── exceptions
│   └── UserNotFoundException.java    # Mapped to 404 Not Found
├── models
│   └── User.java                     # id (UUID), name, email
└── records
    └── HealthResponse.java
```

## Endpoints

| Method | Path | Description | Response |
|---|---|---|---|
| `GET` | `/health` | Health check | `200 OK` - `{"status": "OK"}` |
| `GET` | `/users` | Lists every user | `200 OK` - JSON array |
| `GET` | `/users?name=jo` | Lists users whose name contains the text (case-insensitive) | `200 OK` - JSON array |
| `GET` | `/users/{id}` | Returns the user with that id | `200 OK` or `404 Not Found` |
| `POST` | `/users` | Creates a user and assigns it a new `UUID` | `200 OK` - created user |

### Example

```bash
curl -X POST http://localhost:9000/users \
     -H "Content-Type: application/json" \
     -d '{"name": "Ada", "email": "ada@example.com"}'
```

## Configuration

`application.properties` sets port **9000** and `spring.web.error.include-stacktrace=never`, so error responses never expose internal details.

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
| `UserapiApplicationTests` | `@SpringBootTest` | The Spring context loads correctly. |
| `HealthControllerTest` | `@WebMvcTest` | `GET /health` returns `status = "OK"`. |
| `UserControllerTest` | `@WebMvcTest` | Empty list at start-up, user creation with id, retrieval by id, `404` for unknown ids and filtering by name. |

`UserControllerTest` uses `@DirtiesContext` so that each test starts with a fresh controller and an empty list.
