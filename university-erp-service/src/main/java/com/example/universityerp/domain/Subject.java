package com.example.universityerp.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "subjects")
public class Subject {

    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 120)
    private String teacher;

    @Column(nullable = false)
    private Integer workloadHours;

    @Column(nullable = false)
    private Double minimumAttendancePercentage;

    @Column(nullable = false)
    private Integer classDurationMinutes;

    @OneToMany(mappedBy = "subject")
    private List<StudentSubject> studentSubjects = new ArrayList<>();

    protected Subject() {
    }

    public Subject(UUID id, String name, String teacher, Integer workloadHours, Double minimumAttendancePercentage, Integer classDurationMinutes) {
        this.id = id;
        this.name = name;
        this.teacher = teacher;
        this.workloadHours = workloadHours;
        this.minimumAttendancePercentage = minimumAttendancePercentage;
        this.classDurationMinutes = classDurationMinutes;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTeacher() {
        return teacher;
    }

    public Integer getWorkloadHours() {
        return workloadHours;
    }

    public Double getMinimumAttendancePercentage() {
        return minimumAttendancePercentage;
    }

    public Integer getClassDurationMinutes() {
        return classDurationMinutes;
    }
}
