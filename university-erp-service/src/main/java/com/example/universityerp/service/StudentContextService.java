package com.example.universityerp.service;

import com.example.universityerp.dto.student.StudentContextResponse;

public interface StudentContextService {

    StudentContextResponse getContextByRegistration(String registration);
}
