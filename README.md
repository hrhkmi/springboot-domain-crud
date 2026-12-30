# Domain Management API (Spring Boot CRUD)

A clean mini **Spring Boot REST CRUD** application for managing domain records, built with a layered architecture (`Controller -> Service -> Repository -> Entity`), Bean Validation, centralized JSON error handling, H2 in-memory database, automated integration tests, GitHub Actions CI, and a lightweight built-in web UI.

## Tech Stack
- **Java 17+** (tested on Java 24; CI runs on JDK 17)
- **Spring Boot 4.0.11** (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **H2 Database** (in-memory, zero external setup required)
- **Maven Wrapper** (`mvnw` / `mvnw.cmd`) & **GitHub Actions CI** (`.github/workflows/ci.yml`)
- **Vanilla HTML / CSS / JS** demo dashboard served directly from `static/index.html`

## Project Structure
```text
.github/workflows/ci.yml             # Automated Maven test workflow (JDK 17)
src/main/java/com/hairi/domaincrud/
├── DomainCrudApplication.java       # Application entry point
├── config/
│   └── DataSeeder.java              # Seeds 3 sample domains on startup
├── controller/
│   └── DomainController.java        # REST endpoints (/api/domains)
├── service/
│   └── DomainService.java           # Business logic & duplicate checks
├── repository/
│   └── DomainRepository.java        # Spring Data JPA repository + JPQL filter query
├── model/
│   ├── DomainRecord.java            # JPA entity mapped to `domains` table
│   └── DomainStatus.java            # ACTIVE | PENDING | EXPIRED enum
├── dto/
│   ├── DomainRequest.java           # Validated request payload (Java record)
│   └── DomainResponse.java          # Response DTO + entity mapper
└── exception/
    ├── DuplicateDomainException.java
    ├── ResourceNotFoundException.java
    └── GlobalExceptionHandler.java  # Clean 400 / 404 / 409 JSON error responses
```

## How to Run
No global Maven installation is required — use the included Maven Wrapper:

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
./mvnw spring-boot:run
```

Once started:
- **Web UI:** http://localhost:8080 *(includes live Total / Active / Pending / Expired KPI cards & filters)*
- **REST API:** http://localhost:8080/api/domains
- **H2 Console:** http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:domaindb`
  - Username: `sa` | Password: *(leave blank)*

## REST API Endpoints

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `GET` | `/api/domains` | List all domains (optional `?search=term` & `?status=ACTIVE\|PENDING\|EXPIRED`) | `200 OK` |
| `GET` | `/api/domains/{id}` | Get one domain by ID | `200 OK` |
| `POST` | `/api/domains` | Create a new domain (returns `Location: /api/domains/{id}` header) | `201 Created` |
| `PUT` | `/api/domains/{id}` | Update an existing domain | `200 OK` |
| `DELETE` | `/api/domains/{id}` | Delete a domain by ID | `204 No Content` |

### Sample `curl` Requests
```bash
# List all active domains matching "web"
curl "http://localhost:8080/api/domains?status=ACTIVE&search=web"

# Create a domain
curl -i -X POST http://localhost:8080/api/domains \
  -H "Content-Type: application/json" \
  -d '{
    "domainName": "example.my",
    "ownerName": "Hairi Hakimi",
    "ownerEmail": "hairihakimi006@gmail.com",
    "status": "ACTIVE",
    "expiryDate": "2027-12-31"
  }'

# Update a domain
curl -X PUT http://localhost:8080/api/domains/1 \
  -H "Content-Type: application/json" \
  -d '{
    "domainName": "web.plus",
    "ownerName": "Webplus Solutions",
    "ownerEmail": "admin@web.plus",
    "status": "PENDING",
    "expiryDate": "2028-01-31"
  }'

# Delete a domain
curl -X DELETE http://localhost:8080/api/domains/1
```

## Error Handling
- `400 Bad Request` — validation errors (`fieldErrors`), malformed JSON, invalid status enum, or invalid date/query parameter
- `404 Not Found` — domain ID does not exist
- `409 Conflict` — duplicate domain name

## Running Tests & CI
Every push and pull request to `main` automatically runs `./mvnw -B test` on JDK 17 via GitHub Actions.

```powershell
# Windows
.\mvnw.cmd test

# macOS / Linux
./mvnw test
```
