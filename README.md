# Masai Assignment: Microservices Banking System

This project is a microservices-based banking system designed for evaluation and learning purposes. It demonstrates a modern event-driven architecture using Java, Spring Boot, Kafka, PostgreSQL, and Docker. The system is composed of four main services:

- **API Gateway**
- **Event Service**
- **Shadow Ledger System**
- **Drift Correction Service**

## Architecture Overview

```
[Client]
   |
   v
[API Gateway] <----> [Event Service] <----> [Kafka] <----> [Shadow Ledger System]
   |                                                        ^
   |                                                        |
   +--------------------------> [Drift Correction Service] --+
```

- **API Gateway**: Handles routing, authentication, and authorization for all incoming requests.
- **Event Service**: Processes and publishes transaction events to Kafka, and persists them in PostgreSQL.
- **Shadow Ledger System**: Consumes transaction events from Kafka, maintains an immutable ledger, and exposes account balance APIs.
- **Drift Correction Service**: Detects and corrects balance drift between the core banking system and the shadow ledger, publishing correction events to Kafka.

## Service Summaries

### 1. API Gateway
- **Purpose**: Entry point for all client requests. Handles JWT authentication and role-based authorization.
- **Tech Stack**: Java 21, Spring Boot 3.2, Spring Cloud Gateway, Spring Security, JJWT
- **Key Features**:
  - JWT validation and role-based access
  - Proxies requests to downstream services
  - Configurable routes for events, accounts, and drift correction

### 2. Event Service
- **Purpose**: Receives, validates, and persists transaction events; publishes them to Kafka.
- **Tech Stack**: Java 21, Spring Boot 3.2, Spring Data JPA, Spring Kafka, PostgreSQL, Kafka
- **Key Features**:
  - REST API for transaction events
  - Validation and error handling
  - Kafka publishing and PostgreSQL persistence

### 3. Shadow Ledger System
- **Purpose**: Maintains a shadow ledger using event sourcing. Consumes events from Kafka and exposes account balances.
- **Tech Stack**: Java, Spring Boot, Spring Data JPA, Spring Kafka, PostgreSQL, Docker Compose
- **Key Features**:
  - Immutable ledger entries
  - Idempotent event processing
  - REST API for account balances
  - Docker Compose for local development

### 4. Drift Correction Service
- **Purpose**: Detects and corrects balance drift between CBS and the shadow ledger. Publishes correction events to Kafka.
- **Tech Stack**: Java, Spring Boot, Spring Data JPA, Spring Kafka, PostgreSQL, Kafka
- **Key Features**:
  - Drift detection and correction
  - Manual correction via REST API
  - Health and drift-check endpoints

## Prerequisites
- Java 21+
- Docker & Docker Compose
- Kafka & Zookeeper
- PostgreSQL
- Gradle (wrapper included)

## Setup & Running Instructions

1. **Clone the Repository**
   ```sh
   git clone <your-repo-url>
   cd Masai_Assignment
   ```

2. **Start Dependencies (Kafka, Zookeeper, PostgreSQL)**
   - Use the provided `docker-compose.yml` in `shadow-ledger-system/`:
     ```sh
     cd shadow-ledger-system
     docker-compose up -d
     cd ..
     ```

3. **Build and Run Each Service**
   - For each service (`api-gateway`, `event-service`, `shadow-ledger-system`, `drift-correction-service`):
     ```sh
     cd <service-folder>
     ./gradlew bootRun
     ```
   - Ensure each service is running on its configured port (see each service's README for details).

4. **Generate JWT Tokens (for API Gateway)**
   - Run the main method in `JwtTokenGenerator.java` in `api-gateway` to generate tokens for USER, AUDITOR, and ADMIN roles.

## Usage
- Use the API Gateway as the entry point for all requests.
- Authenticate using JWT tokens in the `Authorization` header.
- Interact with the system using the documented REST endpoints in each service's README.

## Notes
- All configuration files are located in each service's `src/main/resources/application.yml`.
- Downstream service URLs and ports are hardcoded in the API Gateway's route config.
- The system is for demonstration and evaluation; secrets and credentials are not production-ready.

## Authors
- HDFC Evaluation Assignment / Masai School

---

For detailed information, see the README in each service folder.

