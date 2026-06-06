package com.uacs.coursecatalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;

public class CourseDto {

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

        public Request() {}
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }
        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
        public Long getInstructorId() { return instructorId; }
        public void setInstructorId(Long instructorId) { this.instructorId = instructorId; }
    }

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

        public Response() {}
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }
        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
        public InstructorDto.Response getInstructor() { return instructor; }
        public void setInstructor(InstructorDto.Response instructor) { this.instructor = instructor; }
        public List<LessonDto.Response> getLessons() { return lessons; }
        public void setLessons(List<LessonDto.Response> lessons) { this.lessons = lessons; }
        public int getLessonCount() { return lessonCount; }
        public void setLessonCount(int lessonCount) { this.lessonCount = lessonCount; }
    }

    public static class Summary {
        private Long id;
        private String title;
        private String category;
        private String level;
        private String language;
        private String instructorName;
        private int lessonCount;

        public Summary() {}
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }
        public String getInstructorName() { return instructorName; }
        public void setInstructorName(String instructorName) { this.instructorName = instructorName; }
        public int getLessonCount() { return lessonCount; }
        public void setLessonCount(int lessonCount) { this.lessonCount = lessonCount; }
    }
}
