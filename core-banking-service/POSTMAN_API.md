# Core Banking Service — Postman API Testing Guide

Base URL: **`http://localhost:8083`**

> **Note:** Spring Security is temporarily disabled. Pass `X-Customer-Id` as an HTTP header where required.  
> For every `POST` request with a JSON body, add header: **`Content-Type: application/json`**.  
> Currency is always **`INR`**.

---

## Quick Endpoint Summary

| # | Method | Path | Headers | Description |
| :- | :- | :- | :- | :- |
| 1 | `POST` | `/api/accounts` | `X-Customer-Id` | Open a new `SAVINGS` or `CURRENT` account |
| 2 | `GET` | `/api/accounts` | `X-Customer-Id` | List all accounts for a customer |
| 3 | `GET` | `/api/accounts/{accountId}` | `X-Customer-Id` | Get one account (ownership checked) |
| 4 | `GET` | `/api/accounts/number/{accountNumber}` | *None* | Look up account by account number |
| 5 | `POST` | `/api/transfers/deposit` | *None* | Deposit INR (double-entry via `BF-SYSTEM-CASH`) |
| 6 | `POST` | `/api/transfers` | `X-Customer-Id` | Send money between two accounts |
| 7 | `GET` | `/api/transfers/{transferId}` | *None* | Get transfer details by ID |
| 8 | `GET` | `/api/transfers/account/{accountId}` | `X-Customer-Id` | List sent + received transfers for an account |
| 9 | `GET` | `/api/ledger/account/{accountId}` | *None* | Read-only ledger entries (statement) |
| 10 | `GET` | `/api/ledger/account/{accountId}/balance` | *None* | True balance calculated from `CREDIT - DEBIT` |
| 11 | `GET` | `/api/ledger/transfer/{transferId}` | *None* | View the `DEBIT` + `CREDIT` pair for a transfer |

---

## Before Starting the App
Create the database in your running Postgres container:
```powershell
docker exec -it bankflow-postgres psql -U postgres -c "CREATE DATABASE corebanking_db;"
```

---

## A. Account APIs

### 1. Open Account *(John — Customer 1)*
* **Method & URL:** `POST http://localhost:8083/api/accounts`
* **Headers:**
  * `Content-Type: application/json`
  * `X-Customer-Id: 1`
* **Body:**
```json
{
  "accountType": "SAVINGS"
}
```
*(Valid `accountType`: `SAVINGS`, `CURRENT`.)*
* **Expected Response (`201 Created`):**
```json
{
  "id": 1,
  "accountNumber": "BF1234567890",
  "customerId": 1,
  "accountType": "SAVINGS",
  "currency": "INR",
  "balance": 0.00,
  "status": "ACTIVE"
}
```
*(Repeat with `X-Customer-Id: 2` to open a second account for **Priya / ABC Tech** and save both `accountNumber` values.)*

### 2. List My Accounts
* **Method & URL:** `GET http://localhost:8083/api/accounts`
* **Headers:** `X-Customer-Id: 1`

### 3. Get My Account by ID
* **Method & URL:** `GET http://localhost:8083/api/accounts/1`
* **Headers:** `X-Customer-Id: 1`

### 4. Look Up Account by Account Number
* **Method & URL:** `GET http://localhost:8083/api/accounts/number/BF1234567890`

---

## B. Deposit & Transfer APIs

### 5. Deposit Money *(Double-Entry via `BF-SYSTEM-CASH`)*
* **Method & URL:** `POST http://localhost:8083/api/transfers/deposit`
* **Headers:** `Content-Type: application/json`
* **Body:** *(replace with John's real `accountNumber`)*
```json
{
  "accountNumber": "BF1234567890",
  "amount": 5000.00,
  "idempotencyKey": "dep-001"
}
```
* **What happens internally:**
  * Lazily creates the system cash account `BF-SYSTEM-CASH` (`customerId = 0`)
  * Records `DEBIT 5000.00` on `BF-SYSTEM-CASH` and `CREDIT 5000.00` on John's account
  * Updates both cached balances in the same transaction

### 6. Send Money *(John → Priya)*
* **Method & URL:** `POST http://localhost:8083/api/transfers`
* **Headers:**
  * `Content-Type: application/json`
  * `X-Customer-Id: 1`
* **Body:** *(replace with real account numbers)*
```json
{
  "fromAccountNumber": "BF1234567890",
  "toAccountNumber": "BF9876543210",
  "amount": 500.00,
  "idempotencyKey": "tx-001"
}
```
* **Expected Response (`201 Created`):**
```json
{
  "id": 2,
  "fromAccountId": 2,
  "toAccountId": 3,
  "amount": 500.00,
  "status": "COMPLETED",
  "idempotencyKey": "tx-001",
  "createdAt": "2026-12-30T14:40:00Z"
}
```

### 7. Get Transfer by ID
* **Method & URL:** `GET http://localhost:8083/api/transfers/2`

### 8. Get Transfer History for an Account
* **Method & URL:** `GET http://localhost:8083/api/transfers/account/1`
* **Headers:** `X-Customer-Id: 1`

---

## C. Read-Only Ledger Verification APIs

### 9. Account Ledger Entries (Statement)
* **Method & URL:** `GET http://localhost:8083/api/ledger/account/1`

### 10. Calculate True Balance from Ledger
* **Method & URL:** `GET http://localhost:8083/api/ledger/account/1/balance`
* **Expected:** Matches `balance` on `GET /api/accounts/1` (e.g., `4500.00` for John after depositing `5000` and sending `500`).

### 11. View Double-Entry Pair for One Transfer
* **Method & URL:** `GET http://localhost:8083/api/ledger/transfer/2`
* **Expected:** 2 rows — one `DEBIT` (`500.00`) and one `CREDIT` (`500.00`).

---

## D. Negative & Idempotency Tests
* **Retry same deposit/transfer:** Call **#6** again with `"idempotencyKey": "tx-001"` → returns the **same transfer** without charging John twice.
* **Insufficient balance:** Send `999999.00` → `400 Bad Request` (`Insufficient balance`).
* **Wrong owner:** Call **#6** with `X-Customer-Id: 2` on John's account → `400 Bad Request` (`You do not own the sender account`).
* **Same account:** Set `fromAccountNumber` == `toAccountNumber` → `400 Bad Request`.
