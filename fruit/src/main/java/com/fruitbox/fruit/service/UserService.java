package com.fruitbox.fruit.service;

import com.fruitbox.fruit.dto.request.RegisterRequest;
import com.fruitbox.fruit.dto.response.AuthResponse;
import com.fruitbox.fruit.entity.User;
import com.fruitbox.fruit.exception.BadRequestException;
import com.fruitbox.fruit.exception.ResourceNotFoundException;
import com.fruitbox.fruit.exception.UnauthorizedException;
import com.fruitbox.fruit.repository.UserRepository;
import com.fruitbox.fruit.config.JwtConfig;
import com.fruitbox.fruit.security.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
@Slf4j
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private JwtConfig jwtConfig;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Register a new user
     */
    public AuthResponse registerUser(RegisterRequest registerRequest) {
        log.info("Registering new user with email: {}", registerRequest.getEmail());

        // Validate that user doesn't already exist
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new BadRequestException("Username already taken");
        }

        if (userRepository.existsByPhone(registerRequest.getPhone())) {
            throw new BadRequestException("Phone number already registered");
        }

        // Create new user
        User user = User.builder()
                .username(registerRequest.getUsername())
                .email(registerRequest.getEmail())
                .phone(registerRequest.getPhone())
                .passwordHash(passwordEncoder.encode(registerRequest.getPassword()))
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .deliveryAddress(registerRequest.getDeliveryAddress())
                .city(registerRequest.getCity())
                .postalCode(registerRequest.getPostalCode())
                .role(User.UserRole.CUSTOMER)
                .status(User.UserStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());

        return generateAuthResponse(savedUser);
    }

    /**
     * Authenticate user and generate tokens
     */
    public AuthResponse loginUser(String email, String password) {
        log.info("Attempting login for user: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        // Verify password
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        // Check if account is active
        if (user.getStatus() == User.UserStatus.SUSPENDED) {
            throw new UnauthorizedException("Your account has been suspended");
        }

        if (user.getStatus() == User.UserStatus.INACTIVE) {
            throw new UnauthorizedException("Your account is inactive");
        }

        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        log.info("User {} logged in successfully", email);
        return generateAuthResponse(user);
    }

    /**
     * Get user by ID
     */
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    /**
     * Get user by email
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    /**
     * Generate authentication response with tokens
     */
    private AuthResponse generateAuthResponse(User user) {
        String displayName = buildDisplayName(user);
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("role", user.getRole().name());
        claims.put("email", user.getEmail());
        claims.put("name", displayName);

        // #region agent log
        agentDebugLog("H4", "UserService.generateAuthResponse", "generating tokens after register/login",
                java.util.Map.of("userId", user.getId(), "emailPresent", user.getEmail() != null));
        // #endregion
        String accessToken = jwtUtils.generateAccessToken(user.getEmail(), claims);
        String refreshToken = jwtUtils.generateRefreshToken(user.getEmail());
        // #region agent log
        agentDebugLog("H4", "UserService.generateAuthResponse", "tokens generated successfully",
                java.util.Map.of("accessTokenLength", accessToken != null ? accessToken.length() : 0));
        // #endregion

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtConfig.getExpiration() / 1000)
                .user(toUserResponse(user))
                .build();
    }

    private String buildDisplayName(User user) {
        if (user.getFirstName() != null && !user.getFirstName().isBlank()) {
            String last = user.getLastName() != null ? user.getLastName() : "";
            return (user.getFirstName() + " " + last).trim();
        }
        return user.getUsername();
    }

    /**
     * Refresh access token using refresh token
     */
    public AuthResponse refreshToken(String refreshToken) {
        jwtUtils.validateRefreshToken(refreshToken);
        String email = jwtUtils.getEmailFromToken(refreshToken);
        User user = getUserByEmail(email);
        log.info("Refreshing token for user: {}", email);
        return generateAuthResponse(user);
    }

    /**
     * Get currently authenticated user from security context
     */
    public AuthResponse.UserResponse getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = getUserByEmail(email);
        return toUserResponse(user);
    }

    private AuthResponse.UserResponse toUserResponse(User user) {
        return AuthResponse.UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .deliveryAddress(user.getDeliveryAddress())
                .city(user.getCity())
                .postalCode(user.getPostalCode())
                .build();
    }

    /**
     * Verify JWT token
     */
    public boolean verifyToken(String token) {
        return jwtUtils.validateToken(token);
    }

    /**
     * Get email from token
     */
    public String getEmailFromToken(String token) {
        return jwtUtils.getEmailFromToken(token);
    }

    /**
     * Create an admin user (used for initialization)
     */
    public User createAdminUser(String email, String password, String firstName, String lastName) {
        // Check if admin already exists
        if (userRepository.existsByEmail(email)) {
            log.info("Admin user with email {} already exists", email);
            return userRepository.findByEmail(email).get();
        }

        User admin = User.builder()
                .username("admin")
                .email(email)
                .phone("+9876543210")
                .passwordHash(passwordEncoder.encode(password))
                .firstName(firstName)
                .lastName(lastName)
                .role(User.UserRole.ADMIN)
                .status(User.UserStatus.ACTIVE)
                .build();

        User savedAdmin = userRepository.save(admin);
        log.info("Admin user created successfully with email: {}", email);
        return savedAdmin;
    }

    // #region agent log
    private static void agentDebugLog(String hypothesisId, String location, String message, Map<String, Object> data) {
        try {
            String json = String.format(
                    "{\"sessionId\":\"e98a13\",\"hypothesisId\":\"%s\",\"location\":\"%s\",\"message\":\"%s\",\"data\":%s,\"timestamp\":%d}%n",
                    hypothesisId, location, message.replace("\"", "'"),
                    data.toString().replace('=', ':'),
                    System.currentTimeMillis());
            Files.writeString(Path.of("debug-e98a13.log"), json, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception ignored) {
        }
    }
    // #endregion
}
