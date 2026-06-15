package com.example.universityerp.service;

import com.example.universityerp.dto.auth.LoginRequest;
import com.example.universityerp.dto.auth.LoginResponse;
import com.example.universityerp.dto.auth.RefreshTokenRequest;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    LoginResponse refresh(RefreshTokenRequest request);
}
