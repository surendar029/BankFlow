# Customer Service — Postman API Testing Guide

Base URL: **`http://localhost:8082`**

> **Note:** Spring Security is temporarily disabled. Pass `X-User-Id` (and `X-User-Email` for create endpoints) as HTTP headers.  
> For every `POST` / `PUT` request with a JSON body, add header: **`Content-Type: application/json`**.

---

## Quick Endpoint Summary

| # | Method | Path | Headers | Description |
| :- | :- | :- | :- | :- |
| 1 | `POST` | `/api/customers/natural` | `X-User-Id`, `X-User-Email` | Create natural (individual) customer |
| 2 | `GET` | `/api/customers/me` | `X-User-Id` | Get logged-in customer's profile |
| 3 | `PUT` | `/api/customers/natural` | `X-User-Id` | Update natural customer |
| 4 | `POST` | `/api/customers/legal` | `X-User-Id`, `X-User-Email` | Create legal (business) customer |
| 5 | `PUT` | `/api/customers/legal` | `X-User-Id` | Update legal customer |
| 6 | `GET` | `/api/customers/admin/{customerId}` | *None* | Admin: get customer by ID |
| 7 | `POST` | `/api/kyc` | `X-User-Id` | Submit / resubmit KYC |
| 8 | `GET` | `/api/kyc/me` | `X-User-Id` | Get logged-in customer's KYC |
| 9 | `GET` | `/api/kyc/admin/pending` | *None* | Admin: list all `PENDING` KYCs |
| 10 | `PUT` | `/api/kyc/admin/{kycId}/approve` | `X-User-Id` | Admin: approve KYC (`VERIFIED`) |
| 11 | `PUT` | `/api/kyc/admin/{kycId}/reject` | `X-User-Id` | Admin: reject KYC (`REJECTED`) |

---

## A. Customer Profile APIs

### 1. Create Natural Customer *(John)*
* **Method & URL:** `POST http://localhost:8082/api/customers/natural`
* **Headers:**
  * `Content-Type: application/json`
  * `X-User-Id: 1`
  * `X-User-Email: john@bankflow.io`
* **Body (raw JSON):**
```json
{
  "phoneNumber": "+919876543210",
  "firstName": "John",
  "lastName": "Doe",
  "dateOfBirth": "1998-04-15",
  "nationality": "IN",
  "gender": "MALE"
}
```
* **Notes:**
  * `phoneNumber` must be in E.164 format (e.g., `+919876543210`).
  * `dateOfBirth` must be in the past and age must be **18+**.
  * `nationality` must be a 2-letter ISO code (e.g., `IN`, `US`).
  * `gender` is optional (`MALE`, `FEMALE`, `OTHER`, `PREFER_NOT_TO_SAY`).
* **Expected Response (`201 Created`):** *(no `null` fields returned)*
```json
{
  "id": 1,
  "userId": 1,
  "email": "john@bankflow.io",
  "phoneNumber": "+919876543210",
  "customerType": "NATURAL",
  "kycStatus": "NOT_STARTED",
  "customerStatus": "ACTIVE",
  "firstName": "John",
  "lastName": "Doe",
  "dateOfBirth": "1998-04-15",
  "nationality": "IN",
  "gender": "MALE"
}
```

---

### 2. Get My Profile
* **Method & URL:** `GET http://localhost:8082/api/customers/me`
* **Headers:**
  * `X-User-Id: 1`
* **Body:** *None*
* **Expected Response:** `200 OK` with the customer's profile JSON.

---

### 3. Update Natural Customer
* **Method & URL:** `PUT http://localhost:8082/api/customers/natural`
* **Headers:**
  * `Content-Type: application/json`
  * `X-User-Id: 1`
* **Body (raw JSON):**
```json
{
  "phoneNumber": "+919876543299",
  "firstName": "John",
  "lastName": "Doe",
  "dateOfBirth": "1998-04-15",
  "nationality": "IN",
  "gender": "MALE"
}
```
* **Expected Response:** `200 OK` with the updated profile.

---

### 4. Create Legal Customer *(ABC Technologies Pvt Ltd)*
* **Method & URL:** `POST http://localhost:8082/api/customers/legal`
* **Headers:**
  * `Content-Type: application/json`
  * `X-User-Id: 2`
  * `X-User-Email: contact@abctech.io`
* **Body (raw JSON):**
```json
{
  "phoneNumber": "+919876500001",
  "companyName": "ABC Technologies Pvt Ltd",
  "registrationNumber": "U72200KA2020PTC123456",
  "incorporationDate": "2020-06-01",
  "countryOfIncorporation": "IN",
  "taxId": "29AABCA1234F1Z5",
  "businessType": "PRIVATE_LIMITED"
}
```
* **Notes:**
  * `registrationNumber` must be unique.
  * `incorporationDate` cannot be in the future.
  * `countryOfIncorporation` must be a 2-letter ISO code.
  * `taxId` and `businessType` are optional.
* **Expected Response (`201 Created`):** *(no `null` fields returned)*
```json
{
  "id": 2,
  "userId": 2,
  "email": "contact@abctech.io",
  "phoneNumber": "+919876500001",
  "customerType": "LEGAL",
  "kycStatus": "NOT_STARTED",
  "customerStatus": "ACTIVE",
  "companyName": "ABC Technologies Pvt Ltd",
  "registrationNumber": "U72200KA2020PTC123456",
  "incorporationDate": "2020-06-01",
  "countryOfIncorporation": "IN",
  "taxId": "29AABCA1234F1Z5",
  "businessType": "PRIVATE_LIMITED"
}
```

---

### 5. Update Legal Customer
* **Method & URL:** `PUT http://localhost:8082/api/customers/legal`
* **Headers:**
  * `Content-Type: application/json`
  * `X-User-Id: 2`
* **Body (raw JSON):** *(`registrationNumber` must match the existing value — it cannot be changed.)*
```json
{
  "phoneNumber": "+919876500002",
  "companyName": "ABC Technologies Pvt Ltd",
  "registrationNumber": "U72200KA2020PTC123456",
  "incorporationDate": "2020-06-01",
  "countryOfIncorporation": "IN",
  "taxId": "29AABCA1234F1Z5",
  "businessType": "SAAS"
}
```
* **Expected Response:** `200 OK` with the updated profile.

---

### 6. Admin — Get Customer by ID
* **Method & URL:** `GET http://localhost:8082/api/customers/admin/1`
* **Headers:** *None*
* **Body:** *None*
* **Expected Response:** `200 OK` with customer `id = 1` (or `404 Not Found`).

---

## B. KYC APIs

### 7. Submit / Resubmit KYC
* **Method & URL:** `POST http://localhost:8082/api/kyc`
* **Headers:**
  * `Content-Type: application/json`
  * `X-User-Id: 1`
* **Body (raw JSON):**
```json
{
  "idType": "PASSPORT",
  "idNumber": "P1234567",
  "expiryDate": "2032-04-14"
}
```
* **Example for Legal Customer (`X-User-Id: 2`):**
```json
{
  "idType": "CERTIFICATE_OF_INCORPORATION",
  "idNumber": "U72200KA2020PTC123456"
}
```
* **Notes:**
  * Valid `idType` values: `PASSPORT`, `NATIONAL_ID`, `DRIVING_LICENSE`, `PAN`, `CERTIFICATE_OF_INCORPORATION`.
  * `expiryDate` is optional; if provided, it must be a **future** date.
  * Each customer has **1 KYC row** — resubmitting updates that row back to `PENDING` (blocked once `VERIFIED`).
* **Expected Response (`201 Created`):**
```json
{
  "id": 1,
  "customerId": 1,
  "idType": "PASSPORT",
  "idNumber": "P1234567",
  "expiryDate": "2032-04-14",
  "status": "PENDING"
}
```

---

### 8. Get My KYC Status
* **Method & URL:** `GET http://localhost:8082/api/kyc/me`
* **Headers:**
  * `X-User-Id: 1`
* **Body:** *None*
* **Expected Response:** `200 OK` with the customer's KYC details.

---

### 9. Admin — List All Pending KYCs
* **Method & URL:** `GET http://localhost:8082/api/kyc/admin/pending`
* **Headers:** *None*
* **Body:** *None*
* **Expected Response:** `200 OK` with a JSON array of `PENDING` KYC records.

---

### 10. Admin — Approve KYC
* **Method & URL:** `PUT http://localhost:8082/api/kyc/admin/1/approve`
* **Headers:**
  * `X-User-Id: 99` *(must be different from the customer's `userId` — self-approval is blocked)*
* **Body:** *None*
* **Expected Response (`200 OK`):** KYC `status` and Customer `kycStatus` both become **`VERIFIED`**.

---

### 11. Admin — Reject KYC
* **Method & URL:** `PUT http://localhost:8082/api/kyc/admin/2/reject`
* **Headers:**
  * `X-User-Id: 99` *(must be different from the customer's `userId`)*
* **Body:** *None*
* **Expected Response (`200 OK`):** KYC `status` and Customer `kycStatus` both become **`REJECTED`**.

---

## C. Suggested End-to-End Test Sequence

1. **#1** Create John (`X-User-Id: 1`)
2. **#4** Create ABC Tech (`X-User-Id: 2`)
3. **#7** Submit John's KYC (`X-User-Id: 1`) → `PENDING`
4. **#7** Submit ABC Tech's KYC (`X-User-Id: 2`) → `PENDING`
5. **#9** List pending KYCs → confirm both appear
6. **#10** Approve John's KYC (`kycId = 1`, `X-User-Id: 99`) → `VERIFIED`
7. **#2** Get John's profile (`X-User-Id: 1`) → confirm `kycStatus` is `VERIFIED`
8. **#11** Reject ABC Tech's KYC (`kycId = 2`, `X-User-Id: 99`) → `REJECTED`
9. **#7** Resubmit ABC Tech's KYC (`X-User-Id: 2`) → goes back to `PENDING`

### Negative Checks
* **Self-approval:** Call **#10** on a `PENDING` KYC with the customer's own `X-User-Id` → `400 Bad Request`
* **Duplicate profile:** Call **#1** twice with `X-User-Id: 1` → `409 Conflict`
* **Under 18:** Call **#1** with `"dateOfBirth": "2015-01-01"` → `400 Bad Request`
* **Edit after verified:** Call **#7** on John after approval → `400 Bad Request`
