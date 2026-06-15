package com.example.universitychatbot.service;

import com.example.universitychatbot.dto.auth.LoginRequest;
import com.example.universitychatbot.dto.auth.LoginResponse;
import reactor.core.publisher.Mono;

public interface AuthService {

    Mono<LoginResponse> login(LoginRequest request);
}
