package com.uacs.coursecatalog.service;

import com.uacs.coursecatalog.dto.ReportDto;
import com.uacs.coursecatalog.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final LessonRepository lessonRepo;

    @Transactional(readOnly = true)
    public List<ReportDto.LessonCountRow> lessonCountByCourse() {
        return lessonRepo.countActiveLessonsPerCourse().stream()
                .map(row -> ReportDto.LessonCountRow.builder()
                        .courseId((Long) row[0])
                        .courseTitle((String) row[1])
                        .instructorName((String) row[2])
                        .lessonCount((Long) row[3])
                        .build())
                .toList();
    }
}
