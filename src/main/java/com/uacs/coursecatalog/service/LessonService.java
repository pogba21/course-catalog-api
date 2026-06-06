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
public class LessonService {

    private final LessonRepository lessonRepo;
    private final CourseService courseService;

    // ── POST /courses/{id}/lessons ────────────────────────
    /**
     * Business rule: order must equal currentMax + 1 (sequential, no gaps).
     * Returns 409 if the caller tries to skip a position.
     */
    @Transactional
    public LessonDto.Response addLesson(Long courseId, LessonDto.Request req) {
        Course course = courseService.getCourse(courseId);

        int maxOrder = lessonRepo.findMaxOrderByCourseId(courseId);
        int expectedOrder = maxOrder + 1;

        // Enforce sequential-order invariant
        // (order is auto-assigned; we just validate nothing was skipped externally)
        // If there were a custom order field in the request we'd check it here.
        // Per spec, the system assigns order = max + 1 automatically.

        Lesson lesson = Lesson.builder()
                .title(req.getTitle())
                .lessonOrder(expectedOrder)
                .durationMinutes(req.getDurationMinutes())
                .contentUrl(req.getContentUrl())
                .course(course)
                .build();

        return toResponse(lessonRepo.save(lesson));
    }

    // ── POST /courses/{id}/lessons  (with explicit order validation for demo) ─
    /**
     * Variant used when caller provides an explicit order to check the invariant
     * (the demo test: POST order=5 after 1,2,3 → 409).
     */
    @Transactional
    public LessonDto.Response addLessonWithOrder(Long courseId, LessonDto.Request req, int requestedOrder) {
        Course course = courseService.getCourse(courseId);

        int maxOrder = lessonRepo.findMaxOrderByCourseId(courseId);
        int expectedOrder = maxOrder + 1;

        if (requestedOrder != expectedOrder) {
            throw new ConflictException(
                    "Lesson order must be " + expectedOrder +
                    " (current max=" + maxOrder + "). Got: " + requestedOrder);
        }

        Lesson lesson = Lesson.builder()
                .title(req.getTitle())
                .lessonOrder(expectedOrder)
                .durationMinutes(req.getDurationMinutes())
                .contentUrl(req.getContentUrl())
                .course(course)
                .build();

        return toResponse(lessonRepo.save(lesson));
    }

    // ── PUT /lessons/{id} ─────────────────────────────────
    @Transactional
    public LessonDto.Response updateLesson(Long lessonId, LessonDto.Request req) {
        Lesson lesson = getActiveLesson(lessonId);
        lesson.setTitle(req.getTitle());
        lesson.setDurationMinutes(req.getDurationMinutes());
        lesson.setContentUrl(req.getContentUrl());
        return toResponse(lessonRepo.save(lesson));
    }

    // ── PATCH /lessons/{id}/reorder ───────────────────────
    /**
     * Move a lesson from its current position to newOrder.
     *
     * Example: course has lessons 1,2,3,4,5
     *   Move lesson at position 5 → position 2:
     *     Shift lessons [2,3,4] up by 1  → [3,4,5]
     *     Set target lesson to 2
     *   Result: 1,2,3,4,5 (renumbered correctly)
     *
     * All done in one @Transactional to avoid constraint violations.
     */
    @Transactional
    public LessonDto.Response reorderLesson(Long lessonId, int newOrder) {
        Lesson lesson = getActiveLesson(lessonId);
        Long courseId = lesson.getCourse().getId();

        int maxOrder = lessonRepo.findMaxOrderByCourseId(courseId);
        if (newOrder < 1 || newOrder > maxOrder) {
            throw new BadRequestException(
                    "newOrder " + newOrder + " is out of range [1, " + maxOrder + "]");
        }

        int currentOrder = lesson.getLessonOrder();
        if (currentOrder == newOrder) {
            return toResponse(lesson); // nothing to do
        }

        // Temporarily set to 0 to free the slot (avoids unique constraint clash mid-shift)
        lesson.setLessonOrder(0);
        lessonRepo.saveAndFlush(lesson);

        if (currentOrder > newOrder) {
            // Moving UP: shift intermediate lessons down (make room)
            lessonRepo.shiftOrdersUp(courseId, newOrder, currentOrder - 1);
        } else {
            // Moving DOWN: shift intermediate lessons up (close the gap)
            lessonRepo.shiftOrdersDown(courseId, currentOrder + 1, newOrder);
        }

        lesson.setLessonOrder(newOrder);
        return toResponse(lessonRepo.save(lesson));
    }

    // ── DELETE /lessons/{id} (soft) ───────────────────────
    /**
     * Soft-deletes the lesson and closes the order gap by shifting
     * all subsequent lessons down by 1.
     */
    @Transactional
    public void deleteLesson(Long lessonId) {
        Lesson lesson = getActiveLesson(lessonId);
        Long courseId = lesson.getCourse().getId();
        int deletedOrder = lesson.getLessonOrder();

        // Mark deleted
        lesson.setDeleted(true);
        lessonRepo.save(lesson);

        // Close the gap: shift every active lesson after the deleted one down by 1
        int maxOrder = lessonRepo.findMaxOrderByCourseId(courseId);
        if (deletedOrder <= maxOrder) {
            lessonRepo.shiftOrdersDown(courseId, deletedOrder + 1, maxOrder + 1);
        }
    }

    // ── GET lessons for a course ──────────────────────────
    @Transactional(readOnly = true)
    public List<LessonDto.Response> getLessonsForCourse(Long courseId) {
        courseService.getCourse(courseId); // validate course exists
        return lessonRepo.findByCourseIdAndDeletedFalseOrderByLessonOrderAsc(courseId)
                .stream().map(this::toResponse).toList();
    }

    // ── Helpers ───────────────────────────────────────────

    private Lesson getActiveLesson(Long id) {
        return lessonRepo.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found: " + id));
    }

    private LessonDto.Response toResponse(Lesson l) {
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
