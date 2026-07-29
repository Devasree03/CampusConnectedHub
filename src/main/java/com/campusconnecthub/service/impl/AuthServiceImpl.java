package com.campusconnecthub.service.impl;

import com.campusconnecthub.dto.AuthResponse;
import com.campusconnecthub.dto.LoginRequest;
import com.campusconnecthub.dto.RegisterRequest;
import com.campusconnecthub.dto.UserDto;
import com.campusconnecthub.entity.User;
import com.campusconnecthub.exception.BadRequestException;
import com.campusconnecthub.exception.ResourceNotFoundException;
import com.campusconnecthub.repository.UserRepository;
import com.campusconnecthub.security.JwtTokenProvider;
import com.campusconnecthub.service.AuthService;
import com.campusconnecthub.service.StudentProfileService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final StudentProfileService studentProfileService;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                            UserRepository userRepository,
                            PasswordEncoder passwordEncoder,
                            JwtTokenProvider tokenProvider,
                            StudentProfileService studentProfileService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.studentProfileService = studentProfileService;
    }

    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                loginRequest.getEmail(), loginRequest.getPassword()
        ));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(authentication);

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + loginRequest.getEmail()));

        // Automatically ensure student profile exists when student logs in
        if ("ROLE_STUDENT".equalsIgnoreCase(user.getRole())) {
            studentProfileService.getProfileByEmail(user.getEmail());
        }

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole())
                .userId(user.getId())
                .department(user.getDepartment())
                .year(user.getYear())
                .build();
    }

    @Override
    public UserDto register(RegisterRequest registerRequest) {
        // Validate password confirmation
        if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            throw new BadRequestException("Password and Confirm Password do not match");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BadRequestException("Email address is already in use");
        }

        // Create User entity
        User user = User.builder()
                .name(registerRequest.getName())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .role("ROLE_STUDENT") // default role is STUDENT
                .department(registerRequest.getDepartment())
                .year(registerRequest.getYear())
                .build();

        User savedUser = userRepository.save(user);

        // Automatically create empty profile for newly registered student
        studentProfileService.createEmptyProfileForUser(savedUser);

        return UserDto.builder()
                .id(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .department(savedUser.getDepartment())
                .year(savedUser.getYear())
                .enabled(savedUser.getEnabled())
                .createdAt(savedUser.getCreatedAt())
                .build();
    }
}
