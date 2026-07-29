package com.campusconnecthub.service;

import com.campusconnecthub.dto.AuthResponse;
import com.campusconnecthub.dto.LoginRequest;
import com.campusconnecthub.dto.RegisterRequest;
import com.campusconnecthub.dto.UserDto;

public interface AuthService {
    AuthResponse login(LoginRequest loginRequest);
    UserDto register(RegisterRequest registerRequest);
}
