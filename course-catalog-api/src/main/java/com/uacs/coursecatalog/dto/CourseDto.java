package com.uacs.coursecatalog.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

public class CourseDto {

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
        @Pattern(regexp = "BEGINNER|INTERMEDIATE|ADVANCED",
                 message = "Level must be BEGINNER, INTERMEDIATE, or ADVANCED")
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
        private String language;
        private String instructorName;
        private int lessonCount;
    }
}
