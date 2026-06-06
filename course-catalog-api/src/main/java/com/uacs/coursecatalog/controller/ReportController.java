package com.uacs.coursecatalog.controller;

import com.uacs.coursecatalog.dto.ReportDto;
import com.uacs.coursecatalog.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /** GET /reports/lesson-count-by-course */
    @GetMapping("/lesson-count-by-course")
    public ResponseEntity<List<ReportDto.LessonCountRow>> lessonCountByCourse() {
        return ResponseEntity.ok(reportService.lessonCountByCourse());
    }
}
