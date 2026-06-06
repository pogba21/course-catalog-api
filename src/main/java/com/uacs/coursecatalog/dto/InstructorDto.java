package com.uacs.coursecatalog.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public class InstructorDto {

    public static class Request {
        @NotBlank(message = "Name is required")
        private String name;

        @Email(message = "Valid email required")
        @NotBlank(message = "Email is required")
        private String email;

        private String bio;

        public Request() {}
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getBio() { return bio; }
        public void setBio(String bio) { this.bio = bio; }
    }

    public static class Response {
        private Long id;
        private String name;
        private String email;
        private String bio;
        private int courseCount;

        public Response() {}
        public Response(Long id, String name, String email, String bio, int courseCount) {
            this.id = id; this.name = name; this.email = email;
            this.bio = bio; this.courseCount = courseCount;
        }
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getBio() { return bio; }
        public void setBio(String bio) { this.bio = bio; }
        public int getCourseCount() { return courseCount; }
        public void setCourseCount(int courseCount) { this.courseCount = courseCount; }
    }

    public static class DetailResponse {
        private Long id;
        private String name;
        private String email;
        private String bio;
        private List<CourseDto.Summary> courses;

        public DetailResponse() {}
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getBio() { return bio; }
        public void setBio(String bio) { this.bio = bio; }
        public List<CourseDto.Summary> getCourses() { return courses; }
        public void setCourses(List<CourseDto.Summary> courses) { this.courses = courses; }
    }
}
