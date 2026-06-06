package com.uacs.coursecatalog.repository;

import com.uacs.coursecatalog.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    @Query("""
        SELECT c FROM Course c
        WHERE (:category IS NULL OR LOWER(c.category) = LOWER(:category))
          AND (:instructorId IS NULL OR c.instructor.id = :instructorId)
          AND (:language IS NULL OR LOWER(c.language) = LOWER(:language))
          AND (:level IS NULL OR LOWER(c.level) = LOWER(:level))
        """)
    List<Course> findByFilters(
            @Param("category") String category,
            @Param("instructorId") Long instructorId,
            @Param("language") String language,
            @Param("level") String level
    );

    List<Course> findByInstructorId(Long instructorId);
}
