package com.bank.gateway.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtTokenGenerator {

    private static final String SECRET =
            "very-secret-key-for-hdfc-evaluation-1234567890";

    private static final SecretKey KEY =
            Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    public static String generateToken(String role) {

        return Jwts.builder()
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60 * 60 * 1000)) // 1 hour
                .signWith(KEY)
                .compact();
    }

    public static void main(String[] args) {
        System.out.println("USER TOKEN:");
        System.out.println(generateToken("USER"));

        System.out.println("\nAUDITOR TOKEN:");
        System.out.println(generateToken("AUDITOR"));

        System.out.println("\nADMIN TOKEN:");
        System.out.println(generateToken("ADMIN"));
    }
}
