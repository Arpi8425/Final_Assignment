package com.bank.gateway.config;

import com.bank.gateway.filter.JwtAuthGatewayFilter;
import com.bank.gateway.util.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.server.ServerWebExchange;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@WebFluxTest
@Import({GatewayRoutesConfig.class, JwtAuthGatewayFilter.class})
class SecurityConfigTest {

    @Autowired
    private WebTestClient webTestClient;

    private String generateToken(String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject("testuser")
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60))
                .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                        "very-secret-key-for-hdfc-evaluation-1234567890".getBytes()), SignatureAlgorithm.HS256)
                .compact();
    }

    @Test
    void testUserRoleAccessEvents() {
        String token = generateToken("USER");
        webTestClient.get().uri("/events")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void testUserRoleForbiddenDriftCheck() {
        String token = generateToken("USER");
        webTestClient.get().uri("/drift-check")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void testAuditorRoleAccessDriftCheck() {
        String token = generateToken("AUDITOR");
        webTestClient.get().uri("/drift-check")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void testAdminRoleAccessCorrect() {
        String token = generateToken("ADMIN");
        webTestClient.get().uri("/correct/123")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void testInvalidToken() {
        webTestClient.get().uri("/events")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalidtoken")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void testNoToken() {
        webTestClient.get().uri("/events")
                .exchange()
                .expectStatus().isUnauthorized();
    }
}

