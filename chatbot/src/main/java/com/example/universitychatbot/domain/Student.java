package com.example.universitychatbot.domain;

import java.util.List;

public record Student(
        String name,
        String registration,
        String academicStatus,
        List<Course> courses,
        AcademicRecord academicRecord,
        StudentAcademicContext studentAcademicContext
) {
}
