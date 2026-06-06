package com.uacs.coursecatalog.controller;

import com.uacs.coursecatalog.dto.ReportDto;
import com.uacs.coursecatalog.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reports")
@Tag(name = "Reports", description = "Aggregate reports")
public class ReportController {

    private final ReportService reportService;
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/lesson-count-by-course")
    @Operation(summary = "Lesson count per course",
               description = "Returns every course with its number of active (non-deleted) lessons.")
    @ApiResponse(responseCode = "200", description = "Report generated")
    public ResponseEntity<List<ReportDto.LessonCountRow>> lessonCountByCourse() {
        return ResponseEntity.ok(reportService.lessonCountByCourse());
    }
}
