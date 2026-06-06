# Online Course Catalog API — Project #30

## Domain Description

This project implements the catalog half of a Learning Management System (LMS) using Java Spring Boot. It manages the core entities of an online education platform — instructors, courses, and lessons — providing a fully RESTful API for creating and browsing course content. The system does NOT handle student enrollments or prerequisites; it focuses purely on catalog and lesson content management, allowing clients to register instructors, create categorized courses assigned to those instructors, and populate each course with ordered video lessons that carry a title, duration, and content URL.

## How to Run

```bash
./mvnw spring-boot:run
```

## API Key

Use the following API key for all requests during the demo:

```
demo-key-2026
```

## URLs

| URL | Description |
|-----|-------------|
| `http://localhost:8080/swagger-ui.html` | Swagger UI — interactive API docs |
| `http://localhost:8080/h2-console` | H2 Database console |
| `http://localhost:8080/api-docs` | Raw OpenAPI JSON spec |

**H2 Console login:**
- JDBC URL: `jdbc:h2:mem:coursecatalog`
- User Name: `sa`
- Password: *(leave blank)*

## Business Invariant

The `order` field of lessons within a course must be sequential starting at 1, with no gaps and no duplicates — attempting to add a lesson that skips a position returns **409 Conflict**.

## Example curl Commands

### 1. CREATE — Register an instructor
```bash
curl -X POST http://localhost:8080/instructors \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Ada Lovelace",
    "email": "ada@uacs.edu",
    "bio": "Pioneer of computing"
  }'
```

### 2. CREATE — Create a course
```bash
curl -X POST http://localhost:8080/courses \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Spring Boot Mastery",
    "description": "Learn Spring Boot from scratch",
    "category": "Backend",
    "language": "English",
    "level": "INTERMEDIATE",
    "instructorId": 1
  }'
```

### 3. CREATE — Add lessons (orders 1, 2, 3)
```bash
curl -X POST http://localhost:8080/courses/1/lessons \
  -H "Content-Type: application/json" \
  -d '{"title":"Intro to Spring","durationMinutes":15,"contentUrl":"https://example.com/1.mp4","order":1}'

curl -X POST http://localhost:8080/courses/1/lessons \
  -H "Content-Type: application/json" \
  -d '{"title":"Dependency Injection","durationMinutes":20,"contentUrl":"https://example.com/2.mp4","order":2}'

curl -X POST http://localhost:8080/courses/1/lessons \
  -H "Content-Type: application/json" \
  -d '{"title":"Working with JPA","durationMinutes":18,"contentUrl":"https://example.com/3.mp4","order":3}'
```

### 4. DEMO — Business invariant violation (order skips 4, tries 5 → 409)
```bash
curl -X POST http://localhost:8080/courses/1/lessons \
  -H "Content-Type: application/json" \
  -d '{"title":"Skipped Lesson","durationMinutes":10,"contentUrl":"https://example.com/5.mp4","order":5}'
```
**Expected response: 409 Conflict**

### 5. READ — Get course with all ordered lessons
```bash
curl http://localhost:8080/courses/1
```

### 6. READ — Search courses by category
```bash
curl "http://localhost:8080/courses?category=Backend"
```

### 7. READ — Search courses by level
```bash
curl "http://localhost:8080/courses?level=INTERMEDIATE"
```

### 8. UPDATE — Edit a lesson's content
```bash
curl -X PUT http://localhost:8080/lessons/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Intro to Spring Boot (Updated)",
    "durationMinutes": 25,
    "contentUrl": "https://example.com/1-updated.mp4"
  }'
```

### 9. UPDATE — Reorder a lesson (move lesson 1 to position 3)
```bash
curl -X PATCH http://localhost:8080/lessons/1/reorder \
  -H "Content-Type: application/json" \
  -d '{"newOrder": 3}'
```

### 10. DELETE — Soft-delete a lesson (gap closes automatically)
```bash
curl -X DELETE http://localhost:8080/lessons/1
```

### 11. REPORT — Lesson count per course
```bash
curl http://localhost:8080/reports/lesson-count-by-course
```

### 12. READ — Get instructor with their courses
```bash
curl http://localhost:8080/instructors/1
```

## All Endpoints (12 total)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /instructors | Register instructor |
| GET | /instructors | List all instructors |
| GET | /instructors/{id} | Get instructor + courses |
| PUT | /instructors/{id} | Update instructor |
| DELETE | /instructors/{id} | Remove instructor |
| POST | /courses | Create a course |
| GET | /courses | Search by category, instructor, language, level |
| GET | /courses/{id} | Get course with ordered lessons |
| PUT | /courses/{id} | Update course |
| DELETE | /courses/{id} | Delete course |
| POST | /courses/{id}/lessons | Add lesson (order = max+1 or 409) |
| GET | /courses/{id}/lessons | List ordered lessons |
| PUT | /lessons/{id} | Edit lesson content |
| PATCH | /lessons/{id}/reorder | Move lesson within course |
| DELETE | /lessons/{id} | Soft-delete lesson |
| GET | /reports/lesson-count-by-course | Lesson count per course |

## Project Structure

```
src/main/java/com/uacs/coursecatalog/
├── CourseCatalogApplication.java
├── config/
│   └── SwaggerConfig.java
├── controller/
│   ├── InstructorController.java
│   ├── CourseController.java
│   ├── LessonController.java
│   └── ReportController.java
├── service/
│   ├── InstructorService.java
│   ├── CourseService.java
│   ├── LessonService.java
│   └── ReportService.java
├── repository/
│   ├── InstructorRepository.java
│   ├── CourseRepository.java
│   └── LessonRepository.java
├── entity/
│   ├── Instructor.java
│   ├── Course.java
│   └── Lesson.java
├── dto/
│   ├── InstructorDto.java
│   ├── CourseDto.java
│   ├── LessonDto.java
│   ├── ReorderDto.java
│   └── ReportDto.java
└── exception/
    ├── ResourceNotFoundException.java  → 404
    ├── ConflictException.java          → 409
    ├── BadRequestException.java        → 400
    └── GlobalExceptionHandler.java
```

## How the Invariant is Enforced

The lesson order invariant (sequential, no gaps, starting at 1) is enforced at three levels:

1. **Application-layer check** — `LessonService.addLessonWithOrder()` queries `MAX(lessonOrder)` for the course and throws `ConflictException` (409) if the requested order is not exactly `max + 1`.

2. **Database unique constraint** — `@UniqueConstraint(columnNames = {"course_id", "lesson_order"})` on the `lessons` table means even if the application check somehow fails, the database rejects duplicates.

3. **Transactional reorder** — `@Transactional` on `reorderLesson()` ensures that when a lesson is moved, all intermediate lessons are shifted atomically. The lesson is temporarily set to order `0` to avoid constraint violations mid-shift, then bulk-updated in a single SQL statement, then placed at its final position — all in one database transaction that rolls back completely on any failure.
