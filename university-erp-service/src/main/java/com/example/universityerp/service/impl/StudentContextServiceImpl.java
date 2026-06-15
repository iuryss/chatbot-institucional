package com.example.universityerp.service.impl;

import com.example.universityerp.domain.Student;
import com.example.universityerp.dto.student.StudentContextResponse;
import com.example.universityerp.exception.StudentNotFoundException;
import com.example.universityerp.repository.StudentRepository;
import com.example.universityerp.service.AttendancePolicyService;
import com.example.universityerp.service.StudentContextService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentContextServiceImpl implements StudentContextService {

    private final StudentRepository studentRepository;
    private final AttendancePolicyService attendancePolicyService;

    public StudentContextServiceImpl(StudentRepository studentRepository, AttendancePolicyService attendancePolicyService) {
        this.studentRepository = studentRepository;
        this.attendancePolicyService = attendancePolicyService;
    }

    @Override
    @Transactional(readOnly = true)
    public StudentContextResponse getContextByRegistration(String registration) {
        Student student = studentRepository.findWithContextByRegistration(registration)
                .orElseThrow(() -> new StudentNotFoundException("Student %s not found".formatted(registration)));

        return new StudentContextResponse(
                student.getRegistration(),
                student.getFullName(),
                new StudentContextResponse.CourseContext(
                        student.getCourse().getName(),
                        student.getEnrollment().getCurrentSemester(),
                        student.getCourse().getRequiredOptionalCredits(),
                        student.getEnrollment().getCompletedOptionalCredits()
                ),
                student.getStudentSubjects().stream()
                        .map(attendancePolicyService::toSubjectContext)
                        .toList()
        );
    }
}
