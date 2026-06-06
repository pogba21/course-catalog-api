package com.uacs.coursecatalog.controller;

import com.uacs.coursecatalog.dto.*;
import com.uacs.coursecatalog.service.LessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    /** PUT /lessons/{id} — Edit lesson content (not order) */
    @PutMapping("/{id}")
    public ResponseEntity<LessonDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody LessonDto.Request req) {
        return ResponseEntity.ok(lessonService.updateLesson(id, req));
    }

    /** PATCH /lessons/{id}/reorder — Move lesson to a new position */
    @PatchMapping("/{id}/reorder")
    public ResponseEntity<LessonDto.Response> reorder(
            @PathVariable Long id,
            @Valid @RequestBody ReorderDto.Request req) {
        return ResponseEntity.ok(lessonService.reorderLesson(id, req.getNewOrder()));
    }

    /** DELETE /lessons/{id} — Soft-delete, closes order gap */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }
}
