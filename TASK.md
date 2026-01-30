# TASK

## Feature: Send Money (Offline Queue + Background Sync)

### Requirements
- Send Money form fields:
  - Account To
  - Amount
- Validate:
  - fields non-empty
  - amount > 0
- Always create a local transaction record in Room first (queue it):
  - clientTransactionId (UUID)
  - accountFrom
  - accountTo
  - amount
  - createdAt
  - syncStatus (QUEUED/SYNCING/SYNCED/FAILED)
  - failure handling: lastError + attemptCount
- Enqueue a background sync using WorkManager (network constraint).
  - Worker calls send-money API
  - updates local status and cached data (as applicable)
- UX:
  - after user taps Send: show “Queued for sync” and return to Home immediately
  - WorkManager runs immediately if online, otherwise later
- Manual retry:
  - if FAILED, user can Retry from Local Transactions

### Notes
- API endpoint (from included Postman collection):
  - POST /api/v1/transactions/send-money
  - body: { customerId, accountFrom, accountTo, amount }
