package com.company.project.infrastructure.controllers;

import com.company.project.domain.exception.BusinessRuleException;
import com.company.project.domain.model.User;
import com.company.project.domain.ports.out.UserRepositoryPort;
import com.company.project.infrastructure.services.JwtService;
import com.company.project.infrastructure.web.dto.auth.AuthResponse;
import com.company.project.infrastructure.web.dto.auth.LoginRequest;
import com.company.project.infrastructure.web.dto.auth.RegisterRequest;
import com.company.project.infrastructure.web.response.AppResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for authentication endpoints
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "User registration and login endpoints")
public class AuthController {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepositoryPort userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<AppResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessRuleException("Username already exists");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Email already exists");
        }

        // Create new user
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        // Generate JWT token
        String token = jwtService.generateToken(savedUser.getId(), savedUser.getUsername());

        AuthResponse response = new AuthResponse(token, savedUser.getUsername(), savedUser.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AppResponse.success("User registered successfully", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Login with username and password")
    public ResponseEntity<AppResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        // Find user by username
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessRuleException("Invalid username or password"));

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessRuleException("Invalid username or password");
        }

        // Generate JWT token
        String token = jwtService.generateToken(user.getId(), user.getUsername());

        AuthResponse response = new AuthResponse(token, user.getUsername(), user.getEmail());
        return ResponseEntity.ok(AppResponse.success("Login successful", response));
    }
}
