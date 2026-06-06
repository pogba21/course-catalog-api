package com.uacs.coursecatalog.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

// ── Instructor DTOs ──────────────────────────────────────

public class InstructorDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotBlank(message = "Name is required")
        private String name;

        @Email(message = "Valid email required")
        @NotBlank(message = "Email is required")
        private String email;

        private String bio;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private String name;
        private String email;
        private String bio;
        private int courseCount;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DetailResponse {
        private Long id;
        private String name;
        private String email;
        private String bio;
        private List<CourseDto.Summary> courses;
    }
}

// ── Course DTOs ──────────────────────────────────────────

class CourseDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotBlank(message = "Title is required")
        private String title;

        private String description;

        @NotBlank(message = "Category is required")
        private String category;

        @NotBlank(message = "Language is required")
        private String language;

        @NotBlank(message = "Level is required")
        @Pattern(regexp = "BEGINNER|INTERMEDIATE|ADVANCED", message = "Level must be BEGINNER, INTERMEDIATE, or ADVANCED")
        private String level;

        @NotNull(message = "Instructor ID is required")
        private Long instructorId;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private String title;
        private String description;
        private String category;
        private String language;
        private String level;
        private InstructorDto.Response instructor;
        private List<LessonDto.Response> lessons;
        private int lessonCount;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Summary {
        private Long id;
        private String title;
        private String category;
        private String level;
        private int lessonCount;
    }
}
