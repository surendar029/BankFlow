# BankFlow

A **6-service Spring Boot 4.2 / Spring Cloud 2026.0 / Java 17** digital banking backend built around **double-entry bookkeeping**, **Zero-Trust JWT security**, and a **real-time Fraud Detection Service** shaped by real Indian banking cyber-fraud incidents.

---

## Architecture

```mermaid
flowchart LR
    Client["Client / Postman"] -->|":8080 (JWT)"| GW["api-gateway (:8080)"]
    GW -.-> E["discovery-service (:8761 / Eureka)"]

    GW -->|"/api/auth/**"| AUTH["Auth_Service (:8081)"]
    GW -->|"/api/customers/**, /api/kyc/**"| CUST["customer-service (:8082)"]
    GW -->|"/api/accounts/**, /api/transfers/**, /api/ledger/**"| CORE["core-banking-service (:8083)"]
    GW -->|"/api/fraud/alerts, rules, blocklist, evaluations"| FRAUD["fraud-detection-service (:8084)"]

    CORE -->|"KYC check (Bearer JWT)"| CUST
    CORE -->|"POST /api/fraud/evaluate (X-Service-Key)"| FRAUD

    AUTH --- DB1[("authservice_db")]
    CUST --- DB2[("customerservice_db")]
    CORE --- DB3[("corebanking_db")]
    FRAUD --- DB4[("fraud_db")]
```

### Services

| Service | Port | Database | Responsibility | Security |
| :--- | :---: | :--- | :--- | :--- |
| **`discovery-service`** | `8761` | — | Eureka service registry | Dev-open *(add Basic Auth for prod)* |
| **`api-gateway`** | `8080` | — | Single entry point, routing (`lb://`), `X-Correlation-Id`, spoof-proof `X-Client-Ip`, CORS | Edge JWT validation, strips `X-User-Id`/`X-User-Email`/`X-Customer-Id`, keeps `/api/fraud/evaluate` unrouted |
| **`Auth_Service`** | `8081` | `authservice_db` | Register/login, BCrypt, HS256 JWT with immutable `userCreatedAt` claim | Spring Security + JWT |
| **`customer-service`** | `8082` | `customerservice_db` | `NATURAL` & `LEGAL` customer profiles, KYC submission & admin approval | Local JWT verification, `/admin/**` restricted to `ROLE_ADMIN` |
| **`core-banking-service`** | `8083` | `corebanking_db` | Accounts (1 per `(customerId, accountType)`), deposits, transfers, double-entry ledger | Local JWT verification, ownership checks, deposit restricted to `ROLE_ADMIN` |
| **`fraud-detection-service`** | `8084` | `fraud_db` | Hard pre-checks, pure rule engine, user risk profiles, IP blocklist, alerts | `X-Service-Key` for `/evaluate`, `ROLE_ADMIN` JWT for all other routes |

---

## Real-World Case Studies → How We Implemented the Defenses

Instead of copying tutorial fraud checks, the design of **`fraud-detection-service`** and the security boundaries across BankFlow are mapped directly to real late-2026 Indian banking cyber-fraud incidents and regulatory advisories.

### 1. Bank of Maharashtra Corporate Portal Heist (`Dec 14–17, 2026`)
- **What happened:** **₹92.54 crore** was siphoned through **1,113 unauthorized transactions** across **57 beneficiary banks** (~500+ accounts), targeting institutional accounts including BCCI (~₹3.92 Cr) and *Mukhyamantri Gram Sadak Yojana* (~₹88 Cr). Attackers planted a malicious file on the `MahaPay` portal, manipulated admin RBAC/maker-checker controls, and bypassed server-side OTP verification. The bank did not catch it automatically — a client reported a ₹4.5 lakh SMS alert days later.
- **Root-cause lesson:**
  - *1,113 tx over 4 days ≈ **11.6 tx/hour** (1 every 5 minutes)* — a short `60s` velocity rule alone completely misses low-and-slow pacing.
  - Spraying payouts across 57 banks looks different from paying the same known recipients.
  - Letting `FLAG`ged transfers execute without an escalation cap drains accounts while nobody watches alerts over a weekend.
  - Trusting headers or auth decisions solely inside a single caller portal creates a single point of failure.
- **How BankFlow implements it:**
  - **Multi-window velocity:** `VELOCITY_1M` (`≥ 3` tx / `60s`) **and** `VELOCITY_1H` (`≥ 10` tx / `1h`).
  - **`BENEFICIARY_FAN_OUT`:** flags/escalates when **`≥ 5` distinct *new* recipients** are paid within 24 hours.
  - **`DAILY_LIMIT`:** catches smurfing/splitting below single-transfer thresholds (`> ₹1,00,000` / 24h).
  - **Automatic circuit breaker** ([HardPreCheckServiceImpl.java](fraud-detection-service/src/main/java/com/bankflow/fraud/service/impl/HardPreCheckServiceImpl.java)): `≥ 3 FLAG`s or `≥ 2 BLOCK`s in 60 minutes immediately pauses the account with `BLOCK`.
  - **Defense-in-depth auth:** Every downstream service verifies the signed JWT locally — `api-gateway` strips `X-User-Id`, `X-User-Email`, and `X-Customer-Id` headers.
  - *(Phase 2 planned: `LEGAL` corporate rules + `HOLD` / cryptographic dual-approval maker-checker.)*

### 2. Jio Payments Bank Vendor / IMPS Drain (`Dec 19, 2026`)
- **What happened:** **₹3.63 crore** was drained via **111 unauthorized IMPS transfers in 17 minutes** after attackers compromised a third-party technology provider (*Epicindify Software and Solution Pvt. Ltd.*) connected to Business Correspondent virtual accounts.
- **Root-cause lesson:** Instant rails move money faster than human response; any external caller or exposed internal API becomes a massive blast radius if it lacks rate/burst gates and strict service-level auth.
- **How BankFlow implements it:**
  - **`VELOCITY_1M` + `CIRCUIT_BREAKER`** stops rapid automated bursts within seconds.
  - **`/api/fraud/evaluate` is internal-only:** not routed through `api-gateway` (`404` publicly) and guarded by a constant-time **`X-Service-Key`** check (`MessageDigest.isEqual`).
  - **Strict timeouts + `fail-closed` default** ([FraudDetectionClient.java](core-banking-service/src/main/java/com/bankflow/corebanking/client/FraudDetectionClient.java)): `1s` connect / `1.5s` read timeout; if the fraud service is unreachable, transfers return `503` instead of silently bypassing checks *(configurable via `FRAUD_FAIL_CLOSED`)*.
  - **`ROLE_ADMIN` isolation:** `POST /api/transfers/deposit`, fraud rules, alerts, and blocklist endpoints cannot be accessed by standard `USER` tokens.

### 3. Central Bank of India SFMS/RTGS Incident (`Oct 15–17, 2026`)
- **What happened:** **₹13.97 crore** was siphoned from the bank's RBI settlement account via **187 unauthorized transfers** allegedly routed through the SFMS messaging server interface.
- **Root-cause lesson:** Trusted backend messaging layers still require immutable accounting invariants and end-to-end auditability so anomalies are provable and traceable.
- **How BankFlow implements it:**
  - **Immutable double-entry ledger** (`ledger_entries`, `updatable = false`): every transfer/deposit writes a balanced `DEBIT` + `CREDIT` pair via `BF-SYSTEM-CASH` (`SUM(CREDIT) == SUM(DEBIT)`).
  - **Immutable fraud evaluation log** (`fraud_evaluations`) recording the exact score, decision, reasons, IP, location, and `user_created_at` snapshot.
  - **`X-Correlation-Id`** generated at `api-gateway` and echoed on responses for tracing.

### 4. Government IP Advisories (CERT-In / I4C / Cyber Police) & New-Account Abuse
- **What we observed:**
  - Authorities circulate known malicious IP addresses and CIDR ranges ahead of or during fraud campaigns.
  - Newly created accounts/identities have zero trusted history and are frequently used as mules or attack conduits before baselines exist.
- **How BankFlow implements it:**
  - **Separate `ip_blocklist` (Hard Pre-Check)** ([IpBlocklistRepository.java](fraud-detection-service/src/main/java/com/bankflow/fraud/repository/IpBlocklistRepository.java)): exact IP **and** CIDR subnet matching (`CAST(:ip AS inet) <<= CAST(ip_range AS inet)`), backed by a **partial GiST (`inet_ops`) index** (`WHERE active = TRUE`), storing `source`, `reference_id`, `reason`, `active`, and `expires_at` *(prevents blocking innocent users after ISP IP reassignment)*.
  - **Spoof-proof client IP:** `api-gateway` overwrites `X-Client-Ip` from the real TCP peer address ([CorrelationAndClientIpFilter.java](api-gateway/src/main/java/com/bankflow/gateway/filter/CorrelationAndClientIpFilter.java)).
  - **Zero-trust account age (`userCreatedAt` JWT claim):** `Auth_Service` embeds immutable `userCreatedAt` inside the signed JWT (zero extra HTTP calls). New accounts (`tx_count < 5` or `age < 7 days`) hit stricter **probation limits** (`NEW_ACCOUNT_HIGH_AMOUNT > ₹10,000` → `+40`) rather than getting a free pass during warm-up.
  - **Per-user behavioral baseline (`user_risk_profiles`):** tracks running `avg_amount`, `tx_count`, and last IP/location/coordinates for `AMOUNT_ANOMALY` (`> 3× avg`), `NEW_IP`, `NEW_LOCATION` (city `+20` / country `+35`), and `IMPOSSIBLE_TRAVEL` (Haversine `> 900 km/h`).
  - **Anti-poisoning:** `user_risk_profiles` is updated **only when `decision == ALLOW`** — `FLAG`/`BLOCK` transactions can never train the system to trust an attacker's IP or huge amounts.

---

## Fraud Evaluation Pipeline (`NATURAL` Accounts)

```text
1. pg_advisory_xact_lock(customerId)   -> serializes same-customer requests (race-free velocity & baseline)
2. Idempotency check                   -> returns existing evaluation on retry (no double-counting)
3. Hard Pre-Checks (short-circuit)     -> IP/CIDR blocklist match OR circuit breaker (≥3 FLAG / ≥2 BLOCK in 60m)
                                          => instant BLOCK (score 100) + open fraud_alert
4. Pure FraudRuleEngine (0–100)        -> ALLOW (0–39) | FLAG (40–69) | BLOCK (70–100)
5. Persist & React
   ├─ FLAG / BLOCK -> open fraud_alerts row (OPEN) for analyst review
   └─ ALLOW        -> update user_risk_profiles (anti-poisoning)
```

---

## Key Engineering Trade-Offs

| Decision | Why |
| :--- | :--- |
| **`PESSIMISTIC_WRITE` (sorted) over `@Version`** | Serializes concurrent balance updates cleanly and prevents deadlocks without retry storms on hot accounts. |
| **Fraud HTTP check *outside* DB row locks** | `TransferServiceImpl` pre-validates without locks, calls `fraud-detection-service`, then opens a short `TransactionTemplate` block that locks, re-validates, and commits. Prevents a slow HTTP call from blocking concurrent transfers. |
| **`pg_advisory_xact_lock` over Java `synchronized`** | Works across multiple service instances, locks even before a `user_risk_profiles` row exists, and releases automatically on commit/rollback. |
| **Pure `FraudRuleEngine` (zero DB calls)** | Data loading happens in `FraudEvaluationServiceImpl` into an immutable `EvaluationContext` record. The engine is stateless, thread-safe, and unit-tested without mocks. |
| **`userCreatedAt` as a signed JWT claim** | Creation timestamps never change, making it ideal for a JWT claim — tamper-proof and eliminates an extra HTTP hop to `Auth_Service` on every transfer. |
| **5-table fraud schema (no redundant history tables)** | `fraud_evaluations` already stores `ip_address`, `country`, `city`, and `decision`, so known IP/location checks run via indexed `EXISTS` queries instead of maintaining duplicate `user_known_ips` / `user_known_locations` tables. |
| **Hard Pre-Checks vs Weighted Scoring** | Threat-intel IP matches and circuit breakers are deterministic yes/no gates; behavioral signals are combined probabilistically. |
| **Spring Cloud `2026.0` + `spring-boot-starter-flyway`** | Spring Boot `4.2` modularized Flyway auto-configuration — `flyway-core` alone silently skips migrations. |

---

## Local Setup & Startup Order

### 1. Databases (PostgreSQL)
Create four databases in Postgres (`localhost:5432`, default `postgres`/`postgres`):
- `authservice_db`
- `customerservice_db`
- `corebanking_db`
- `fraud_db` *(Flyway `V1__init.sql` + `V2__rules_profiles_alerts.sql` run automatically and seed all 11 rules + GiST index)*

### 2. Environment Variables (required outside local dev)
- `JWT_SECRET` — minimum 32-byte HS256 secret shared by `Auth_Service`, `api-gateway`, `customer-service`, `core-banking-service`, and `fraud-detection-service`
- `FRAUD_SERVICE_KEY` — internal key shared between `core-banking-service` and `fraud-detection-service`
- `FRAUD_FAIL_CLOSED` — `true` (default, safer) or `false` (dev fallback)
- `VERIFY_KYC_ON_ACCOUNT_OPEN` — `true` (default)
- `EUREKA_URI` — defaults to `http://localhost:8761/eureka/`

### 3. Startup Order
Requires **JDK 17** (`JAVA_HOME` configured):
1. `discovery-service` (`8761`)
2. `api-gateway` (`8080`)
3. `Auth_Service` (`8081`), `customer-service` (`8082`), `core-banking-service` (`8083`), `fraud-detection-service` (`8084`)

Confirm all services are `UP` at `http://localhost:8761`, then send API traffic through **`http://localhost:8080`**.

---

## Verification & Honest Roadmap

### Currently Verified
- **Unit tests:** `fraud-detection-service` (**13/13** passing — pure engine, pre-checks, evaluation service), `Auth_Service` (**5/5** unit tests passing).
- **Live 6-service E2E run through `http://localhost:8080`:** Eureka registration, Flyway `V1`+`V2` + GiST index, JWT auth & RBAC (`401`/`403`), internal `/api/fraud/evaluate` isolation (`404` at gateway), KYC gate, `ALLOW` / probation `BLOCK` / `VELOCITY_1M` `FLAG` / CIDR `ip_blocklist`, anti-poisoning profile check, and ledger ownership checks.

### Known Gaps & Phase 2 Roadmap
- Automated unit/concurrency integration tests for `core-banking-service` and `customer-service` (Testcontainers)
- Remove hardcoded dev fallback `JWT_SECRET` / `FRAUD_SERVICE_KEY` outside local dev profile; migrate HS256 → **RS256** asymmetric keys
- Add Flyway migrations to `core-banking-service` & `Auth_Service` (moving off `ddl-auto: update`), Basic Auth on Eureka, and rate limiting on `api-gateway`
- GitHub Actions CI + full-stack `docker-compose.yml`
- **Phase 2:** `LEGAL` (organization) fraud profiles, `HOLD` state with cryptographic dual-approval **maker-checker**, `account_watchlist`, device fingerprint / GeoIP integration, and async Kafka + ML anomaly scoring fed by `fraud_alerts` analyst labels
