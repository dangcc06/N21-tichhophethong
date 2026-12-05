# Portal Integration Service

Spring Boot Portal backend that aggregates student and tuition data from the
Academic API and Finance API. The Portal calls the services over HTTP and does
not access their databases directly.

## Run the full system with Docker Compose

Requirements: Docker Desktop (Windows/macOS) or Docker Engine with Docker
Compose. From the repository root, optionally copy `.env.example` to `.env`,
then start all services with one command:

```sh
docker compose up --build -d
```

Compose builds the Academic, Finance, and Portal images, starts MongoDB and
PostgreSQL, waits for healthy dependencies, and connects the services on a
private Docker network. Database volumes preserve data across container
restarts. The included demo seed data creates student `SV001` in MongoDB and
an unpaid VND 2,500,000 tuition record in PostgreSQL.

Check service health and the integrated summary:

```sh
docker compose ps
curl http://localhost:8080/api/portal/health
curl http://localhost:8080/api/portal/student-summary/SV001
```

The individual services are available at `http://localhost:8081` (Academic)
and `http://localhost:8082` (Finance). Their health endpoints are
`/actuator/health`; the Portal health endpoint is `/api/portal/health`.
Unknown student IDs return `404`. If either upstream is stopped, the Portal
returns a gateway error (`502` or `504`) instead of a successful response.
Use `docker compose down` to stop the stack; omit `-v` to keep persistent data.
To reset the demo databases intentionally, run `docker compose down -v` and
then start the stack again.

The `.env.example` contains the supported Compose settings. Change the
PostgreSQL password before using the stack beyond local demonstrations.

## API documentation

When the stack is running, open Swagger UI:

* Portal: `http://localhost:8080/swagger-ui.html`
* Academic: `http://localhost:8081/swagger-ui.html`
* Finance: `http://localhost:8082/swagger-ui.html`

The OpenAPI JSON documents are available at `/v3/api-docs` on each service.

## Architecture

```mermaid
flowchart LR
    Client -->|HTTP| Portal
    Portal -->|REST| Academic
    Portal -->|REST| Finance
    Academic --> MongoDB
    Finance --> PostgreSQL
```

```mermaid
sequenceDiagram
    participant C as Client
    participant P as Portal
    participant A as Academic
    participant F as Finance
    C->>P: GET /student-summary/{id}
    P->>A: GET /students/{id}
    A-->>P: Student DTO
    P->>F: GET /tuition/{id}
    F-->>P: Tuition DTO
    P-->>C: Combined summary
```

## Troubleshooting

* Run `docker compose ps` and `docker compose logs <service>` to diagnose health.
* Run `docker compose up --build -d` after source or Dockerfile changes.
* Use `docker compose restart` to test restart behavior; database volumes are preserved.
* Use `docker compose down -v` only when demo data should be reset intentionally.

## Run

Local builds and runs require Java 25. The Maven Wrapper supplies Maven.

Start Academic API at `http://localhost:8081` and Finance API at
`http://localhost:8082`, then run:

```powershell
.\mvnw.cmd spring-boot:run
```

Configure other service addresses/timeouts with environment variables:

| Variable | Default | Description |
| --- | --- | --- |
| `ACADEMIC_API_BASE_URL` | `http://localhost:8081` | Academic API base URL |
| `FINANCE_API_BASE_URL` | `http://localhost:8082` | Finance API base URL |
| `PORTAL_CONNECT_TIMEOUT` | `2s` | Upstream connection timeout |
| `PORTAL_READ_TIMEOUT` | `3s` | Upstream response timeout |

The configured upstream endpoint contracts are:

* `GET /api/academic/students/{studentId}` returns
  `{"studentId":"SV001","fullName":"Nguyen An","email":"an@example.edu","major":"Information Systems"}`.
* `GET /api/finance/tuition/{studentId}` returns
  `{"studentId":"SV001","outstandingAmount":2500000,"currency":"VND","status":"UNPAID"}`.

Both responses must use the shown camelCase JSON fields. Adjust the upstream
paths in `PortalService` if the Academic or Finance service uses different
routes.

## Portal endpoints

| Method and endpoint | Result |
| --- | --- |
| `GET /api/portal/student-summary/{studentId}` | Calls both upstream APIs and returns combined JSON |
| `GET /api/portal/health` | Returns Portal liveness: `{"status":"UP"}` |

Student IDs must be 1-20 ASCII letters, digits, underscores, or hyphens.

## Integration concepts

```mermaid
flowchart LR
    Client --> Portal
    Portal -->|REST: student profile| Academic
    Portal -->|REST: tuition summary| Finance
    Academic --> MongoDB
    Finance --> PostgreSQL
```

* **Application Interface Integration** connects independently owned
  applications through a documented contract instead of sharing their internal
  implementation.
* A **REST API** exposes resources at **endpoints** (an HTTP method plus a URL).
  `GET` reads a resource; `POST` creates/submits one; `PUT` replaces one; and
  `DELETE` removes one. This Portal uses `GET` for read-only aggregation.
* A **request** contains the HTTP method, endpoint, path value (`studentId`),
  headers, and optionally a body. The Portal sends two upstream `GET` requests.
  A **response** contains an HTTP status and a JSON representation of the
  requested data or an error.
* **JSON** is the text format used for the Academic/Finance data and the Portal
  summary. Field names form part of the API contract.
* Common **HTTP status codes** here are `200 OK` (success), `400 Bad Request`
  (invalid input), `404 Not Found` (no matching record), `502 Bad Gateway`
  (upstream failure), and `504 Gateway Timeout` (upstream timeout).

Success response (`200 OK`):

```json
{
  "student": {
    "studentId": "SV001",
    "fullName": "Nguyen An",
    "email": "an@example.edu",
    "major": "Information Systems"
  },
  "tuition": {
    "studentId": "SV001",
    "outstandingAmount": 2500000,
    "currency": "VND",
    "status": "UNPAID"
  }
}
```

Errors use JSON with `timestamp`, `status`, `code`, `message`, and `path`:

| Situation | HTTP status | Error code |
| --- | --- | --- |
| Invalid student ID | `400 Bad Request` | `INVALID_STUDENT_ID` |
| Student/tuition record not found upstream | `404 Not Found` | `STUDENT_NOT_FOUND` |
| Upstream connection/read timeout | `504 Gateway Timeout` | `UPSTREAM_TIMEOUT` |
| Upstream unavailable, non-404 error, or empty response | `502 Bad Gateway` | `UPSTREAM_ERROR` |

## Request flow

```text
Client/Portal UI
      | GET /api/portal/student-summary/SV001
      v
Portal Service --GET /api/academic/students/SV001--> Academic API
      |
      +----------GET /api/finance/tuition/SV001-----> Finance API
      |
      +---------- combine JSON ---------------------> Client/Portal UI
```

This is Application Interface Integration: each service owns its data and
publishes an API contract. Direct database integration would couple Portal to
the services' schemas and credentials. Portal/display integration concerns
presenting the combined result in a user interface; this project implements the
backend aggregation API for that Portal.

## Postman checks

Use `GET http://localhost:8080/api/portal/student-summary/SV001` to demonstrate
success. Change the ID to a valid but unknown value to demonstrate `404`; use
`bad.id` to demonstrate `400`. Stop either upstream service or delay its
response beyond the configured read timeout to demonstrate `502` or `504`.
`GET http://localhost:8080/api/portal/health` demonstrates Portal liveness.
