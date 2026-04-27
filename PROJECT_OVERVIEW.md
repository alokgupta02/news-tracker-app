# NewsTracker Service — Project Overview

## What Is It?

NewsTracker Service is a production-structured Spring Boot REST microservice built for newsrooms. It manages the full lifecycle of news articles — from a reporter drafting a story, attaching media files, submitting it for editorial review, through to final publishing or rejection.

The service exposes a clean JSON API consumed by front-end dashboards or third-party integrations. Every piece of data entering the system goes through layered validation and sanitization before it is persisted.

---

## Core Concepts

| Concept | Description |
|---|---|
| **Reporter** | A journalist/writer who owns and submits articles |
| **Article** | A news story with a title, body, category, and a status that moves through a defined workflow |
| **MediaFile** | An image, document, or video attached to an article |
| **Dashboard** | Aggregated analytics on article counts and reporter performance |

---

## Feature Overview

### 1. Reporter Management
- Create, read, update, and delete reporters
- Each reporter has: name, email (unique), phone, designation, and department
- Email uniqueness is enforced at the service layer; a `409 Conflict` is returned on duplicate
- All string fields are sanitized (trimmed, collapsed whitespace) before persistence
- Paginated listing with configurable page size and sort order

### 2. Article Lifecycle Management
- Articles are always created in **DRAFT** status — no shortcutting the workflow
- Full CRUD with business-rule guards:
  - **Edit** only allowed on DRAFT or REJECTED articles
  - **Delete** only allowed on DRAFT articles
  - **Submit** only allowed from DRAFT
- Filter articles by reporter or by status
- Paginated listing

### 3. Article Status Workflow

```
DRAFT ──► SUBMITTED ──► UNDER_REVIEW ──► PUBLISHED
  ▲                           │
  └──────── REJECTED ◄────────┘
```

| Transition | Trigger |
|---|---|
| DRAFT → SUBMITTED | Reporter submits via `PATCH /articles/{id}/submit` |
| SUBMITTED → UNDER_REVIEW | Editor picks up the article |
| UNDER_REVIEW → PUBLISHED | Editor approves |
| UNDER_REVIEW → REJECTED | Editor rejects |
| REJECTED → DRAFT | Reporter revises and resubmits |

Any invalid transition (e.g. jumping DRAFT → PUBLISHED) returns `400 Bad Request` with a descriptive message.

### 4. Media File Uploads
- Multiple files can be attached to a single article
- Files are stored on disk at `uploads/articles/{articleId}/{UUID}_{originalName}`
- UUID prefix on filenames prevents collisions
- Deleting a MediaFile record also deletes the physical file from disk
- Cascade delete: all files removed when the parent article is deleted

**Allowed types and size limits:**

| File Type | MIME Type | Max Size |
|---|---|---|
| JPEG | `image/jpeg` | 5 MB |
| PNG | `image/png` | 5 MB |
| PDF | `application/pdf` | 5 MB |
| DOCX | `application/vnd.openxmlformats-officedocument.wordprocessingml.document` | 5 MB |
| MP4 | `video/mp4` | 100 MB |

Any file that fails these checks is rejected with `400 Bad Request` before any I/O is attempted.

### 5. Admin Dashboard
- **Summary**: total article counts broken down by status, plus total reporter count
- **Reporter Performance**: per-reporter breakdown (total, draft, submitted, under review, published, rejected counts)
- **Date-filtered Performance**: same metrics scoped to articles created on or after a given date (`?date=YYYY-MM-DD`)

---

## Input Validation

Validation runs at two levels: the HTTP boundary and the service layer.

### HTTP Layer — Bean Validation (`jakarta.validation`)

**Reporter fields:**

| Field | Rules |
|---|---|
| `name` | Required, max 100 characters |
| `email` | Required, valid email format, max 150 characters |
| `phone` | Required, max 20 characters |
| `designation` | Required, max 100 characters |
| `dept_name` | Required, max 100 characters |

**Article fields:**

| Field | Rules |
|---|---|
| `reporter_id` | Required on create |
| `title` | Required, max 255 characters |
| `content` | Required, max 5000 characters |
| `source_url` | Optional, max 500 characters |
| `category` | Required, must be a valid `Category` enum value |

**Article status update:**

| Field | Rules |
|---|---|
| `status` | Required, must be a valid `ArticleStatus` enum value |

Validation failures return `400 Bad Request` with a structured field-error list:
```json
{
  "status": 400,
  "error": "Validation failed",
  "fieldErrors": [
    { "field": "email", "message": "must be a well-formed email address" }
  ]
}
```

### Service Layer — Business Validation
- Reporter referenced in an article must exist (throws `404 Not Found` if not)
- Reporter email must be unique across all records (throws `409 Conflict` if duplicate)
- Article status transitions are validated against the allowed graph (throws `400 Bad Request` if invalid)
- Edits and deletes are blocked on articles that are past the DRAFT/REJECTED state

### File Upload Validation (before any disk I/O)
- MIME type must be one of the five allowed types
- File size must not exceed the per-type limit
- Both checks are performed in `FileStorageUtil` before the file is written

---

## Input Sanitization

All user-supplied strings pass through `SanitizerUtil.sanitizeString()` in every create and update operation:

1. **Null / blank guard** — returns `null` if the input is null or blank
2. **Trim** — strips leading and trailing whitespace
3. **Whitespace collapse** — replaces any run of internal spaces with a single space

This happens in both `ArticleServiceImpl` and `ReporterServiceImpl` before the entity is built and saved. Sanitized values are what ends up in the database — raw user strings are never persisted.

---

## API Endpoints Summary

### Reporters — `/api/v1/reporters`
| Method | Path | Description |
|---|---|---|
| GET | `/` | List all reporters (paginated) |
| GET | `/{id}` | Get reporter by ID |
| POST | `/` | Create reporter |
| PUT | `/{id}` | Update reporter |
| DELETE | `/{id}` | Delete reporter |

### Articles — `/api/v1/articles`
| Method | Path | Description |
|---|---|---|
| GET | `/` | List all articles (paginated) |
| GET | `/{id}` | Get article by ID |
| POST | `/` | Create article (starts in DRAFT) |
| PUT | `/{id}` | Update article (DRAFT or REJECTED only) |
| DELETE | `/{id}` | Delete article (DRAFT only) |
| PATCH | `/{id}/submit` | Submit article for review |
| PATCH | `/{id}/status` | Admin status update |
| GET | `/reporter/{reporterId}` | Articles by reporter (paginated) |
| GET | `/status/{status}` | Articles by status (paginated) |

### Media — `/api/v1/media`
| Method | Path | Description |
|---|---|---|
| POST | `/articles/{articleId}` | Upload files to an article |
| GET | `/articles/{articleId}` | List files for an article |
| GET | `/{id}` | Get file metadata by ID |
| DELETE | `/{id}` | Delete file (disk + DB) |

### Dashboard — `/api/v1/dashboard`
| Method | Path | Description |
|---|---|---|
| GET | `/summary` | Overall article and reporter counts |
| GET | `/reporter-performance` | Per-reporter article breakdown |
| GET | `/reporter-performance?date=YYYY-MM-DD` | Same, filtered from a date |

---

## Consistent Response Format

Every successful response is wrapped in `ApiResponse<T>`:
```json
{
  "success": true,
  "message": "Article created successfully",
  "data": { ... },
  "timestamp": 1714210800000,
  "path": "/api/v1/articles"
}
```

Every error response uses `ErrorResponse`:
```json
{
  "status": 404,
  "error": "Article not found with id: 42",
  "path": "/api/v1/articles/42",
  "timestamp": 1714210800000
}
```

---

## Error Handling

All exceptions are caught by `GlobalExceptionHandler` and mapped to consistent HTTP responses:

| Scenario | HTTP Status |
|---|---|
| Entity not found | 404 Not Found |
| Duplicate email | 409 Conflict |
| Invalid file type or size | 400 Bad Request |
| Invalid status transition | 400 Bad Request |
| Bean validation failure | 400 Bad Request |
| Malformed JSON | 400 Bad Request |
| Wrong HTTP method | 405 Method Not Allowed |
| No matching endpoint | 404 Not Found |
| Unexpected error | 500 Internal Server Error (logged) |

---

## Audit Trail

Every entity (Reporter, Article, MediaFile) extends `BaseEntity` which automatically records:
- `created_at` — set on insert, never updated
- `updated_at` — refreshed on every update

Managed by Spring Data Auditing — no manual timestamp handling anywhere in the code.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.3 |
| Language | Java 17 |
| Database | H2 (in-memory, dev) |
| ORM | Spring Data JPA + Auditing |
| Validation | Jakarta Bean Validation |
| Boilerplate | Lombok |
| Build | Maven |
| Security | Spring Security (open in dev — harden before prod) |
| API Docs | SpringDoc OpenAPI / Swagger UI |
| Containerisation | Docker multi-stage + docker-compose |

---

## Security Notes

The current configuration permits all endpoints without authentication (intended for local development). Before production:
- Restrict CORS origins from `*` to known domains
- Replace `permitAll()` with role-based rules (`REPORTER`, `EDITOR`, `ADMIN`)
- Add JWT or OAuth2 authentication
- Restrict H2 console to dev profile only
