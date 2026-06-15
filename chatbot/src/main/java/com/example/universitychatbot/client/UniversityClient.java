package com.example.universitychatbot.client;

import com.example.universitychatbot.domain.Student;
import reactor.core.publisher.Mono;

public interface UniversityClient {

    Mono<Student> authenticate(String registration, String password);
}
