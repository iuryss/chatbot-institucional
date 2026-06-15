package com.example.universityerp.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "student_subjects")
public class StudentSubject {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(nullable = false)
    private Double currentAttendancePercentage;

    @Column(nullable = false)
    private Integer absencesInHours;

    protected StudentSubject() {
    }

    public StudentSubject(UUID id, Student student, Subject subject, Double currentAttendancePercentage, Integer absencesInHours) {
        this.id = id;
        this.student = student;
        this.subject = subject;
        this.currentAttendancePercentage = currentAttendancePercentage;
        this.absencesInHours = absencesInHours;
    }

    public UUID getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Subject getSubject() {
        return subject;
    }

    public Double getCurrentAttendancePercentage() {
        return currentAttendancePercentage;
    }

    public Integer getAbsencesInHours() {
        return absencesInHours;
    }
}
