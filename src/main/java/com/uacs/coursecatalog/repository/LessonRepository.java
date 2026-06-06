package com.uacs.coursecatalog.repository;

import com.uacs.coursecatalog.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    // All active (non-deleted) lessons for a course, ordered
    List<Lesson> findByCourseIdAndDeletedFalseOrderByLessonOrderAsc(Long courseId);

    // Max order among active lessons in a course
    @Query("SELECT COALESCE(MAX(l.lessonOrder), 0) FROM Lesson l WHERE l.course.id = :courseId AND l.deleted = false")
    int findMaxOrderByCourseId(@Param("courseId") Long courseId);

    // Does an active lesson with this exact order exist in the course?
    boolean existsByCourseIdAndLessonOrderAndDeletedFalse(Long courseId, int lessonOrder);

    // Find one active lesson by id
    Optional<Lesson> findByIdAndDeletedFalse(Long id);

    // Shift orders UP (+1) for lessons in range [from, to] — used when inserting
    @Modifying
    @Query("""
        UPDATE Lesson l SET l.lessonOrder = l.lessonOrder + 1
        WHERE l.course.id = :courseId
          AND l.deleted = false
          AND l.lessonOrder >= :from
          AND l.lessonOrder <= :to
        """)
    void shiftOrdersUp(@Param("courseId") Long courseId,
                       @Param("from") int from,
                       @Param("to") int to);

    // Shift orders DOWN (-1) for lessons in range [from, to] — used when removing a slot
    @Modifying
    @Query("""
        UPDATE Lesson l SET l.lessonOrder = l.lessonOrder - 1
        WHERE l.course.id = :courseId
          AND l.deleted = false
          AND l.lessonOrder >= :from
          AND l.lessonOrder <= :to
        """)
    void shiftOrdersDown(@Param("courseId") Long courseId,
                         @Param("from") int from,
                         @Param("to") int to);

    // Count active lessons per course for the report
    @Query("""
        SELECT l.course.id, l.course.title, l.course.instructor.name, COUNT(l)
        FROM Lesson l
        WHERE l.deleted = false
        GROUP BY l.course.id, l.course.title, l.course.instructor.name
        ORDER BY l.course.title ASC
        """)
    List<Object[]> countActiveLessonsPerCourse();
}
