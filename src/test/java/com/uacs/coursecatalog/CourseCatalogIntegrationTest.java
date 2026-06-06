package com.uacs.coursecatalog;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CourseCatalogIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    static Long instructorId;
    static Long courseId;
    static Long lesson1Id;

    @Test @Order(1)
    void registerInstructor() throws Exception {
        String body = mapper.writeValueAsString(Map.of(
                "name", "Ada Lovelace",
                "email", "ada@uacs.edu",
                "bio", "Pioneer of computing"
        ));
        MvcResult result = mvc.perform(post("/instructors")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();
        instructorId = mapper.readTree(result.getResponse().getContentAsString())
                .get("id").asLong();
    }

    @Test @Order(2)
    void createCourse() throws Exception {
        String body = mapper.writeValueAsString(Map.of(
                "title", "Spring Boot Mastery",
                "description", "Learn Spring Boot from scratch",
                "category", "Backend",
                "language", "English",
                "level", "INTERMEDIATE",
                "instructorId", instructorId
        ));
        MvcResult result = mvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn();
        courseId = mapper.readTree(result.getResponse().getContentAsString())
                .get("id").asLong();
    }

    @Test @Order(3)
    void addLesson1() throws Exception {
        String body = mapper.writeValueAsString(Map.of(
                "title", "Introduction to Spring", "durationMinutes", 10,
                "contentUrl", "https://example.com/lesson1.mp4", "order", 1
        ));
        MvcResult result = mvc.perform(post("/courses/" + courseId + "/lessons")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lessonOrder").value(1))
                .andReturn();
        lesson1Id = mapper.readTree(result.getResponse().getContentAsString())
                .get("id").asLong();
    }

    @Test @Order(4)
    void addLesson2and3() throws Exception {
        for (int i = 2; i <= 3; i++) {
            String body = mapper.writeValueAsString(Map.of(
                    "title", "Lesson " + i, "durationMinutes", 15,
                    "contentUrl", "https://example.com/lesson" + i + ".mp4", "order", i
            ));
            mvc.perform(post("/courses/" + courseId + "/lessons")
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.lessonOrder").value(i));
        }
    }

    /** The key demo test: POST order=5 after 1,2,3 → must return 409 */
    @Test @Order(5)
    void addLessonSkippingOrder_returns409() throws Exception {
        String body = mapper.writeValueAsString(Map.of(
                "title", "Skipped Lesson", "durationMinutes", 20,
                "contentUrl", "https://example.com/lesson5.mp4", "order", 5
        ));
        mvc.perform(post("/courses/" + courseId + "/lessons")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test @Order(6)
    void getCourseShowsOrderedLessons() throws Exception {
        mvc.perform(get("/courses/" + courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lessons.length()").value(3))
                .andExpect(jsonPath("$.lessons[0].lessonOrder").value(1))
                .andExpect(jsonPath("$.lessons[2].lessonOrder").value(3));
    }

    @Test @Order(7)
    void reorderLesson_movesCorrectly() throws Exception {
        // Move lesson 1 to position 3
        String body = mapper.writeValueAsString(Map.of("newOrder", 3));
        mvc.perform(patch("/lessons/" + lesson1Id + "/reorder")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lessonOrder").value(3));

        // Verify course now has lessons in order 1,2,3 (renumbered)
        mvc.perform(get("/courses/" + courseId))
                .andExpect(jsonPath("$.lessons.length()").value(3));
    }

    @Test @Order(8)
    void searchCoursesByCategory() throws Exception {
        mvc.perform(get("/courses?category=Backend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Backend"));
    }

    @Test @Order(9)
    void reportLessonCountByCourse() throws Exception {
        mvc.perform(get("/reports/lesson-count-by-course"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lessonCount").value(3));
    }

    @Test @Order(10)
    void deleteLesson_closesGap() throws Exception {
        // lesson1Id is now at position 3; delete it
        mvc.perform(delete("/lessons/" + lesson1Id))
                .andExpect(status().isNoContent());

        // Course should now have 2 lessons with orders 1 and 2
        mvc.perform(get("/courses/" + courseId))
                .andExpect(jsonPath("$.lessons.length()").value(2))
                .andExpect(jsonPath("$.lessons[0].lessonOrder").value(1))
                .andExpect(jsonPath("$.lessons[1].lessonOrder").value(2));
    }
}
