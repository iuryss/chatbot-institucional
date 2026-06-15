package com.example.universityerp.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private Integer requiredOptionalCredits;

    protected Course() {
    }

    public Course(UUID id, String name, Integer requiredOptionalCredits) {
        this.id = id;
        this.name = name;
        this.requiredOptionalCredits = requiredOptionalCredits;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getRequiredOptionalCredits() {
        return requiredOptionalCredits;
    }
}
