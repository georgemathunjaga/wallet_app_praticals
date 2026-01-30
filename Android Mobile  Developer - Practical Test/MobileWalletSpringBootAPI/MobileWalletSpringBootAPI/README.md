# Mobile Wallet Spring Boot API

A Spring Boot REST API for a simple mobile wallet service. Provides endpoints for customer login, balance checks, transaction history, and sending money. Uses H2 in-memory database with seed data for quick testing.

## Table of Contents

- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Running the Application](#running-the-application)
- [API Endpoints](#api-endpoints)
- [Postman Collection](#postman-collection)
- [Database](#database)
- [Testing](#testing)
- [Assumptions & Limitations](#assumptions--limitations)
- [Next Steps](#next-steps)

## Prerequisites

- Java 17 or higher
- Maven 3.6+ (or use your IDE’s Maven integration)
- A terminal or command prompt

## Quick Start

1. Clone this repository
2. Install Maven (if not already installed) and add it to PATH
3. From the project root, run:
   ```bash
   mvn spring-boot:run
   ```
4. The API will be available at:
   ```
   http://localhost:8092/springboot-rest-api
   ```

## Running the Application

### Using Maven

```bash
# Run tests
mvn test

# Start the application
mvn spring-boot:run
```

### Using an IDE

- Import the project as a Maven project
- Run the `Application` main class
- Or use your IDE’s Maven integration to run `spring-boot:run`

### Verify Startup

You should see output similar to:

```
Started Application in X.XXX seconds (JVM running for X.XXX)
```

The H2 console is enabled at:
```
http://localhost:8092/springboot-rest-api/h2-console
```

JDBC URL for H2 console:
```
jdbc:h2:mem:mobilewallet
```

## API Endpoints

All endpoints accept and return JSON. The base path is `/api/v1`.

### 1. Customer Login

- **POST** `/api/v1/customers/login`
- **Request:**
  ```json
  {
    "customerId": "CUST1001",
    "pin": "1234"
  }
  ```
- **Success (200):**
  ```json
  {
    "customerName": "John1001 Doe1001",
    "customerId": "CUST1001",
    "email": "johndoe1001@gmail.com",
    "accountNo": "ACT1001",
    "balance": 30000.0
  }
  ```
- **Errors:**
  - `404` if customer does not exist
  - `401` if PIN is incorrect
  - `400` if request is invalid

### 2. Check Balance

- **POST** `/api/v1/accounts/balance`
- **Request:**
  ```json
  {
    "customerId": "CUST1001"
  }
  ```
- **Success (200):**
  ```json
  {
    "balance": 30000.0,
    "accountNo": "ACT1001"
  }
  ```
- **Errors:**
  - `404` if account does not exist
  - `400` if request is invalid

### 3. Last 100 Transactions

- **POST** `/api/v1/transactions/last-100-transactions`
- **Request:**
  ```json
  {
    "customerId": "CUST1001"
  }
  ```
- **Success (200):**
  ```json
  [
    {
      "id": 123,
      "transactionId": "TRN1122",
      "customerId": "CUST1001",
      "accountNo": "ACT1001",
      "amount": 300.0,
      "balance": 7500.0,
      "transactionType": "CDP",
      "debitOrCredit": "Credit",
      "createdAt": null
    }
  ]
  ```
- **Errors:**
  - `404` if customer account does not exist
  - `400` if request is invalid

### 4. Send Money

- **POST** `/api/v1/transactions/send-money`
- **Request:**
  ```json
  {
    "customerId": "CUST1001",
    "accountFrom": "ACT1001",
    "accountTo": "ACT1002",
    "amount": 5000
  }
  ```
- **Success (200):**
  ```json
  {
    "response_status": true,
    "response_message": "Transaction Successful"
  }
  ```
- **Errors:**
  - `400` if validation fails (same account, insufficient funds, etc.)
  - `401` if customerId does not own sender account
  - `404` if either account is not found

## Postman Collection

A Postman collection is provided in the parent directory:
```
REST API.postman_collection.json
```

### Using the Collection

1. Import the collection into Postman
2. Set the `BASE_URL` environment variable to:
   ```
   http://localhost:8092/springboot-rest-api
   ```
3. Run the collection to verify all endpoints

### Sample Requests

Login:
```bash
curl -X POST "http://localhost:8092/springboot-rest-api/api/v1/customers/login" \
  -H "Content-Type: application/json" \
  -d '{"customerId":"CUST1001","pin":"1234"}'
```

Balance:
```bash
curl -X POST "http://localhost:8092/springboot-rest-api/api/v1/accounts/balance" \
  -H "Content-Type: application/json" \
  -d '{"customerId":"CUST1001"}'
```

Last 100 transactions:
```bash
curl -X POST "http://localhost:8092/springboot-rest-api/api/v1/transactions/last-100-transactions" \
  -H "Content-Type: application/json" \
  -d '{"customerId":"CUST1001"}'
```

Send money:
```bash
curl -X POST "http://localhost:8092/springboot-rest-api/api/v1/transactions/send-money" \
  -H "Content-Type: application/json" \
  -d '{"customerId":"CUST1001","accountFrom":"ACT1001","accountTo":"ACT1002","amount":5000}'
```

## Database

### H2 In-Memory Database

- **Type:** In-memory H2
- **JDBC URL:** `jdbc:h2:mem:mobilewallet`
- **Console:** Available at `/h2-console`
- **Schema:** Created automatically on startup
- **Seed Data:** Loaded from `src/main/resources/data.sql`

### Seed Data

The application starts with:
- 1500 customers (CUST1001 to CUST1500)
- Corresponding accounts (ACT1001 to ACT1500)
- Sample transactions (TRN1122 to TRN1499)

All customers use PIN `1234` for testing.

## Testing

### Run Tests

```bash
mvn test
```

### Test Coverage

- Unit tests for repositories and services
- Integration tests for controllers
- Validation and error handling tests

Note: Tests require Maven to be installed and available on PATH.

## Assumptions & Limitations

### Assumptions

- All customers use the same PIN (`1234`) for testing
- No registration endpoint is required (customers are pre-seeded)
- Transactions are atomic (balance updates and transaction records in one DB transaction)
- Client-side app will handle offline queuing and sync with WorkManager

### Limitations

- No authentication token/session management (simple PIN-based login)
- No pagination for transactions (returns up to 100)
- No transaction rollback on client-side failures
- H2 database is in-memory (data resets on restart)

## Next Steps

If more time were available, the following improvements could be made:

1. **Security**
   - Add JWT-based authentication
   - Implement proper password hashing
   - Add rate limiting and input sanitization

2. **Features**
   - Add customer registration endpoint
   - Implement transaction pagination
   - Add transaction history filtering
   - Implement account-to-account transfer limits

3. **Infrastructure**
   - Replace H2 with PostgreSQL/MySQL
   - Add database migrations (Flyway/Liquibase)
   - Implement proper logging and monitoring

4. **Testing**
   - Add comprehensive integration tests
   - Add contract tests with Postman/Newman
   - Add performance tests

## Documentation

- See `implementation.md` for detailed API consumption guidance for the Android app
- API documentation can be generated with SpringDoc OpenAPI (not included in this minimal setup)

## License

This project is provided as-is for interview/practical test purposes.
