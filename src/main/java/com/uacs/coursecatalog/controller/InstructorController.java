package com.uacs.coursecatalog.controller;

import com.uacs.coursecatalog.dto.InstructorDto;
import com.uacs.coursecatalog.service.InstructorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/instructors")
@Tag(name = "Instructors", description = "Register and manage instructors")
public class InstructorController {

    private final InstructorService instructorService;
    public InstructorController(InstructorService instructorService) {
        this.instructorService = instructorService;
    }

    @PostMapping
    @Operation(summary = "Register a new instructor")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Instructor created"),
        @ApiResponse(responseCode = "409", description = "Email already exists"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<InstructorDto.Response> register(
            @Valid @RequestBody InstructorDto.Request req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(instructorService.register(req));
    }

    @GetMapping
    @Operation(summary = "List all instructors")
    @ApiResponse(responseCode = "200", description = "List returned")
    public ResponseEntity<List<InstructorDto.Response>> findAll() {
        return ResponseEntity.ok(instructorService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get instructor by ID with their courses")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Instructor found"),
        @ApiResponse(responseCode = "404", description = "Instructor not found")
    })
    public ResponseEntity<InstructorDto.DetailResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(instructorService.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an instructor")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Updated"),
        @ApiResponse(responseCode = "404", description = "Not found"),
        @ApiResponse(responseCode = "409", description = "Email taken")
    })
    public ResponseEntity<InstructorDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody InstructorDto.Request req) {
        return ResponseEntity.ok(instructorService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an instructor")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Deleted"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        instructorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
