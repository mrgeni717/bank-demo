# bank-demo

A demo second-level (retail) bank service — a portfolio project showing
domain modeling, transactional correctness, and clean service structure
in a Java/Spring Boot backend, deployed on a single low-cost AWS EC2
instance.

## Status

🚧 In progress. Currently: project skeleton, domain model (Customer,
Account, BankTransaction), and local MySQL setup.

## Architecture

Single Spring Boot application, internally organized into modules that
mirror service boundaries:

- `customer` — customer identity and registration
- `account` — accounts and balances
- `transaction` — transfers, deposits, withdrawals (the ledger)
- `security` — JWT authentication
- `common` / `config` — shared configuration

A single deployable app was chosen over physically separate
microservices to fit comfortably on a free-tier EC2 instance while
still demonstrating clean module boundaries in code.

## Key design decision: transactional correctness

Every balance change happens inside a single database transaction that
also writes the ledger (`bank_transaction`) row, using row-level
locking on the account(s) involved (`SELECT ... FOR UPDATE` via
`AccountRepository.findByIdForUpdate`) so two concurrent transfers on
the same account cannot corrupt the balance. Each transaction also
carries a unique `reference` (idempotency key) so a retried request
can't be double-applied.

## Running locally

Requires: JDK 21, Maven, Docker Desktop.

```bash
# 1. Start MySQL
docker compose up -d

# 2. Run the app (uses src/main/resources/application.yml defaults,
#    which point at the local MySQL container)
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`. Flyway applies the schema
migrations in `src/main/resources/db/migration` automatically on
startup.

## Deployment

Deployed to a single AWS EC2 instance (t3.micro/t2.micro, us-east-1)
running the app and MySQL in Docker, chosen to stay within AWS
free-tier limits. Deployment steps are documented separately as the
project progresses.
