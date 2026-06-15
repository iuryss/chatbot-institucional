package com.example.universityerp.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "enrollments")
public class Enrollment {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false, unique = true)
    private Student student;

    @Column(nullable = false)
    private Integer currentSemester;

    @Column(nullable = false)
    private Integer completedOptionalCredits;

    protected Enrollment() {
    }

    public Enrollment(UUID id, Student student, Integer currentSemester, Integer completedOptionalCredits) {
        this.id = id;
        this.student = student;
        this.currentSemester = currentSemester;
        this.completedOptionalCredits = completedOptionalCredits;
    }

    public UUID getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Integer getCurrentSemester() {
        return currentSemester;
    }

    public Integer getCompletedOptionalCredits() {
        return completedOptionalCredits;
    }
}
