package com.fruitbox.fruit.security;

import com.fruitbox.fruit.config.JwtConfig;
import com.fruitbox.fruit.exception.UnauthorizedException;

import static com.fruitbox.fruit.util.Constants.JWT_CLAIM_TOKEN_TYPE;
import static com.fruitbox.fruit.util.Constants.JWT_TOKEN_TYPE_ACCESS;
import static com.fruitbox.fruit.util.Constants.JWT_TOKEN_TYPE_REFRESH;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class JwtUtils {

    private final JwtConfig jwtConfig;
    private final SecretKey key;

    public JwtUtils(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
        byte[] rawBytes = jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8);
        // #region agent log
        agentDebugLog("H1", "JwtUtils.<init>", "raw secret key size before derivation",
                Map.of("rawByteLength", rawBytes.length, "rawBitLength", rawBytes.length * 8L,
                        "hs512MinBits", 512, "belowMinimum", rawBytes.length < 64));
        // #endregion
        byte[] keyBytes = deriveHs512KeyBytes(rawBytes);
        // #region agent log
        agentDebugLog("H2", "JwtUtils.<init>", "derived key size after SHA-512 if needed",
                Map.of("derivedByteLength", keyBytes.length, "derivedBitLength", keyBytes.length * 8L));
        // #endregion
        this.key = Keys.hmacShaKeyFor(keyBytes);
        // #region agent log
        agentDebugLog("H3", "JwtUtils.<init>", "SecretKey created successfully",
                Map.of("algorithm", key.getAlgorithm()));
        // #endregion
    }

    /**
     * HS512 requires >= 512 bits (64 bytes). Hash shorter secrets with SHA-512 for a stable 64-byte key.
     */
    private static byte[] deriveHs512KeyBytes(byte[] rawSecret) {
        if (rawSecret.length >= 64) {
            return rawSecret;
        }
        try {
            return MessageDigest.getInstance("SHA-512").digest(rawSecret);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to derive JWT signing key", e);
        }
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

    /**
     * Generate JWT access token
     */
    public String generateAccessToken(String email, Map<String, Object> additionalClaims) {
        Map<String, Object> claims = new HashMap<>(additionalClaims);
        claims.put(JWT_CLAIM_TOKEN_TYPE, JWT_TOKEN_TYPE_ACCESS);
        return generateToken(email, claims, jwtConfig.getExpiration());
    }

    /**
     * Generate JWT access token (no extra claims)
     */
    public String generateToken(String email) {
        return generateAccessToken(email, new HashMap<>());
    }

    /**
     * Generate JWT token with claims
     */
    public String generateToken(String email, Map<String, Object> additionalClaims) {
        return generateToken(email, additionalClaims, jwtConfig.getExpiration());
    }

    /**
     * Generate JWT token with custom expiration
     */
    public String generateToken(String email, Map<String, Object> additionalClaims, long expirationMs) {
        Map<String, Object> claims = new HashMap<>(additionalClaims);
        return createToken(claims, email, expirationMs);
    }

    /**
     * Generate refresh token
     */
    public String generateRefreshToken(String email) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(JWT_CLAIM_TOKEN_TYPE, JWT_TOKEN_TYPE_REFRESH);
        return generateToken(email, claims, jwtConfig.getRefreshExpiration());
    }

    public String getTokenType(String token) {
        return getClaim(token, claims -> (String) claims.get(JWT_CLAIM_TOKEN_TYPE));
    }

    public boolean isAccessToken(String token) {
        return JWT_TOKEN_TYPE_ACCESS.equals(getTokenType(token));
    }

    public boolean isRefreshToken(String token) {
        return JWT_TOKEN_TYPE_REFRESH.equals(getTokenType(token));
    }

    public void validateAccessToken(String token) {
        if (!validateToken(token) || !isAccessToken(token)) {
            throw new UnauthorizedException("Invalid or expired access token");
        }
    }

    public void validateRefreshToken(String token) {
        if (!validateToken(token) || !isRefreshToken(token)) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }
    }

    /**
     * Create token with claims
     */
    private String createToken(Map<String, Object> claims, String subject, long expirationMs) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expirationDate)
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * Get email from token
     */
    public String getEmailFromToken(String token) {
        return getClaim(token, Claims::getSubject);
    }

    /**
     * Get claim from token
     */
    public <T> T getClaim(String token, java.util.function.Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Get all claims from token
     */
    private Claims getAllClaimsFromToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            log.warn("JWT token is expired");
            throw e;
        } catch (UnsupportedJwtException e) {
            log.warn("JWT token is unsupported");
            throw e;
        } catch (MalformedJwtException e) {
            log.warn("Invalid JWT token");
            throw e;
        } catch (SignatureException e) {
            log.warn("Invalid JWT signature");
            throw e;
        } catch (IllegalArgumentException e) {
            log.warn("JWT claims string is empty");
            throw e;
        }
    }

    /**
     * Validate JWT token
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (MalformedJwtException ex) {
            log.error("Invalid JWT token: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            log.error("Expired JWT token: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.error("Unsupported JWT token: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.error("JWT claims string is empty: {}", ex.getMessage());
        }
        return false;
    }

    /**
     * Check if token is expired
     */
    public boolean isTokenExpired(String token) {
        try {
            Date expiration = getClaim(token, Claims::getExpiration);
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }

    /**
     * Get remaining time in token (milliseconds)
     */
    public long getExpirationTimeFromToken(String token) {
        try {
            Date expiration = getClaim(token, Claims::getExpiration);
            return expiration.getTime() - new Date().getTime();
        } catch (ExpiredJwtException e) {
            return 0;
        }
    }
}