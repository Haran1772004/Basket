package com.fruitbox.fruit.security;

import com.fruitbox.fruit.config.JwtConfig;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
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
        this.key = Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes());
    }

    /**
     * Generate JWT access token
     */
    public String generateToken(String email) {
        return generateToken(email, new HashMap<>(), jwtConfig.getExpiration());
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
        return generateToken(email, new HashMap<>(), jwtConfig.getRefreshExpiration());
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