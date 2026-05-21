package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.dto.request.LoginRequest;
import com.fruitbox.fruit.dto.request.RegisterRequest;
import com.fruitbox.fruit.dto.response.ApiResponse;
import com.fruitbox.fruit.dto.response.AuthResponse;
import com.fruitbox.fruit.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "User authentication and authorization endpoints")
@Slf4j
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * Register a new user
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Create a new user account with email and password")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest registerRequest) {
        log.info("Register request for email: {}", registerRequest.getEmail());

        AuthResponse authResponse = userService.registerUser(registerRequest);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully. Please log in.", authResponse));
    }

    /**
     * Login user
     */
    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticate user with email and password, returns JWT tokens")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest loginRequest) {
        log.info("Login request for email: {}", loginRequest.getEmail());

        AuthResponse authResponse = userService.loginUser(loginRequest.getEmail(), loginRequest.getPassword());

        return ResponseEntity
                .ok(ApiResponse.success("Login successful", authResponse));
    }

    /**
     * Refresh access token
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Generate new access token using refresh token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        log.info("Refresh token request");

        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Refresh token required in Authorization header", "Unauthorized"));
        }
        String refreshToken = authHeader.substring(7);
        AuthResponse authResponse = userService.refreshToken(refreshToken);

        return ResponseEntity
                .ok(ApiResponse.success("Token refreshed successfully", authResponse));
    }

    /**
     * Verify token
     */
    @GetMapping("/verify")
    @Operation(summary = "Verify JWT token", description = "Check if JWT token is valid")
    public ResponseEntity<ApiResponse<Object>> verifyToken(
            @RequestHeader("Authorization") String authHeader) {
        log.info("Token verification request");

        String token = authHeader.replace("Bearer ", "");
        boolean isValid = userService.verifyToken(token);

        if (isValid) {
            return ResponseEntity
                    .ok(ApiResponse.success("Token is valid", null));
        } else {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Token is invalid or expired", "Invalid token"));
        }
    }

    /**
     * Get current user info (requires authentication)
     */
    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Retrieve information about the authenticated user")
    public ResponseEntity<ApiResponse<AuthResponse.UserResponse>> getCurrentUser() {
        log.info("Get current user request");
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", userService.getCurrentUser()));
    }
}