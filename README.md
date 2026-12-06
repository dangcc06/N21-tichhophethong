# Portal Integration Service

Spring Boot Portal backend that aggregates student and tuition data from the
Academic API and Finance API. The Portal calls the services over HTTP and does
not access their databases directly.

## Run the full system with Docker Compose

Requirements: Docker Desktop (Windows/macOS) or Docker Engine with Docker
Compose, and Java 21 for local Maven commands. Copy `.env.example` to `.env`
when you want to override the local demo defaults, then start from this folder:

```sh
docker compose up --build -d
```

Compose builds the three Java 21 images, starts MongoDB and PostgreSQL, waits
for dependency healthchecks, and connects the services on a private Docker
network. Database volumes preserve data across container restarts. Academic
seeds `SV001`–`SV003` in MongoDB; Finance inserts matching tuition records only
when each student has no record yet.

| Student | Name | Tuition | Paid | Outstanding | Status |
| --- | --- | ---: | ---: | ---: | --- |
| SV001 | Nguyen Van A | 15,000,000 VND | 10,000,000 VND | 5,000,000 VND | PARTIAL |
| SV002 | Tran Van B | 18,000,000 VND | 18,000,000 VND | 0 VND | PAID |
| SV003 | Le Van C | 20,000,000 VND | 0 VND | 20,000,000 VND | UNPAID |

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

The `.env.example` documents supported Compose settings. Compose defaults and
the sample password are for local demonstration only; use managed secrets and
non-demo credentials for any shared or production deployment. PostgreSQL and
MongoDB ports are not published to the host.

| Variable | Default | Purpose |
| --- | --- | --- |
| `POSTGRES_DB` | `finance` | Finance database name |
| `POSTGRES_USER` | `finance` | Local demo database user |
| `POSTGRES_PASSWORD` | `change-me` in `.env.example` | Local demo password; replace outside local development |
| `FINANCE_CURRENCY` | `VND` | Tuition response currency |
| `FINANCE_SEED_ENABLED` | `true` | Insert missing demo tuition rows |
| `PORTAL_HOST_PORT` | `8080` | Host port for Portal |
| `ACADEMIC_HOST_PORT` | `8081` | Host port for Academic |
| `FINANCE_HOST_PORT` | `8082` | Host port for Finance |
| `PORTAL_CONNECT_TIMEOUT` | `2s` | Portal upstream connection timeout |
| `PORTAL_READ_TIMEOUT` | `3s` | Portal upstream response timeout |

## API documentation

When the stack is running, open Swagger UI:

* Portal: `http://localhost:8080/swagger-ui/index.html`
* Academic: `http://localhost:8081/swagger-ui/index.html`
* Finance: `http://localhost:8082/swagger-ui/index.html`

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

```mermaid
flowchart TB
    subgraph Docker network
        P[Portal :8080]
        A[Academic :8081]
        F[Finance :8082]
        M[(MongoDB)]
        D[(PostgreSQL)]
        P --> A
        P --> F
        A --> M
        F --> D
    end
    Browser -->|8080| P
    Browser -->|8081| A
    Browser -->|8082| F
```

## Troubleshooting

* Run `docker compose ps` and `docker compose logs <service>` to diagnose health.
* Run `docker compose up --build -d` after source or Dockerfile changes.
* Use `docker compose restart` to test restart behavior; database volumes are preserved.
* Use `docker compose down -v` only when demo data should be reset intentionally.
* If a port is already in use, change the corresponding `*_HOST_PORT` in `.env`.
* Finance validates the migrated schema at startup; inspect `docker compose logs finance-service`
  if Flyway reports a database migration or validation error.

## Run

The Maven Wrapper supplies Maven. Build and test each service independently:

```powershell
.\mvnw.cmd -B verify
.\mvnw.cmd -B -f academic-service\pom.xml verify
.\mvnw.cmd -B -f finance-service\pom.xml verify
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
  `{"studentId":"SV001","fullName":"Nguyen Van A","email":"an@example.edu","major":"Information Systems"}`.
* `GET /api/finance/tuition/{studentId}` returns
  `{"studentId":"SV001","outstandingAmount":5000000,"currency":"VND","status":"PARTIAL"}`.

Both responses must use the shown camelCase JSON fields. Adjust the upstream
paths in `PortalService` if the Academic or Finance service uses different
routes.

## Portal endpoints

| Method and endpoint | Result |
| --- | --- |
| `GET /api/portal/student-summary/{studentId}` | Calls both upstream APIs and returns combined JSON |
| `GET /api/portal/health` | Returns Portal liveness: `{"status":"UP"}` |
| `GET /actuator/health` | Spring Boot health endpoint, including upstream service database health where applicable |

Academic and Finance APIs:

| Method and endpoint | Result |
| --- | --- |
| `GET /api/academic/students/{studentId}` | Student DTO; `400` invalid ID, `404` missing student |
| `GET /api/finance/tuition/{studentId}` | Tuition DTO; `400` invalid ID, `404` missing tuition |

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
    "fullName": "Nguyen Van A",
    "email": "an@example.edu",
    "major": "Information Systems"
  },
  "tuition": {
    "studentId": "SV001",
    "outstandingAmount": 5000000,
    "currency": "VND",
    "status": "PARTIAL"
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

Finance stores tuition amounts in `NUMERIC(19,2)`. Flyway creates the schema
and migrates the former `PARTIALLY_PAID` status to the API's canonical `PARTIAL`
value; Hibernate runs in `validate` mode. The service rejects negative amounts
and overpayment at the domain/database boundary. This project exposes read-only
tuition APIs; there is no payment-writing endpoint.

Each service logs the `X-Correlation-ID` in its console pattern and returns
the same header. If the caller does not provide a valid ID, Portal creates
one and forwards it to Academic and Finance. For example:

```powershell
curl.exe -H "X-Correlation-ID: demo-123" http://localhost:8080/api/portal/student-summary/SV001
docker compose logs portal academic-service finance-service | Select-String "demo-123"
```

Continuous integration runs Maven verification for all services, builds and
starts the Compose stack with isolated databases, checks health and integrated
API data, then removes only that CI stack and its volumes.

This demonstration has no authentication, authorization, CORS allowlist, or
rate limiter because no browser frontend or public deployment is part of the
current scope. Do not expose these API ports publicly without adding the
security controls required by the deployment.

## Student portal interface

Open http://localhost:8080/ after starting the stack with
`docker compose up --build -d`. The Portal serves the interface and its API
from the same origin. No separate frontend server or CORS configuration is needed.

The interface follows the supplied navy two-column concept. Submit a student ID
or choose SV001, SV002, or SV003 to retrieve live data from
`GET /api/portal/student-summary/{studentId}`. SV999 demonstrates the missing
record state. Recent successful lookups remain in memory for the current page.

The response panel displays the actual student and tuition JSON, response time
for the complete Portal request, and the returned X-Correlation-ID. The interface
handles invalid input, missing records, upstream errors, timeouts, and connection
failures. A new lookup cancels the previous one.

Only values exposed by the existing API are displayed. Total tuition, paid
amount, semester, percentage paid, and per-service timings are unavailable in
the current Portal response.

Static assets are under `src/main/resources/static/`. The stylesheet is bundled
and requires no frontend build during Maven or Docker builds. Google Fonts is
optional, with system font fallbacks.
