package com.example.universityerp.service.impl;

import com.example.universityerp.domain.StudentSubject;
import com.example.universityerp.dto.student.StudentContextResponse;
import com.example.universityerp.service.AttendancePolicyService;
import org.springframework.stereotype.Service;

@Service
public class AttendancePolicyServiceImpl implements AttendancePolicyService {

    @Override
    public StudentContextResponse.SubjectContext toSubjectContext(StudentSubject studentSubject) {
        return new StudentContextResponse.SubjectContext(
                studentSubject.getSubject().getName(),
                studentSubject.getSubject().getTeacher(),
                studentSubject.getSubject().getWorkloadHours(),
                studentSubject.getSubject().getMinimumAttendancePercentage(),
                studentSubject.getCurrentAttendancePercentage(),
                studentSubject.getAbsencesInHours(),
                studentSubject.getSubject().getClassDurationMinutes()
        );
    }
}
