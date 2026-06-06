package com.uacs.coursecatalog.controller;

import com.uacs.coursecatalog.dto.*;
import com.uacs.coursecatalog.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
@Tag(name = "Courses", description = "Create and search courses")
public class CourseController {

    private final CourseService courseService;
    private final LessonService lessonService;

    public CourseController(CourseService courseService, LessonService lessonService) {
        this.courseService = courseService;
        this.lessonService = lessonService;
    }

    @PostMapping
    @Operation(summary = "Create a course")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Course created"),
        @ApiResponse(responseCode = "404", description = "Instructor not found"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<CourseDto.Response> create(
            @Valid @RequestBody CourseDto.Request req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.create(req));
    }

    @GetMapping
    @Operation(summary = "Search / filter courses",
               description = "All parameters are optional. Combine freely.")
    @ApiResponse(responseCode = "200", description = "List returned")
    public ResponseEntity<List<CourseDto.Summary>> search(
            @Parameter(description = "Filter by category") @RequestParam(required = false) String category,
            @Parameter(description = "Filter by instructor ID") @RequestParam(required = false) Long instructorId,
            @Parameter(description = "Filter by language") @RequestParam(required = false) String language,
            @Parameter(description = "Filter by level: BEGINNER, INTERMEDIATE, ADVANCED") @RequestParam(required = false) String level) {
        return ResponseEntity.ok(courseService.search(category, instructorId, language, level));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get course with ordered lessons")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Course found"),
        @ApiResponse(responseCode = "404", description = "Course not found")
    })
    public ResponseEntity<CourseDto.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a course")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Updated"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<CourseDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody CourseDto.Request req) {
        return ResponseEntity.ok(courseService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a course and all its lessons")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Deleted"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/lessons")
    @Operation(summary = "Add a lesson to a course",
               description = """
                       If 'order' is provided, it must equal current max + 1 or 409 is returned.
                       If 'order' is omitted, it is auto-assigned as max + 1.
                       
                       **Demo test:** With lessons 1,2,3 existing, sending order=5 returns 409.
                       """)
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Lesson added"),
        @ApiResponse(responseCode = "409", description = "Order skips a position — invariant violated"),
        @ApiResponse(responseCode = "404", description = "Course not found"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<LessonDto.Response> addLesson(
            @PathVariable Long id,
            @Valid @RequestBody LessonRequestWithOrder req) {

        LessonDto.Request lessonReq = new LessonDto.Request(
                req.getTitle(), req.getDurationMinutes(), req.getContentUrl());

        LessonDto.Response response = (req.getOrder() != null)
                ? lessonService.addLessonWithOrder(id, lessonReq, req.getOrder())
                : lessonService.addLesson(id, lessonReq);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/lessons")
    @Operation(summary = "List all ordered lessons for a course")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lessons returned in order"),
        @ApiResponse(responseCode = "404", description = "Course not found")
    })
    public ResponseEntity<List<LessonDto.Response>> getLessons(@PathVariable Long id) {
        return ResponseEntity.ok(lessonService.getLessonsForCourse(id));
    }

    // ── Inner DTO ─────────────────────────────────────────
    static class LessonRequestWithOrder {
        @NotBlank
        private String title;
        private Integer durationMinutes;
        private String contentUrl;
        private Integer order;

        public LessonRequestWithOrder() {}
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public Integer getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
        public String getContentUrl() { return contentUrl; }
        public void setContentUrl(String contentUrl) { this.contentUrl = contentUrl; }
        public Integer getOrder() { return order; }
        public void setOrder(Integer order) { this.order = order; }
    }
}
