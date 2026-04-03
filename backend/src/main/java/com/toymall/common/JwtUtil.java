package com.toymall.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration}")
    private Long expiration;
    
    @Value("${jwt.admin-expiration}")
    private Long adminExpiration;
    
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    
    public String generateToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        return createToken(claims, username, expiration);
    }
    
    public String generateAdminToken(Long adminId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("adminId", adminId);
        claims.put("username", username);
        claims.put("isAdmin", true);
        return createToken(claims, username, adminExpiration);
    }

    public String generateSellerToken(Long sellerUserId, Long sellerId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sellerUserId", sellerUserId);
        claims.put("sellerId", sellerId);
        claims.put("username", username);
        claims.put("isSeller", true);
        return createToken(claims, username, adminExpiration);
    }
    
    private String createToken(Map<String, Object> claims, String subject, Long expiration) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }
    
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return claims.get("userId", Long.class);
    }
    
    public Long getAdminId(String token) {
        Claims claims = parseToken(token);
        return claims.get("adminId", Long.class);
    }
    
    public String getUsername(String token) {
        Claims claims = parseToken(token);
        return claims.getSubject();
    }
    
    public boolean isAdminToken(String token) {
        try {
            Claims claims = parseToken(token);
            return Boolean.TRUE.equals(claims.get("isAdmin", Boolean.class));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isSellerToken(String token) {
        try {
            Claims claims = parseToken(token);
            return Boolean.TRUE.equals(claims.get("isSeller", Boolean.class));
        } catch (Exception e) {
            return false;
        }
    }

    public Long getSellerUserId(String token) {
        Claims claims = parseToken(token);
        return claims.get("sellerUserId", Long.class);
    }

    public Long getSellerId(String token) {
        Claims claims = parseToken(token);
        return claims.get("sellerId", Long.class);
    }
    
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
    
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }
}
