package com.employee_management.security;

import com.employee_management.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
    }

    // This method generates a JWT token for a user
    public String generateToken(User user) {

        // Get current date and time
        Date now = new Date();

        // Start creating JWT token
        return Jwts.builder()

                // Store user's email as token subject
                .subject(user.getEmail())

                // Store user's role inside JWT payload
                .claim("role", user.getRole().name())

                // Store when the token was created
                .issuedAt(now)

                // Set token expiration time
                .expiration(new Date(now.getTime() + expiration))

                // Sign the token using secret key
                .signWith(getSigningKey())

                // Generate final JWT token as String
                .compact();
    }
    // Extract username (email) from JWT token
    public String extractUsername(String token) {

        // Start JWT parser to read the token
        return Jwts.parser()

                // Verify token using the secret key
                .verifyWith(getSigningKey())

                // Prepare the parser
                .build()

                // Read and validate the JWT token
                .parseSignedClaims(token)

                // Get user information from token
                .getPayload()

                // Extract email (subject) from token
                .getSubject();
    }
    // Check whether JWT token is valid for the given user
    public boolean isTokenValid(String token, UserDetails userDetails) {

        try {

            // Extract email/username from JWT token
            String username = extractUsername(token);

            // Check two conditions:
            // 1. Token username must match the database user's username
            // 2. Token must not be expired
            return username.equals(userDetails.getUsername())
                    && !isTokenExpired(token);

        } catch (Exception ex) {

            // If token is invalid, expired, or any error occurs,
            // return false
            return false;
        }
    }

    // Checks whether the JWT token has expired
    private boolean isTokenExpired(String token) {

        // Start JWT parser to read the token
        return Jwts.parser()

                // Verify token signature using the secret key
                .verifyWith(getSigningKey())

                // Prepare the JWT parser
                .build()

                // Parse and validate the JWT token
                .parseSignedClaims(token)

                // Get the token's payload (claims)
                .getPayload()

                // Get the expiration date stored in the token
                .getExpiration()

                // Compare expiration date with current date
                // Returns true if token expiration date is before current time
                .before(new Date());
    }

}
