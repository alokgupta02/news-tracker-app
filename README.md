# NewsTracker Service

A production-quality Spring Boot CRUD microservice for tracking news submissions by reporters, with multimedia file upload, status workflow, and an admin dashboard API.

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.3 |
| Language | Java 17 |
| Database | H2 (in-memory) |
| ORM | Spring Data JPA + Auditing |
| Boilerplate | Lombok |
| Validation | Spring Boot Validation |
| Build | Maven |
| Security | Spring Security (all endpoints open in dev) |
| API Docs | SpringDoc OpenAPI / Swagger UI |
| Containerisation | Docker (multi-stage) + docker-compose |

## Prerequisites

- Java 17+
- Maven 3.8+

## Run

```bash
mvn spring-boot:run
```

With dev profile explicitly:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## URLs

| Resource | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| H2 Console | http://localhost:8080/h2-console (user: `sa`, password: blank) |
| Health | http://localhost:8080/actuator/health |
| Info | http://localhost:8080/actuator/info |

## Docker

```bash
docker compose up --build
```

## Entities & Fields

### Reporter
`id`, `name`, `email`, `phone`, `designation`, `deptName`, `createdAt`, `updatedAt`

### Article
`id`, `title`, `content`, `sourceUrl`, `category` (enum), `status` (enum), `reporter` (FK), `mediaFiles` (list), `createdAt`, `updatedAt`

### MediaFile
`id`, `fileName`, `fileType` (enum), `fileSize`, `storagePath`, `article` (FK), `createdAt`, `updatedAt`

### Enums
- **Category:** POLITICS, BUSINESS, TECHNOLOGY, SCIENCE, HEALTH, SPORTS, ENTERTAINMENT, WORLD, ENVIRONMENT, CRIME, EDUCATION, LIFESTYLE
- **ArticleStatus:** DRAFT → SUBMITTED → UNDER_REVIEW → PUBLISHED / REJECTED
- **FileType:** JPEG, PNG, PDF, DOCX, MP4

## File Upload Rules
- JPEG, PNG, PDF, DOCX: max **5 MB** each
- MP4: max **100 MB**
- Multiple files per article supported
- Stored at `uploads/articles/{articleId}/`

## API Endpoints

### Reporter `/api/v1/reporters`
```bash
GET    /api/v1/reporters?page=0&size=10&sort=id,asc
GET    /api/v1/reporters/{id}
POST   /api/v1/reporters
PUT    /api/v1/reporters/{id}
DELETE /api/v1/reporters/{id}
```

### Article `/api/v1/articles`
```bash
GET    /api/v1/articles?page=0&size=10
GET    /api/v1/articles/{id}
POST   /api/v1/articles
PUT    /api/v1/articles/{id}
DELETE /api/v1/articles/{id}
PATCH  /api/v1/articles/{id}/submit
PATCH  /api/v1/articles/{id}/status
GET    /api/v1/articles/reporter/{reporterId}
GET    /api/v1/articles/status/{status}
```

### Media `/api/v1/media`
```bash
POST   /api/v1/media/articles/{articleId}   (multipart/form-data, field: files)
GET    /api/v1/media/articles/{articleId}
GET    /api/v1/media/{id}
DELETE /api/v1/media/{id}
```

### Dashboard `/api/v1/dashboard`
```bash
GET    /api/v1/dashboard/summary
GET    /api/v1/dashboard/reporter-performance
GET    /api/v1/dashboard/reporter-performance?date=2024-02-01
```

## Sample curl Commands

```bash
# Health check
curl http://localhost:8080/actuator/health

# Create reporter
curl -X POST http://localhost:8080/api/v1/reporters \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane Doe","email":"jane@newsroom.com","phone":"555-0199","designation":"Reporter","dept_name":"World Desk"}'

# Create article (DRAFT)
curl -X POST http://localhost:8080/api/v1/articles \
  -H "Content-Type: application/json" \
  -d '{"reporter_id":1,"title":"Breaking News","content":"Story content here...","category":"POLITICS"}'

# Submit article
curl -X PATCH http://localhost:8080/api/v1/articles/1/submit

# Upload files
curl -X POST http://localhost:8080/api/v1/media/articles/1 \
  -F "files=@/path/to/document.pdf"

# Dashboard summary
curl http://localhost:8080/api/v1/dashboard/summary

# Reporter performance by date
curl "http://localhost:8080/api/v1/dashboard/reporter-performance?date=2024-02-01"
```

## Security

All endpoints are open in dev. See `SecurityConfig.java` to add role-based access before production.

## Postman

Import `postman/NewsTracker-collection.json` into Postman. Set `baseUrl = http://localhost:8080`.

## Logs

Rolling log at `logs/news-tracker-service.log` (max 10 MB per file, 30-day history, 500 MB total cap).
