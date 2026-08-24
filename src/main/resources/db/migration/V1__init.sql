CREATE TABLE customer (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(150)    NOT NULL,
    email           VARCHAR(150)    NOT NULL UNIQUE,
    national_id     VARCHAR(50)     NOT NULL UNIQUE,
    password_hash   VARCHAR(255)    NOT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE account (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id     BIGINT          NOT NULL,
    account_number  VARCHAR(34)     NOT NULL UNIQUE,
    account_type    VARCHAR(20)     NOT NULL,
    balance         DECIMAL(19,4)   NOT NULL DEFAULT 0.0000,
    currency        VARCHAR(3)      NOT NULL DEFAULT 'EUR',
    status          VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    version         BIGINT          NOT NULL DEFAULT 0,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) REFERENCES customer(id)
) ENGINE=InnoDB;

CREATE TABLE bank_transaction (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference           VARCHAR(64)     NOT NULL UNIQUE,
    type                VARCHAR(20)     NOT NULL,
    from_account_id     BIGINT          NULL,
    to_account_id       BIGINT          NULL,
    amount              DECIMAL(19,4)   NOT NULL,
    currency            VARCHAR(3)      NOT NULL DEFAULT 'EUR',
    status              VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    failure_reason      VARCHAR(255)    NULL,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at        TIMESTAMP       NULL,
    CONSTRAINT fk_txn_from_account FOREIGN KEY (from_account_id) REFERENCES account(id),
    CONSTRAINT fk_txn_to_account   FOREIGN KEY (to_account_id)   REFERENCES account(id)
) ENGINE=InnoDB;

CREATE INDEX idx_account_customer ON account(customer_id);
CREATE INDEX idx_txn_from_account ON bank_transaction(from_account_id);
CREATE INDEX idx_txn_to_account ON bank_transaction(to_account_id);
