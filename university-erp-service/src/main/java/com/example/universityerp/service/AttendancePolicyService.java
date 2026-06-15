package com.example.universityerp.service;

import com.example.universityerp.domain.StudentSubject;
import com.example.universityerp.dto.student.StudentContextResponse;

public interface AttendancePolicyService {

    StudentContextResponse.SubjectContext toSubjectContext(StudentSubject studentSubject);
}
