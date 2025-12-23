package com.bank.gateway.config;

import com.bank.gateway.filter.JwtAuthGatewayFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder,
                               JwtAuthGatewayFilter jwtFilter) {

        return builder.routes()

                .route("event-service", r ->
                        r.path("/events", "/events/**")
                                .filters(f -> f.filter(jwtFilter))
                                .uri("http://localhost:8081")
                )

                .route("shadow-ledger", r ->
                        r.path("/accounts/**")
                                .filters(f -> f.filter(jwtFilter))
                                .uri("http://localhost:8082")
                )

                .route("drift-service", r ->
                        r.path("/drift-check", "/correct/**")
                                .filters(f -> f.filter(jwtFilter))
                                .uri("http://localhost:8083")
                )

                .build();
    }
}
