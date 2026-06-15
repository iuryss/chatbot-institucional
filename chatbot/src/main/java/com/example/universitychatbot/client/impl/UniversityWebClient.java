package com.example.universitychatbot.client.impl;

import com.example.universitychatbot.client.UniversityClient;
import com.example.universitychatbot.domain.AcademicRecord;
import com.example.universitychatbot.domain.Attendance;
import com.example.universitychatbot.domain.Course;
import com.example.universitychatbot.domain.Grade;
import com.example.universitychatbot.domain.Student;
import com.example.universitychatbot.domain.StudentAcademicContext;
import com.example.universitychatbot.dto.external.university.UniversityLoginRequest;
import com.example.universitychatbot.dto.external.university.UniversityLoginResponse;
import com.example.universitychatbot.dto.external.university.UniversityStudentContextResponse;
import com.example.universitychatbot.exception.ExternalServiceException;
import com.example.universitychatbot.exception.InvalidCredentialsException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class UniversityWebClient implements UniversityClient {

    private static final Logger log = LoggerFactory.getLogger(UniversityWebClient.class);

    private final WebClient webClient;

    public UniversityWebClient(@Qualifier("universityApiWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public Mono<Student> authenticate(String registration, String password) {
        return webClient.post()
                .uri("/auth/login")
                .bodyValue(new UniversityLoginRequest(registration, password))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    log.warn("event=university_auth_failed registration={} status={}", registration, response.statusCode());
                    return Mono.error(new InvalidCredentialsException("Registration or password is invalid"));
                })
                .onStatus(HttpStatusCode::is5xxServerError, response ->
                        Mono.error(new ExternalServiceException("University system is unavailable at the moment")))
                .bodyToMono(UniversityLoginResponse.class)
                .flatMap(loginResponse -> webClient.get()
                        .uri("/students/me/context")
                        .headers(headers -> headers.setBearerAuth(loginResponse.accessToken()))
                        .retrieve()
                        .onStatus(HttpStatusCode::is4xxClientError, response ->
                                Mono.error(new ExternalServiceException("University context could not be retrieved")))
                        .onStatus(HttpStatusCode::is5xxServerError, response ->
                                Mono.error(new ExternalServiceException("University system is unavailable at the moment")))
                        .bodyToMono(UniversityStudentContextResponse.class))
                .map(this::toDomain)
                .doOnSuccess(student -> log.info("event=university_auth_completed registration={}", registration))
                .onErrorMap(exception ->
                        exception instanceof InvalidCredentialsException || exception instanceof ExternalServiceException
                                ? exception
                                : new ExternalServiceException("Error while communicating with university system", exception));
    }

    private Student toDomain(UniversityStudentContextResponse response) {
        List<Course> courses = response.subjects().stream()
                .map(subject -> new Course(subject.name(), subject.name(), response.course().name()))
                .toList();

        List<Grade> grades = List.of();

        List<Attendance> attendance = response.subjects().stream()
                .map(subject -> new Attendance(subject.name(), subject.currentAttendancePercentage()))
                .toList();

        StudentAcademicContext studentAcademicContext = new StudentAcademicContext(
                response.registration(),
                response.fullName(),
                new StudentAcademicContext.CourseContext(
                        response.course().name(),
                        response.course().currentSemester(),
                        response.course().requiredOptionalCredits(),
                        response.course().completedOptionalCredits()
                ),
                response.subjects().stream()
                        .map(subject -> new StudentAcademicContext.SubjectContext(
                                subject.name(),
                                subject.teacher(),
                                subject.workloadHours(),
                                subject.minimumAttendancePercentage(),
                                subject.currentAttendancePercentage(),
                                subject.absencesInHours(),
                                subject.classDurationMinutes()
                        ))
                        .toList()
        );

        return new Student(
                response.fullName(),
                response.registration(),
                "ACTIVE",
                courses,
                new AcademicRecord(grades, attendance),
                studentAcademicContext
        );
    }
}
