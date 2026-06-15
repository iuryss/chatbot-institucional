package com.example.universitychatbot.dto.external.ai;

import com.example.universitychatbot.domain.StudentAcademicContext;
import com.example.universitychatbot.domain.StudentContextSession;
import java.util.List;

public record AiChatRequest(
        String message,
        StudentContext studentContext
) {

    public static AiChatRequest fromSession(StudentContextSession session, String currentMessage) {
        StudentAcademicContext context = session.student().studentAcademicContext();
        return new AiChatRequest(
                currentMessage,
                new StudentContext(
                        context.registration(),
                        context.fullName(),
                        new CourseContext(
                                context.course().name(),
                                context.course().currentSemester(),
                                context.course().requiredOptionalCredits(),
                                context.course().completedOptionalCredits()
                        ),
                        context.subjects().stream()
                                .map(subject -> new SubjectContext(
                                        subject.name(),
                                        subject.teacher(),
                                        subject.workloadHours(),
                                        subject.minimumAttendancePercentage(),
                                        subject.currentAttendancePercentage(),
                                        subject.absencesInHours(),
                                        subject.classDurationMinutes()
                                ))
                                .toList()
                )
        );
    }

    public record StudentContext(
            String registration,
            String fullName,
            CourseContext course,
            List<SubjectContext> subjects
    ) {
    }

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
