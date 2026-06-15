package com.example.universityerp.repository;

import com.example.universityerp.domain.Student;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, UUID> {

    Optional<Student> findByRegistration(String registration);

    @EntityGraph(attributePaths = {"course", "enrollment", "studentSubjects", "studentSubjects.subject"})
    Optional<Student> findWithContextByRegistration(String registration);
}
