package com.uacs.coursecatalog.controller;

import com.uacs.coursecatalog.dto.*;
import com.uacs.coursecatalog.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final LessonService lessonService;

    /** POST /courses — Create a course */
    @PostMapping
    public ResponseEntity<CourseDto.Response> create(
            @Valid @RequestBody CourseDto.Request req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.create(req));
    }

    /**
     * GET /courses — Search / filter courses
     * Query params: category, instructorId, language, level (all optional)
     */
    @GetMapping
    public ResponseEntity<List<CourseDto.Summary>> search(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long instructorId,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String level) {
        return ResponseEntity.ok(courseService.search(category, instructorId, language, level));
    }

    /** GET /courses/{id} — Retrieve course with ordered active lessons */
    @GetMapping("/{id}")
    public ResponseEntity<CourseDto.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.findById(id));
    }

    /** PUT /courses/{id} — Update a course */
    @PutMapping("/{id}")
    public ResponseEntity<CourseDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody CourseDto.Request req) {
        return ResponseEntity.ok(courseService.update(id, req));
    }

    /** DELETE /courses/{id} — Delete a course (cascades to lessons) */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ── Lesson sub-resource ───────────────────────────────

    /**
     * POST /courses/{id}/lessons — Add a lesson
     *
     * Request body may optionally include "order".
     * If provided, system validates it equals max+1 (409 if not).
     * If omitted, system auto-assigns max+1.
     */
    @PostMapping("/{id}/lessons")
    public ResponseEntity<LessonDto.Response> addLesson(
            @PathVariable Long id,
            @Valid @RequestBody LessonRequestWithOrder req) {

        LessonDto.Request lessonReq = LessonDto.Request.builder()
                .title(req.getTitle())
                .durationMinutes(req.getDurationMinutes())
                .contentUrl(req.getContentUrl())
                .build();

        LessonDto.Response response = (req.getOrder() != null)
                ? lessonService.addLessonWithOrder(id, lessonReq, req.getOrder())
                : lessonService.addLesson(id, lessonReq);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** GET /courses/{id}/lessons — List ordered lessons for a course */
    @GetMapping("/{id}/lessons")
    public ResponseEntity<List<LessonDto.Response>> getLessons(@PathVariable Long id) {
        return ResponseEntity.ok(lessonService.getLessonsForCourse(id));
    }

    // ── Inner DTO to accept optional order field ──────────
    @lombok.Getter @lombok.Setter @lombok.NoArgsConstructor
    static class LessonRequestWithOrder {
        @jakarta.validation.constraints.NotBlank
        private String title;
        private Integer durationMinutes;
        private String contentUrl;
        private Integer order; // optional; validated against max+1 if present
    }
}
