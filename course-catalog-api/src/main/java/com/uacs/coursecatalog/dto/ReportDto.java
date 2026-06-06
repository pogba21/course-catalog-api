package com.uacs.coursecatalog.dto;

import lombok.*;

public class ReportDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LessonCountRow {
        private Long courseId;
        private String courseTitle;
        private String instructorName;
        private long lessonCount;
    }
}
