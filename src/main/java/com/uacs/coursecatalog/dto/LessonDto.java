package com.uacs.coursecatalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class LessonDto {

    public static class Request {
        @NotBlank(message = "Title is required")
        private String title;
        @Positive(message = "Duration must be positive")
        private Integer durationMinutes;
        private String contentUrl;

        public Request() {}
        public Request(String title, Integer durationMinutes, String contentUrl) {
            this.title = title; this.durationMinutes = durationMinutes; this.contentUrl = contentUrl;
        }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public Integer getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
        public String getContentUrl() { return contentUrl; }
        public void setContentUrl(String contentUrl) { this.contentUrl = contentUrl; }
    }

    public static class Response {
        private Long id;
        private String title;
        private Integer lessonOrder;
        private Integer durationMinutes;
        private String contentUrl;
        private Long courseId;

        public Response() {}
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public Integer getLessonOrder() { return lessonOrder; }
        public void setLessonOrder(Integer lessonOrder) { this.lessonOrder = lessonOrder; }
        public Integer getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
        public String getContentUrl() { return contentUrl; }
        public void setContentUrl(String contentUrl) { this.contentUrl = contentUrl; }
        public Long getCourseId() { return courseId; }
        public void setCourseId(Long courseId) { this.courseId = courseId; }
    }
}
