package com.systemdesign;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
@AllArgsConstructor
public class JwtUtil {

    private JwtConfig jwtConfig;

    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtConfig.getJwtSecret());
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String username, String role) {
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 24))
                .signWith(getSignInKey())
                .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parser().verifyWith(getSignInKey()).build().parseSignedClaims(token).getPayload();
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return (String) extractClaims(token).get("role");
    }

    public boolean validateToken(String token) {
        try {
            // Parse and validate the token
            Claims claims = extractClaims(token);
            
            // Check if token is expired
            Date expirationDate = claims.getExpiration();
            if (expirationDate.before(new Date())) {
                return false; // Token is expired
            }
            
            // Check if token has a valid subject (username)
            String subject = claims.getSubject();
            if (subject == null || subject.trim().isEmpty()) {
                return false; // No valid subject
            }
            
            // Token is valid
            return true;
            
        } catch (Exception e) {
            // Any exception during parsing means invalid token
            // This includes malformed tokens, wrong signature, etc.
            return false;
        }
    }
}
