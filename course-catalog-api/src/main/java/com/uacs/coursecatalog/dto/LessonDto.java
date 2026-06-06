package com.uacs.coursecatalog.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class LessonDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotBlank(message = "Title is required")
        private String title;

        @Positive(message = "Duration must be positive")
        private Integer durationMinutes;

        private String contentUrl;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private String title;
        private Integer lessonOrder;
        private Integer durationMinutes;
        private String contentUrl;
        private Long courseId;
    }
}
