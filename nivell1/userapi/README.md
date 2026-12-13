# Level 1 - First Spring Boot application

Creation of a Spring Boot project from scratch with a single health-check endpoint, used to confirm that the application is up and running.

## Objectives

- Generate a Spring Boot project (Spring Initializr) with Maven.
- Understand the role of `@SpringBootApplication` and component scanning.
- Expose a first REST endpoint with `@RestController` and `@GetMapping`.
- Return JSON automatically by using a Java `record` as the response body.
- Test the controller with `@WebMvcTest` and `MockMvc`.

## Project structure

```
src/main/java/cat/itacademy/s04/t01/userapi
├── UserapiApplication.java      # Entry point
├── controllers
│   └── HealthController.java    # GET /health
└── records
    └── HealthResponse.java      # Response body: { "status": "OK" }
```

## Endpoints

| Method | Path | Response |
|---|---|---|
| `GET` | `/health` | `200 OK` - `{"status": "OK"}` |

## Configuration

`application.properties` sets the application name and changes the server port to **9000**.

## How to run

```bash
./mvnw spring-boot:run
curl http://localhost:9000/health
```

A screenshot of the endpoint working can be found in [`screenshot/screenshot.png`](screenshot/screenshot.png).

## Tests

```bash
./mvnw test
```

| Test class | Type | What it checks |
|---|---|---|
| `UserapiApplicationTests` | `@SpringBootTest` | The Spring context loads correctly. |
| `HealthControllerTest` | `@WebMvcTest` | `GET /health` returns `200 OK` with `status = "OK"`. |
