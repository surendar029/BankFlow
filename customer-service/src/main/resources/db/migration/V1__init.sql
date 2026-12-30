CREATE TABLE customers (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT       NOT NULL UNIQUE,
    email           VARCHAR(255) NOT NULL,
    phone_number    VARCHAR(20)  NOT NULL UNIQUE,
    customer_type   VARCHAR(20)  NOT NULL,
    kyc_status      VARCHAR(20)  NOT NULL DEFAULT 'NOT_STARTED',
    customer_status VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE natural_customers (
    customer_id   BIGINT       PRIMARY KEY REFERENCES customers (id) ON DELETE CASCADE,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    date_of_birth DATE         NOT NULL,
    nationality   CHAR(2)      NOT NULL,
    gender        VARCHAR(20)
);

CREATE TABLE legal_customers (
    customer_id              BIGINT       PRIMARY KEY REFERENCES customers (id) ON DELETE CASCADE,
    company_name             VARCHAR(200) NOT NULL,
    registration_number      VARCHAR(100) NOT NULL UNIQUE,
    incorporation_date       DATE         NOT NULL,
    country_of_incorporation CHAR(2)      NOT NULL,
    tax_id                   VARCHAR(100),
    business_type            VARCHAR(100)
);

CREATE TABLE kyc_details (
    id          BIGSERIAL PRIMARY KEY,
    customer_id BIGINT      NOT NULL UNIQUE REFERENCES customers (id),
    id_type     VARCHAR(40) NOT NULL,
    id_number   VARCHAR(50) NOT NULL,
    expiry_date DATE,
    status      VARCHAR(20) NOT NULL DEFAULT 'PENDING'
);

CREATE INDEX idx_kyc_details_status ON kyc_details (status);
