package com.uacs.coursecatalog.controller;

import com.uacs.coursecatalog.dto.InstructorDto;
import com.uacs.coursecatalog.service.InstructorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/instructors")
@RequiredArgsConstructor
public class InstructorController {

    private final InstructorService instructorService;

    /** POST /instructors — Register a new instructor */
    @PostMapping
    public ResponseEntity<InstructorDto.Response> register(
            @Valid @RequestBody InstructorDto.Request req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(instructorService.register(req));
    }

    /** GET /instructors — List all instructors */
    @GetMapping
    public ResponseEntity<List<InstructorDto.Response>> findAll() {
        return ResponseEntity.ok(instructorService.findAll());
    }

    /** GET /instructors/{id} — Get instructor with their courses */
    @GetMapping("/{id}")
    public ResponseEntity<InstructorDto.DetailResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(instructorService.findById(id));
    }

    /** PUT /instructors/{id} — Update instructor */
    @PutMapping("/{id}")
    public ResponseEntity<InstructorDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody InstructorDto.Request req) {
        return ResponseEntity.ok(instructorService.update(id, req));
    }

    /** DELETE /instructors/{id} — Remove instructor */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        instructorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
