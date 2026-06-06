# 📚 Online Course Catalog API — Project #30

> Java Spring Boot · UACS Project Assignments 2026 · Difficulty: NORMAL

---

## Quick Start

```bash
# Clone / enter project
cd course-catalog-api

# Run (H2 in-memory — no DB setup needed)
./mvnw spring-boot:run

# Run tests
./mvnw test

# H2 Console (browser)
open http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:coursecatalog  |  User: sa  |  Password: (blank)
```

---

## Business Invariant ⚠️

> **Lesson `order` within a course must be sequential starting at 1 — no gaps, no duplicates.**

Violating this returns `409 Conflict`.

---

## Endpoints (12 total — exceeds the ≥10 requirement)

### Instructors
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/instructors` | Register instructor |
| `GET` | `/instructors` | List all instructors |
| `GET` | `/instructors/{id}` | Get instructor + their courses |
| `PUT` | `/instructors/{id}` | Update instructor |
| `DELETE` | `/instructors/{id}` | Remove instructor |

### Courses
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/courses` | Create a course |
| `GET` | `/courses` | Search (category, instructorId, language, level) |
| `GET` | `/courses/{id}` | Get course with ordered lessons |
| `PUT` | `/courses/{id}` | Update course |
| `DELETE` | `/courses/{id}` | Delete course |
| `POST` | `/courses/{id}/lessons` | Add lesson (order = max+1, or 409) |
| `GET` | `/courses/{id}/lessons` | List ordered lessons |

### Lessons
| Method | Endpoint | Description |
|--------|----------|-------------|
| `PUT` | `/lessons/{id}` | Edit lesson content |
| `PATCH` | `/lessons/{id}/reorder` | Move lesson within course |
| `DELETE` | `/lessons/{id}` | Soft-delete (closes gap) |

### Reports
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/reports/lesson-count-by-course` | Active lesson count per course |

---

## Demo Walkthrough (what the professor tests)

```bash
BASE=http://localhost:8080

# 1. Register instructor
curl -s -X POST $BASE/instructors \
  -H "Content-Type: application/json" \
  -d '{"name":"Ada Lovelace","email":"ada@uacs.edu","bio":"Pioneer"}' | jq .

# 2. Create course  (use instructorId from step 1, e.g. 1)
curl -s -X POST $BASE/courses \
  -H "Content-Type: application/json" \
  -d '{"title":"Spring Boot","category":"Backend","language":"English","level":"INTERMEDIATE","instructorId":1}' | jq .

# 3. Add lessons 1, 2, 3
for i in 1 2 3; do
  curl -s -X POST $BASE/courses/1/lessons \
    -H "Content-Type: application/json" \
    -d "{\"title\":\"Lesson $i\",\"durationMinutes\":15,\"contentUrl\":\"https://example.com/$i.mp4\",\"order\":$i}" | jq .lesson_order
done

# 4. Try to POST order=5 — MUST return 409
curl -s -o /dev/null -w "%{http_code}" -X POST $BASE/courses/1/lessons \
  -H "Content-Type: application/json" \
  -d '{"title":"Skip","durationMinutes":10,"contentUrl":"https://example.com/5.mp4","order":5}'
# Expected: 409

# 5. Reorder lesson 1 → position 3
curl -s -X PATCH $BASE/lessons/1/reorder \
  -H "Content-Type: application/json" \
  -d '{"newOrder":3}' | jq .

# 6. Report
curl -s $BASE/reports/lesson-count-by-course | jq .
```

---

## Sample Request Bodies

### POST /instructors
```json
{ "name": "Ada Lovelace", "email": "ada@uacs.edu", "bio": "Pioneer of computing" }
```

### POST /courses
```json
{
  "title": "Spring Boot Mastery",
  "description": "Learn Spring Boot from scratch",
  "category": "Backend",
  "language": "English",
  "level": "INTERMEDIATE",
  "instructorId": 1
}
```

### POST /courses/{id}/lessons
```json
{
  "title": "Working with JPA repositories",
  "durationMinutes": 18,
  "contentUrl": "https://example.com/videos/jpa-repositories.mp4",
  "order": 3
}
```

### PATCH /lessons/{id}/reorder
```json
{ "newOrder": 2 }
```

---

## Architecture

```
src/main/java/com/uacs/coursecatalog/
├── CourseCatalogApplication.java     # Entry point
├── entity/
│   ├── Instructor.java               # @Entity
│   ├── Course.java                   # @Entity
│   └── Lesson.java                   # @Entity (soft-delete + order)
├── dto/
│   ├── InstructorDto.java            # Request / Response / DetailResponse
│   ├── CourseDto.java                # Request / Response / Summary
│   ├── LessonDto.java                # Request / Response
│   ├── ReorderDto.java               # newOrder field
│   └── ReportDto.java                # LessonCountRow
├── repository/
│   ├── InstructorRepository.java
│   ├── CourseRepository.java         # findByFilters JPQL query
│   └── LessonRepository.java         # shiftOrdersUp/Down bulk updates
├── service/
│   ├── InstructorService.java
│   ├── CourseService.java
│   ├── LessonService.java            # ⭐ reorder logic (transactional)
│   └── ReportService.java
├── controller/
│   ├── InstructorController.java
│   ├── CourseController.java
│   ├── LessonController.java
│   └── ReportController.java
└── exception/
    ├── ResourceNotFoundException.java  # → 404
    ├── ConflictException.java          # → 409
    ├── BadRequestException.java        # → 400
    └── GlobalExceptionHandler.java     # @RestControllerAdvice
```

---

## Key Design Decisions

### Reorder Algorithm (LessonService.reorderLesson)
Moving from position `old` → `new` in one `@Transactional`:
1. Temporarily set the lesson's order to `0` (frees the unique constraint slot)
2. `shiftOrdersUp` or `shiftOrdersDown` the intermediate range in bulk
3. Set lesson to `newOrder` and save

This avoids unique constraint violations mid-transaction.

### Soft Delete
Lessons have a `deleted` boolean column. All queries filter `deleted = false`.
On delete, orders are compacted: all subsequent lessons shift down by 1.

### Order Invariant Enforcement
`POST /courses/{id}/lessons` with an explicit `order` field:
- `order == maxOrder + 1` → `201 Created`
- `order != maxOrder + 1` → `409 Conflict`

If `order` is omitted, the system auto-assigns `maxOrder + 1`.
