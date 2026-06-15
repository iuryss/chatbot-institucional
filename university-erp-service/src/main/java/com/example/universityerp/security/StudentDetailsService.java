package com.example.universityerp.security;

import com.example.universityerp.repository.StudentRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class StudentDetailsService implements UserDetailsService {

    private final StudentRepository studentRepository;

    public StudentDetailsService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return studentRepository.findByRegistration(username)
                .map(student -> new org.springframework.security.core.userdetails.User(
                        student.getRegistration(),
                        student.getPasswordHash(),
                        student.isAccountNonLocked(),
                        true,
                        true,
                        true,
                        java.util.List.of()))
                .orElseThrow(() -> new UsernameNotFoundException("Student not found"));
    }
}
