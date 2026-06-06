package com.uacs.coursecatalog.service;

import com.uacs.coursecatalog.dto.*;
import com.uacs.coursecatalog.entity.*;
import com.uacs.coursecatalog.exception.*;
import com.uacs.coursecatalog.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepo;
    private final InstructorRepository instructorRepo;

    @Transactional
    public CourseDto.Response create(CourseDto.Request req) {
        Instructor instructor = instructorRepo.findById(req.getInstructorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Instructor not found: " + req.getInstructorId()));

        Course course = Course.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .category(req.getCategory())
                .language(req.getLanguage())
                .level(req.getLevel())
                .instructor(instructor)
                .build();

        return toResponse(courseRepo.save(course));
    }

    @Transactional(readOnly = true)
    public CourseDto.Response findById(Long id) {
        return toResponse(getCourse(id));
    }

    @Transactional(readOnly = true)
    public List<CourseDto.Summary> search(String category, Long instructorId,
                                          String language, String level) {
        return courseRepo.findByFilters(category, instructorId, language, level)
                .stream().map(this::toSummary).toList();
    }

    @Transactional
    public CourseDto.Response update(Long id, CourseDto.Request req) {
        Course course = getCourse(id);
        Instructor instructor = instructorRepo.findById(req.getInstructorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Instructor not found: " + req.getInstructorId()));

        course.setTitle(req.getTitle());
        course.setDescription(req.getDescription());
        course.setCategory(req.getCategory());
        course.setLanguage(req.getLanguage());
        course.setLevel(req.getLevel());
        course.setInstructor(instructor);
        return toResponse(courseRepo.save(course));
    }

    @Transactional
    public void delete(Long id) {
        if (!courseRepo.existsById(id)) {
            throw new ResourceNotFoundException("Course not found: " + id);
        }
        courseRepo.deleteById(id);
    }

    // ── Helpers ───────────────────────────────────────────

    public Course getCourse(Long id) {
        return courseRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + id));
    }

    private CourseDto.Response toResponse(Course c) {
        List<LessonDto.Response> lessons = c.getLessons().stream()
                .filter(l -> !l.isDeleted())
                .map(this::lessonToResponse)
                .toList();
        return CourseDto.Response.builder()
                .id(c.getId())
                .title(c.getTitle())
                .description(c.getDescription())
                .category(c.getCategory())
                .language(c.getLanguage())
                .level(c.getLevel())
                .instructor(InstructorDto.Response.builder()
                        .id(c.getInstructor().getId())
                        .name(c.getInstructor().getName())
                        .email(c.getInstructor().getEmail())
                        .build())
                .lessons(lessons)
                .lessonCount(lessons.size())
                .build();
    }

    private CourseDto.Summary toSummary(Course c) {
        return CourseDto.Summary.builder()
                .id(c.getId())
                .title(c.getTitle())
                .category(c.getCategory())
                .level(c.getLevel())
                .language(c.getLanguage())
                .instructorName(c.getInstructor().getName())
                .lessonCount((int) c.getLessons().stream().filter(l -> !l.isDeleted()).count())
                .build();
    }

    private LessonDto.Response lessonToResponse(Lesson l) {
        return LessonDto.Response.builder()
                .id(l.getId())
                .title(l.getTitle())
                .lessonOrder(l.getLessonOrder())
                .durationMinutes(l.getDurationMinutes())
                .contentUrl(l.getContentUrl())
                .courseId(l.getCourse().getId())
                .build();
    }
}
