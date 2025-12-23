# API Specifications

This document describes the REST API endpoints for all services in the Masai Assignment microservices system.

---

## API Gateway

Acts as the entry point for all requests. Forwards requests to downstream services and enforces JWT authentication and role-based access.

---

## Event Service

### POST /events
- **Description:** Create a new transaction event (credit/debit)
- **Request Body:**
  ```json
  {
    "eventId": "string",
    "accountId": "string",
    "type": "credit" | "debit",
    "amount": number,
    "timestamp": number
  }
  ```
- **Responses:**
  - 201 Created: Event accepted
  - 400 Bad Request: Invalid payload or event type

---

## Shadow Ledger System

### GET /accounts/{accountId}/shadow-balance
- **Description:** Get the current shadow balance and last event for an account
- **Path Parameter:**
  - `accountId`: string
- **Response:**
  ```json
  {
    "accountId": "string",
    "balance": number,
    "lastEvent": "string"
  }
  ```
- **Responses:**
  - 200 OK: Success

---

## Drift Correction Service

### POST /drift-check
- **Description:** Check for drift between CBS and shadow ledger balances
- **Request Body:**
  ```json
  [
    { "accountId": "string", "reportedBalance": number }
  ]
  ```
- **Responses:**
  - 200 OK: Drift check processed

### POST /correct/{accountId}
- **Description:** Manually correct an account's balance
- **Path Parameter:**
  - `accountId`: string
- **Request Body:**
  ```json
  {
    "type": "credit" | "debit",
    "amount": number
  }
  ```
- **Responses:**
  - 200 OK: Correction event sent

---

## Authentication
- All endpoints (except /actuator) require a JWT Bearer token in the `Authorization` header.
- Roles: USER, AUDITOR, ADMIN (see API Gateway for access control).

---

For more details, see the README.md in each service folder.

