# TODO REST API (Spring Boot)

## Tech stack

- Spring Boot, Spring WebMVC
- Spring Data JPA
- H2 Database
- Bean Validation
- SpringDoc OpenAPI (Swagger UI)
- Lombok
- Maven
- Docker / docker-compose

## Run without Docker

### Requirements

- JDK 25+

### Commands

```bash
./mvnw test
./mvnw spring-boot:run
```

The application will be available at `http://localhost:8080`.

### Swagger UI

- `http://localhost:8080/swagger-ui.html`

### H2 Console

- `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:tasks`
- user: `sa`
- password: empty

## Run with Docker

```bash
docker compose up --build
```

In Docker, a file-based H2 database (`/data/tasksdb`) is used with a volume so data persists between container restarts.

## API

Base path: `/api/tasks`

### POST `/api/tasks` — create a task

Request body:

```json
{
  "title": "Learn Spring",
  "description": "Boot 4",
  "status": "NEW"
}
```

Response: `201 Created`, `Location: /api/tasks/{id}` header, `TaskResponse` body.

### GET `/api/tasks` — get all tasks

Response: `200 OK`, an array of `TaskResponse`.

### GET `/api/tasks/{id}` — get a task by id

Response: `200 OK` or `404 Not Found`.

### PUT `/api/tasks/{id}` — update a task

Request body:

```json
{
  "title": "New title",
  "description": null,
  "status": "IN_PROGRESS"
}
```

Response: `200 OK` or `404 Not Found`.

### DELETE `/api/tasks/{id}` — delete a task

Response: `204 No Content` or `404 Not Found`.

## Model

`Task`:

- `id` (Long)
- `title` (mandatory, not blank)
- `description` (optional)
- `status` (NEW, IN_PROGRESS, DONE)
- `createdAt` (set automatically on persist)

