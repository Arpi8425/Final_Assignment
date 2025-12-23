# Shadow Ledger System

A Spring Boot microservice for maintaining a shadow ledger using event sourcing, Kafka, and PostgreSQL. It consumes transaction events, maintains an immutable ledger, and exposes REST APIs to query account balances.

## Folder Structure

- **src/main/java/com/bank/shadowledger/**
  - **ShadowLedgerApplication.java**: Main Spring Boot application entry point.
  - **controller/ShadowBalanceController.java**: REST API to fetch shadow balance for an account.
  - **service/LedgerService.java**: Business logic for applying events and calculating balances.
  - **repository/LedgerRepository.java**: JPA repository for ledger entries, with custom query for latest balance.
  - **consumer/TransactionConsumer.java**: Kafka consumer for transaction events.
  - **kafka/KafkaConsumerConfig.java**: Kafka consumer configuration.
  - **model/LedgerEntry.java**: JPA entity for ledger entries.
  - **model/TransactionEvent.java**: POJO for transaction events.
- **src/main/resources/application.yml**: Spring Boot and database configuration.
- **docker-compose.yml**: Starts Kafka, Zookeeper, and PostgreSQL for local development.

## Flow Overview

1. **Event Ingestion**: Transaction events are published to Kafka topics (`transactions.raw`, `transactions.corrections`).
2. **Consumption**: `TransactionConsumer` listens to these topics and passes events to `LedgerService`.
3. **Ledger Update**: `LedgerService` checks for duplicates, prevents negative balances, and saves immutable `LedgerEntry` records.
4. **Balance Query**: `ShadowBalanceController` exposes `/accounts/{accountId}/shadow-balance` to fetch the latest balance and last event for an account, using a custom SQL window function in `LedgerRepository`.

## Running Locally

1. **Start Dependencies**:
   ```sh
   docker-compose up -d
   ```
2. **Run the Application**:
   ```sh
   ./gradlew bootRun
   ```
3. **API Usage**:
   - POST transaction events to Kafka (`transactions.raw` or `transactions.corrections`).
   - GET `/accounts/{accountId}/shadow-balance` to fetch the current balance.

## Configuration
- **Database**: PostgreSQL (`ledgerdb`)
- **Kafka**: Local broker on `localhost:9092`
- **Ports**: Application runs on `8082`

## Notes
- Ensure containers are not already running with conflicting names before starting with Docker Compose.
- The system is idempotent and prevents negative balances.
- All ledger entries are immutable for auditability.

---

For further details, see the source code in each module.

