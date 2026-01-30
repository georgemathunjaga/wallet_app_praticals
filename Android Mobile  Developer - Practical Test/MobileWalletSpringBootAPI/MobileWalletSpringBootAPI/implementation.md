# API Consumption Guide (Android Mobile Wallet)

This document describes how the Android app should consume the Spring Boot API endpoints in this repository.

## Base URL

The application is configured with:

- server.port = `8092`
- server.servlet.context-path = `/springboot-rest-api`

So the default base URL is:

- `http://localhost:8092/springboot-rest-api`

In Postman this maps to:

- `{{BASE_URL}} = http://localhost:8092/springboot-rest-api`

## Common Request/Response Notes

### Content Type

All requests should send:

- `Content-Type: application/json`

### Error Responses

Errors are returned as an `ErrorDetails` object:

```json
{
  "timestamp": "2026-01-30T06:00:00.000+00:00",
  "message": "...",
  "details": "uri=/springboot-rest-api/api/v1/..."
}
```

Typical status codes you should handle in the Android client:

- `200 OK`
  - Successful requests.
- `400 Bad Request`
  - Validation failure (missing/blank fields, amount <= 0)
  - Malformed JSON
- `401 Unauthorized`
  - Login invalid PIN
  - Send-money customerId does not own sender account
- `404 Not Found`
  - Customer or account not found
- `500 Internal Server Error`
  - Unexpected server error

### Networking recommendations (Android)

- Use Retrofit/OkHttp (or Ktor) with a single configured `baseUrl`.
- Parse non-2xx responses and display a user-friendly message.
  - Prefer showing `ErrorDetails.message` to the user when available.
- Never call networking from composables; do it in Repository/ViewModel.

---

## 1) Login

### Endpoint

- `POST /api/v1/customers/login`

### Request body

```json
{
  "customerId": "CUST1001",
  "pin": "1234"
}
```

### Success response (200)

```json
{
  "customerName": "John1001 Doe1001",
  "customerId": "CUST1001",
  "email": "johndoe1001@gmail.com",
  "accountNo": "ACT1001",
  "balance": 30000.0
}
```

### Failure cases

- `404` if customer does not exist.
- `401` if PIN is incorrect.
- `400` if `customerId` or `pin` is blank.

### Android usage

- Persist the returned profile fields needed for Home/Profile.
  - Suggested keys in DataStore:
    - `customerId`, `customerName`, `email`, `accountNo`
- Display a loading state while request is running.

---

## 2) Check Balance

### Endpoint

- `POST /api/v1/accounts/balance`

### Request body

```json
{
  "customerId": "CUST1001"
}
```

### Success response (200)

```json
{
  "balance": 30000.0,
  "accountNo": "ACT1001"
}
```

### Failure cases

- `404` if account does not exist for customer.
- `400` if `customerId` is blank.

### Android usage

- Use the saved `customerId` from login.
- Show in dialog/bottom sheet.

---

## 3) Server Statement (Last 100 transactions)

### Endpoint

- `POST /api/v1/transactions/last-100-transactions`

### Request body

```json
{
  "customerId": "CUST1001"
}
```

### Success response (200)

Returns an array of transactions:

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

Notes:

- Seeded transactions may have `createdAt = null`.
- Ordering is by most recent `id` descending.

### Failure cases

- `404` if the customer account does not exist.
- `400` if `customerId` is blank.

### Android usage

- This list reflects server-side transactions only.
- Compute the total amount summary client-side.

---

## 4) Send Money

### Endpoint

- `POST /api/v1/transactions/send-money`

### Request body

```json
{
  "customerId": "CUST1001",
  "accountFrom": "ACT1001",
  "accountTo": "ACT1002",
  "amount": 5000
}
```

### Success response (200)

```json
{
  "response_status": true,
  "response_message": "Transaction Successful"
}
```

### Failure responses

Business-rule failures are returned as JSON objects (for compatibility with the Postman collection):

- Same source/destination

```json
{
  "response_status": false,
  "response_message": "Account From and Account To cannot be the same"
}
```

- Insufficient funds

```json
{
  "response_status": false,
  "response_message": "Insufficient funds"
}
```

- Invalid customerId for sender account

```json
{
  "response_status": false,
  "response_message": "Invalid customerId for sender account"
}
```

Other failures:

- `404` if either account is not found.
- `400` if validation fails (`amount` must be > 0, required fields must be present).

### Android usage (required by the practical)

- Always write a local transaction to Room first (QUEUE).
- Enqueue a WorkManager job (network constraint) that calls this API and updates local status:
  - `QUEUED` -> `SYNCING` -> `SYNCED` or `FAILED`
- On `FAILED`, store:
  - `lastError`
  - attempt count

---

## Sample cURL Commands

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
