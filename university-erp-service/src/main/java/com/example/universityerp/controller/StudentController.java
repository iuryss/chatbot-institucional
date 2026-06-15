package com.example.universityerp.controller;

import com.example.universityerp.dto.student.StudentContextResponse;
import com.example.universityerp.security.AuthenticatedStudent;
import com.example.universityerp.service.StudentContextService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentContextService studentContextService;

    public StudentController(StudentContextService studentContextService) {
        this.studentContextService = studentContextService;
    }

    @GetMapping("/me/context")
    public StudentContextResponse context(@AuthenticationPrincipal AuthenticatedStudent authenticatedStudent) {
        return studentContextService.getContextByRegistration(authenticatedStudent.registration());
    }
}
