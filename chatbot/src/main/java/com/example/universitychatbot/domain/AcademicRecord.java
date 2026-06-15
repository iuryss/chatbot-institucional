package com.example.universitychatbot.domain;

import java.util.List;

public record AcademicRecord(
        List<Grade> grades,
        List<Attendance> attendance
) {

    public double averageGrade() {
        return grades.stream()
                .map(Grade::score)
                .filter(score -> score != null)
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }
}
