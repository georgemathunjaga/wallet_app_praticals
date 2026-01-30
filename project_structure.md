# Project Structure

## Android App
- `app/src/main/java/com/example/mobile_wallet/`
  - `MainActivity.kt`: Compose navigation host (Login -> Home)
  - `screens/`: Home panels + sections
  - `viewModel/`: `LoginViewModel`, `HomeViewModel`
  - `uiState/`: UI state + intents
  - `widgets/`: reusable Compose widgets

## Practical Test API (Spring Boot)
- `Android Mobile  Developer - Practical Test/MobileWalletSpringBootAPI/`
  - Spring Boot REST endpoints (customers, accounts, transactions)
  - Postman collection in `Android Mobile  Developer - Practical Test/REST API.postman_collection.json`
