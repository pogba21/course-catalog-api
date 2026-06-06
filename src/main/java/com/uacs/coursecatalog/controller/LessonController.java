package com.uacs.coursecatalog.controller;

import com.uacs.coursecatalog.dto.*;
import com.uacs.coursecatalog.service.LessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/lessons")
@Tag(name = "Lessons", description = "Edit, reorder, and delete lessons")
public class LessonController {

    private final LessonService lessonService;
    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edit lesson content (title, duration, URL — not order)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Updated"),
        @ApiResponse(responseCode = "404", description = "Lesson not found")
    })
    public ResponseEntity<LessonDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody LessonDto.Request req) {
        return ResponseEntity.ok(lessonService.updateLesson(id, req));
    }

    @PatchMapping("/{id}/reorder")
    @Operation(summary = "Move a lesson to a new position within the course",
               description = """
                       Moves the lesson to `newOrder` and automatically shifts all
                       other lessons to maintain a gap-free sequence.
                       All done in one transaction — no constraint violations.
                       """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lesson moved, order updated"),
        @ApiResponse(responseCode = "400", description = "newOrder out of range"),
        @ApiResponse(responseCode = "404", description = "Lesson not found")
    })
    public ResponseEntity<LessonDto.Response> reorder(
            @PathVariable Long id,
            @Valid @RequestBody ReorderDto.Request req) {
        return ResponseEntity.ok(lessonService.reorderLesson(id, req.getNewOrder()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a lesson",
               description = "Marks lesson as deleted and closes the order gap — remaining lessons are renumbered.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Deleted, gap closed"),
        @ApiResponse(responseCode = "404", description = "Lesson not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }
}
