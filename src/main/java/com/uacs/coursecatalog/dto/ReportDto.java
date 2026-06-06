package com.uacs.coursecatalog.dto;

public class ReportDto {

    public static class LessonCountRow {
        private Long courseId;
        private String courseTitle;
        private String instructorName;
        private long lessonCount;

        public LessonCountRow() {}
        public LessonCountRow(Long courseId, String courseTitle, String instructorName, long lessonCount) {
            this.courseId = courseId; this.courseTitle = courseTitle;
            this.instructorName = instructorName; this.lessonCount = lessonCount;
        }
        public Long getCourseId() { return courseId; }
        public void setCourseId(Long courseId) { this.courseId = courseId; }
        public String getCourseTitle() { return courseTitle; }
        public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
        public String getInstructorName() { return instructorName; }
        public void setInstructorName(String instructorName) { this.instructorName = instructorName; }
        public long getLessonCount() { return lessonCount; }
        public void setLessonCount(long lessonCount) { this.lessonCount = lessonCount; }
    }
}
