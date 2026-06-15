package com.example.universityerp.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "students")
public class Student {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, updatable = false, length = 20)
    private String registration;

    @Column(nullable = false, length = 140)
    private String fullName;

    @Column(nullable = false, length = 120)
    private String passwordHash;

    @Column(nullable = false)
    private boolean accountNonLocked = true;

    @Column(nullable = false)
    private int failedAttempts;

    @Column
    private Instant lockTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @OneToOne(mappedBy = "student", fetch = FetchType.LAZY)
    private Enrollment enrollment;

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    private List<StudentSubject> studentSubjects = new ArrayList<>();

    protected Student() {
    }

    public Student(UUID id, String registration, String fullName, String passwordHash, Course course) {
        this.id = id;
        this.registration = registration;
        this.fullName = fullName;
        this.passwordHash = passwordHash;
        this.course = course;
        this.accountNonLocked = true;
    }

    public UUID getId() {
        return id;
    }

    public String getRegistration() {
        return registration;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public Instant getLockTime() {
        return lockTime;
    }

    public Course getCourse() {
        return course;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public List<StudentSubject> getStudentSubjects() {
        return studentSubjects;
    }

    public void registerFailure(int maxAttempts, Instant lockedAt) {
        this.failedAttempts++;
        if (failedAttempts >= maxAttempts) {
            this.accountNonLocked = false;
            this.lockTime = lockedAt;
        }
    }

    public void unlock() {
        this.accountNonLocked = true;
        this.failedAttempts = 0;
        this.lockTime = null;
    }

    public void resetFailures() {
        this.failedAttempts = 0;
        this.lockTime = null;
        this.accountNonLocked = true;
    }
}
