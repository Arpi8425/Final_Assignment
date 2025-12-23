# Event Service

A Spring Boot microservice for processing and publishing transaction events to Kafka, and persisting them in a PostgreSQL database.

## Features
- REST API to receive transaction events (credit/debit)
- Validates and persists events to PostgreSQL
- Publishes events to a Kafka topic (`transactions.raw`)
- Global exception handling for validation and data errors

## Tech Stack
- Java 21
- Spring Boot 3.2
- Spring Data JPA
- Spring Kafka
- PostgreSQL
- Apache Kafka

## Project Structure
```
src/main/java/com/bank/eventservice/
├── EventServiceApplication.java         # Main Spring Boot application
├── controller/
│   └── EventController.java             # REST controller for event API
├── exception/
│   ├── GlobalExceptionHandler.java      # Handles exceptions globally
│   └── ValidationException.java         # Custom validation exception
├── kafka/
│   └── KafkaProducerConfig.java         # Kafka producer configuration
├── model/
│   └── TransactionEvent.java            # Entity/model for transaction events
├── repository/
│   └── EventRepository.java             # JPA repository for events
└── service/
    └── EventProcessingService.java      # Business logic for processing events
```

## Flow Overview
1. **API Call**: Client sends a POST request to `/events` with a transaction event payload.
2. **Validation**: `EventController` validates the request body using annotations in `TransactionEvent`.
3. **Processing**: `EventProcessingService` checks event type, saves the event to the database, and publishes it to Kafka.
4. **Persistence**: `EventRepository` (Spring Data JPA) persists the event in PostgreSQL.
5. **Kafka Publishing**: Event is sent to the `transactions.raw` topic using `KafkaTemplate`.
6. **Error Handling**: Any validation or data errors are handled by `GlobalExceptionHandler` and returned as structured error responses.

## Configuration
- **Database**: Set in `src/main/resources/application.yml` (default: PostgreSQL on localhost)
- **Kafka**: Configured for localhost:9092

## Running the Service
1. Ensure PostgreSQL and Kafka are running locally.
2. Update `application.yml` with your DB credentials if needed.
3. Build and run:
   ```sh
   ./gradlew bootRun
   ```
4. Test the API (example using `curl`):
   ```sh
   curl -X POST http://localhost:8081/events \
     -H 'Content-Type: application/json' \
     -d '{
       "eventId": "evt1",
       "accountId": "acc123",
       "type": "credit",
       "amount": 100.0,
       "timestamp": 1700000000000
     }'
   ```

## License
MIT

