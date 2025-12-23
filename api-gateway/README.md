# API Gateway for HDFC Evaluation

This project is a Spring Cloud Gateway application that acts as an API gateway for a microservices-based banking system. It handles routing, authentication, and authorization for downstream services.

## Features
- **JWT Authentication & Authorization**: Validates JWT tokens and enforces role-based access to different routes.
- **Route Configuration**: Proxies requests to event, account, and drift services.
- **Spring Boot & Spring Cloud Gateway**: Built with modern Java and Spring ecosystem.

## Project Structure
- `ApiGatewayApplication.java`: Main entry point for the Spring Boot application.
- `config/GatewayRoutesConfig.java`: Defines gateway routes and applies JWT filter.
- `config/SecurityConfig.java`: Configures security (CSRF disabled, all exchanges permitted at gateway level).
- `filter/JwtAuthGatewayFilter.java`: Custom filter to validate JWT tokens and enforce role-based access.
- `util/JwtUtil.java`: Utility for parsing and validating JWT tokens.
- `util/JwtTokenGenerator.java`: Utility for generating JWT tokens for testing.
- `resources/application.yml`: Basic configuration (port, actuator endpoints).

## Route & Security Flow
1. **Incoming Request**: All requests (except `/actuator`) are intercepted by `JwtAuthGatewayFilter`.
2. **JWT Validation**: The filter checks for a Bearer token, parses it, and extracts the `role` claim.
3. **Role-Based Access**:
   - `/events/**`: Only accessible by `USER` role.
   - `/accounts/**`: Any valid token (role not restricted in filter).
   - `/drift-check` and `/correct/**`: Only accessible by `AUDITOR` and `ADMIN` roles respectively.
4. **Routing**: Requests are routed to the appropriate downstream service:
   - `http://localhost:8081` for event service
   - `http://localhost:8082` for shadow ledger (accounts)
   - `http://localhost:8083` for drift service

## How to Run
1. **Build & Start**:
   ```sh
   ./gradlew bootRun
   ```
2. **Generate JWT Tokens for Testing**:
   Run the main method in `JwtTokenGenerator.java` to print tokens for USER, AUDITOR, and ADMIN roles.
3. **Send Requests**:
   - Use the generated JWT as a Bearer token in the `Authorization` header.
   - Example (using curl):
     ```sh
     curl -H "Authorization: Bearer <TOKEN>" http://localhost:8080/events
     ```

## Dependencies
- Java 21
- Spring Boot 3.2.0
- Spring Cloud Gateway
- Spring Security
- JJWT (for JWT handling)

## Configuration
- See `src/main/resources/application.yml` for port and actuator settings.
- Downstream service URLs are hardcoded in `GatewayRoutesConfig.java`.

## Notes
- This gateway does not persist user or event data; it only proxies and secures requests.
- Make sure downstream services are running on the expected ports.
- The JWT secret is hardcoded for demonstration purposes.

---

**Author:** HDFC Evaluation Assignment

