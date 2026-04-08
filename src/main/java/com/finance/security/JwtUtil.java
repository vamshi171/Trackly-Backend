package com.finance.security;

import com.finance.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private final static String SECRET = "mysecretkeymysecretkeymysecretkey";
    private final static Key key = Keys.hmacShaKeyFor(SECRET.getBytes());
    private final static long EXPIRATION_TIME = 86400000; // 1 day in milliseconds

    // 🔥 Generate token WITH ROLE (v2)
    public static String generateToken(User user) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("role", user.getRole().toString())  // 🔥 INCLUDE ROLE IN TOKEN
                .claim("userId", user.getId())             // 🔥 INCLUDE USER ID
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key)
                .compact();
    }

    // ✅ Extract username
    public static String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    // 🔥 Extract role from token
    public static String extractRole(String token) {
        return (String) extractClaims(token).get("role");
    }

    // 🔥 Extract userId from token
    public static Long extractUserId(String token) {
        Object userId = extractClaims(token).get("userId");
        if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        }
        return (Long) userId;
    }

    // ✅ Validate token
    public boolean validateToken(String token) {
        try {
            extractClaims(token); // will throw exception if invalid
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // ✅ Extract claims
    private static Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}