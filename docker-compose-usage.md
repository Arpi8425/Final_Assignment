# docker-compose.yml Purpose and Usage

This file defines the local development and integration test environment for the Shadow Ledger System and related microservices. It is not intended for direct use in production or AWS deployment, but is essential for running the full stack on your local machine or in CI/CD pipelines.

## What does docker-compose.yml do?
- **Defines all required services:**
  - Zookeeper (for Kafka coordination)
  - Kafka (event broker)
  - Postgres (database)
  - api-gateway, event-service, shadow-ledger-service, drift-correction-service (your microservices)
- **Configures networking:** All containers are on the same Docker network for easy communication.
- **Maps ports:** Exposes service ports to your host (e.g., 8080 for API Gateway).
- **Sets environment variables:** Each service gets its DB/Kafka connection info via environment variables.
- **Handles dependencies:** Ensures services start in the correct order (e.g., event-service waits for Kafka and Postgres).
- **Creates persistent storage:** Uses Docker volumes for Postgres data.

## Why is this useful?
- **One command to start everything:**
  ```sh
  docker-compose up --build
  ```
- **Consistent environment:** Ensures all developers and CI/CD use the same stack.
- **Easy teardown:**
  ```sh
  docker-compose down -v
  ```

## Relation to AWS Deployment
- **Local only:** docker-compose.yml is for local/dev/test use. In AWS, you run containers individually (EC2, ECS, EKS) and connect to managed services (RDS, MSK, etc.).
- **Builds Docker images:** The same Dockerfiles are used for both local and AWS deployments.

---

**Summary:**
Use docker-compose.yml for local development and testing. For AWS, follow the steps in aws-deployment.md to build, push, and run containers in the cloud.

