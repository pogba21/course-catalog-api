package com.uacs.coursecatalog.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Online Course Catalog API")
                        .description("""
                                **Project #30 — UACS Java Spring Boot 2026**
                                
                                REST API for managing an online course catalog.
                                Handles instructors, courses, and lessons.
                                
                                ### Business Invariant
                                Lesson order within a course must be sequential starting at 1,
                                with no gaps and no duplicates. Violating this returns 409 Conflict.
                                
                                ### Demo Test
                                Create lessons with order 1, 2, 3 then try order 5 - must return 409.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("UACS")
                                .email("info@uacs.edu")))
                .tags(List.of(
                        new Tag().name("Instructors").description("Register and manage instructors"),
                        new Tag().name("Courses").description("Create and search courses"),
                        new Tag().name("Lessons").description("Add, edit, reorder, and delete lessons"),
                        new Tag().name("Reports").description("Aggregate reports")
                ));
    }
}
