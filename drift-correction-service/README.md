# Drift Correction Service

A Spring Boot microservice for detecting and correcting balance drift between a CBS (Core Banking System) and a shadow ledger. It uses Kafka for event-driven communication and PostgreSQL for persistence.

## Features
- Detects balance drift between CBS and shadow ledger.
- Publishes correction events to Kafka.
- Allows manual correction via REST API.
- Exposes health and drift-check endpoints.

## Technology Stack
- Java, Spring Boot
- Spring Data JPA
- Spring Kafka
- PostgreSQL
- Kafka

## Project Structure
- `controller/DriftController.java`: REST API endpoints for drift check and manual correction.
- `service/DriftService.java`: Business logic for drift detection and correction event publishing.
- `kafka/KafkaProducerConfig.java`: Kafka producer configuration for CorrectionEvent and TransactionEvent.
- `model/`: Data models for CBS balances, correction events, transaction events, etc.
- `repository/ShadowLedgerReadRepository.java`: JPA repository for reading shadow ledger balances.
- `resources/application.yml`: Configuration for server, database, Kafka, and logging.

## Main Flow
1. **Drift Detection**: 
   - Endpoint: `POST /drift-check`
   - Accepts a list of CBS balances.
   - Compares with shadow ledger balances from the database.
   - For any drift, creates a CorrectionEvent and publishes it to Kafka.

2. **Manual Correction**:
   - Endpoint: `POST /correct/{accountId}`
   - Accepts a correction type (credit/debit) and amount.
   - Publishes a TransactionEvent to Kafka for the specified account.

3. **Health Check**:
   - Endpoint: `GET /drift-check`
   - Returns a simple status message.

## Example API Usage

### Drift Check
```
POST /drift-check
Content-Type: application/json
[
  { "accountId": "123", "reportedBalance": 1000.0 },
  { "accountId": "456", "reportedBalance": 2000.0 }
]
```

### Manual Correction
```
POST /correct/123
Content-Type: application/json
{
  "type": "credit",
  "amount": 100.0
}
```

### Health Check
```
GET /drift-check
```

## Configuration
See `src/main/resources/application.yml` for database, Kafka, and server settings.

## Build & Run
```
./gradlew build
./gradlew bootRun
```

## Requirements
- Java 17+
- Kafka running on localhost:9092
- PostgreSQL running on localhost:5432, database `ledgerdb`

## License
MIT

