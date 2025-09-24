package com.example.ClubExpenseManager.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class JWTUtil {
    private final Key key;
    private final long tokenExpirationMinutes;
    private final long refreshTokenExpirationMinutes;

    public JWTUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.token.expiration.minutes}") long tokenExpirationMinutes,
            @Value("${jwt.refresh-token.expiration.days}") long refreshTokenExpirationDays
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.tokenExpirationMinutes = tokenExpirationMinutes;
        this.refreshTokenExpirationMinutes = refreshTokenExpirationDays * 24 * 60; // convert days to minutes
    }

    // Generate JWT token
    public String generateToken(String username, Set<String> roles, long expiryMinutes){

        String rolesString = String.join(",", roles);

        return Jwts.builder()
                .setSubject(username)
                .claim("roles", rolesString)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + tokenExpirationMinutes*60*1000)) // in milliseconds
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // To authenticate token while accessing resources
    public String validateAndExtractUsername(String token) {
        try {
            Jws<Claims> claimsJws = Jwts.parserBuilder()
                    .setSigningKey(key)  // Use the internal key
                    .build()
                    .parseClaimsJws(token); // validates signature and expiry

            return claimsJws.getBody().getSubject();
        } catch (JwtException e) {
            // Token is invalid, expired, or tampered
            return null;
        }
    }

    // To extract roles of the particular user from JWT
    public Set<GrantedAuthority> getRolesFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        String rolesString = claims.get("roles", String.class);
        if (rolesString == null || rolesString.isEmpty()) {
            return Collections.emptySet();
        }

        return Arrays.stream(rolesString.split(","))
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
    }


}
