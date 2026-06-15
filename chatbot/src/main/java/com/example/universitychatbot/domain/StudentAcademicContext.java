package com.example.universitychatbot.domain;

import java.util.List;

public record StudentAcademicContext(
        String registration,
        String fullName,
        CourseContext course,
        List<SubjectContext> subjects
) {

    public record CourseContext(
            String name,
            Integer currentSemester,
            Integer requiredOptionalCredits,
            Integer completedOptionalCredits
    ) {
    }

    public record SubjectContext(
            String name,
            String teacher,
            Integer workloadHours,
            Double minimumAttendancePercentage,
            Double currentAttendancePercentage,
            Integer absencesInHours,
            Integer classDurationMinutes
    ) {
    }
}
