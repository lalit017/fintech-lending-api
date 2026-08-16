# Fintech Digital Lending API Service

A backend REST API that simulates a real-world **digital loan origination and credit
decisioning platform** — the kind of system that sits behind a fintech lending app.
Built with **Java, Spring Boot, Hibernate, and PostgreSQL**, and designed to deploy on
**AWS (EC2 + RDS)**.

Built by **Lalit Suthar** — [GitHub](https://github.com/lalit017) · [LinkedIn](https://linkedin.com/in/lalit-suthar-287791288)

---

## Why this project

Lending platforms need to solve three hard problems at once: onboard a borrower safely,
decide *automatically* whether to lend them money and on what terms, and keep an
auditable, consistent record of every rupee that moves. This service implements all
three as a clean, layered Spring Boot application:

- **User onboarding** with validated KYC-style fields (PAN, income, employment type).
- **Loan origination workflow**: apply → credit decision → approve/reject/manual review → disburse → repay.
- **A transparent, rule-based credit decision engine** — not a black box. Every score
  is explainable: it's a weighted blend of bureau score, debt-to-income ratio, and
  employment stability, with a documented approval/rejection policy.
- **Transaction ledger** recording every disbursement and repayment against a loan.

## Architecture

```
Client
  │  HTTP / JSON
  ▼
┌─────────────────────────────┐
│   Controller layer (REST)   │  UserController, LoanApplicationController
└──────────────┬───────────────┘
               │
┌──────────────▼───────────────┐
│      Service layer            │  UserService, LoanApplicationService
│  (business rules, workflow)   │  CreditDecisionEngine
└──────────────┬───────────────┘
               │
┌──────────────▼───────────────┐
│  Repository layer (Spring     │  UserRepository, LoanApplicationRepository,
│  Data JPA / Hibernate)        │  CreditDecisionRepository, TransactionRepository
└──────────────┬───────────────┘
               │
┌──────────────▼───────────────┐
│        PostgreSQL              │  users · loan_applications ·
│  (local Docker / AWS RDS)      │  credit_decisions · transactions
└────────────────────────────────┘
```

Cross-cutting concerns are handled centrally: `GlobalExceptionHandler` maps every
exception to a consistent JSON error shape, Bean Validation guards every request DTO,
and Spring profiles (`default` vs `prod`) separate local development config from
AWS deployment config so no secrets are hard-coded.

## Tech stack

| Layer            | Technology                                   |
|-------------------|-----------------------------------------------|
| Language           | Java 17                                       |
| Framework          | Spring Boot 3 (Web, Validation, Actuator)     |
| Security           | Spring Security + JWT (stateless auth, BCrypt password hashing) |
| Persistence        | Spring Data JPA + Hibernate                   |
| Database           | PostgreSQL (AWS RDS in production)            |
| API docs           | springdoc-openapi (Swagger UI)                |
| Build              | Maven                                         |
| Testing            | JUnit 5 + H2 in-memory database               |
| Containerization   | Docker + docker-compose                       |
| Cloud target        | AWS EC2 (compute) + AWS RDS (managed Postgres) |

## The credit decision engine

The core of the project. Given a `User` and a `LoanApplication`, `CreditScoreCalculator`
produces a composite risk score on the familiar **300–900 bureau scale**:

| Signal                          | Weight |
|----------------------------------|--------|
| Existing bureau credit score      | 50%    |
| Debt-to-income ratio (est. EMI ÷ monthly income) | 30% |
| Employment stability              | 20%    |

`CreditDecisionEngine` then applies a documented policy on top of that score:

| Risk score | Outcome        | Terms                                                              |
|------------|----------------|---------------------------------------------------------------------|
| ≥ 700      | **APPROVED**   | Full or partial amount (haircut below 800); rate discount above 750 |
| 550 – 699  | **MANUAL_REVIEW** | Routed to a human underwriter                                    |
| < 550      | **REJECTED**   | —                                                                    |

Every decision is persisted with its score and remarks, so the reasoning behind an
approval or rejection is always auditable — not just the outcome.

## Authentication

Every endpoint except `/api/v1/auth/**` and the Swagger/health endpoints requires a
JWT. Register or log in to get one, then send it as `Authorization: Bearer <token>` on
every subsequent request. There's no separate "applicant ID" to pass around — the
backend always resolves loan actions to whoever the token belongs to, and will refuse
(403) any attempt to read or act on a loan that isn't yours.

## API reference

Base path: `/api/v1`

| Method | Endpoint                          | Auth?     | Description                                   |
|--------|-------------------------------------|-----------|------------------------------------------------|
| POST   | `/auth/register`                    | Public    | Register a new applicant, returns a JWT immediately |
| POST   | `/auth/login`                       | Public    | Log in with email + password, returns a JWT   |
| GET    | `/users/me`                         | Required  | Fetch your own profile                        |
| GET    | `/users/{id}`                       | Required  | Fetch a user profile by id                    |
| POST   | `/loans/apply`                      | Required  | Submit a new loan application (as you)        |
| GET    | `/loans/{id}`                       | Required  | Fetch a loan you own                          |
| GET    | `/loans/me`                         | Required  | List all of your loan applications            |
| POST   | `/loans/{id}/decision`              | Required  | Run the credit decision engine                |
| GET    | `/loans/{id}/decision`              | Required  | Fetch the latest decision for a loan you own  |
| POST   | `/loans/{id}/disburse`              | Required  | Disburse an approved loan                     |
| POST   | `/loans/{id}/repayments`            | Required  | Record a repayment instalment                 |
| GET    | `/loans/{id}/transactions`          | Required  | List all transactions for a loan you own      |

Interactive Swagger docs are available at `/swagger-ui.html` once the app is running
(use the "Authorize" button there to paste in a JWT and try protected endpoints).

## Running it locally

**Option 1 — Docker Compose (recommended, zero setup):**

```bash
docker compose up --build
```

This starts PostgreSQL and the API together. The API is available at
`http://localhost:8080`, Swagger UI at `http://localhost:8080/swagger-ui.html`.

If you're re-running this after the auth feature was added on top of an older
database volume, reset it first so the new `password` column applies cleanly:
```bash
docker compose down -v
docker compose up --build
```

**Option 2 — Maven, against a local PostgreSQL install:**

```bash
createdb fintech_lending
export DB_USERNAME=postgres DB_PASSWORD=postgres
mvn spring-boot:run
```

**Running the test suite** (uses an in-memory H2 database, no Postgres required):

```bash
mvn test
```

## Example workflow (curl)

```bash
# 1. Register - this returns a JWT immediately, no separate login needed
curl -X POST localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
        "fullName": "Anita Sharma",
        "email": "anita@example.com",
        "password": "correct-horse-battery",
        "phone": "9876543210",
        "panNumber": "ABCPS1234D",
        "annualIncome": 900000,
        "employmentType": "SALARIED",
        "creditScore": 780
      }'
# => { "token": "eyJ...", "userId": 1, "fullName": "Anita Sharma", ... }

TOKEN="eyJ..."   # paste the token from the response above

# 2. Apply for a loan - no userId needed, it's derived from the token
curl -X POST localhost:8080/api/v1/loans/apply \
  -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" \
  -d '{"loanAmount": 150000, "tenureMonths": 18, "purpose": "Home renovation"}'

# 3. Run the credit decision engine
curl -X POST localhost:8080/api/v1/loans/1/decision -H "Authorization: Bearer $TOKEN"

# 4. Disburse (only works if approved)
curl -X POST localhost:8080/api/v1/loans/1/disburse -H "Authorization: Bearer $TOKEN"

# 5. Record a repayment
curl -X POST localhost:8080/api/v1/loans/1/repayments \
  -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" \
  -d '{"amount": 9500}'

# 6. See everything you've applied for
curl localhost:8080/api/v1/loans/me -H "Authorization: Bearer $TOKEN"
```

## Deploying to AWS

The `prod` Spring profile is built for this:

1. Provision a PostgreSQL instance on **AWS RDS**.
2. Launch an **EC2** instance, install a JRE 17, and copy the built jar (`mvn clean package`).
3. Set environment variables on the instance: `DB_HOST_URL`, `DB_USERNAME`, `DB_PASSWORD`.
4. Run: `java -jar fintech-lending-api-1.0.0.jar --spring.profiles.active=prod`

`application-prod.yml` uses `ddl-auto: validate` rather than auto-generating schema,
which is the safer pattern for a real deployment — schema changes should go through
migration scripts rather than being inferred by Hibernate at boot.

## Project structure

```
src/main/java/com/lalit/fintechlending/
├── controller/     REST endpoints
├── service/        Business logic + the CreditDecisionEngine
├── service/impl/    Service implementations
├── repository/      Spring Data JPA repositories
├── entity/           JPA entities (User, LoanApplication, CreditDecision, Transaction)
├── entity/enums/     LoanStatus, DecisionType, EmploymentType, TransactionType/Status
├── dto/request/      Validated inbound request bodies
├── dto/response/     Outbound response shapes
├── exception/        Custom exceptions + GlobalExceptionHandler
├── util/             CreditScoreCalculator (the scoring model)
└── config/           OpenAPI/Swagger configuration
```

## Frontend dashboard

A React + Tailwind dashboard ("Lending Desk") lives in the sibling
`fintech-lending-frontend` folder — applicant registration, loan application, and a
live view of the credit decision engine with a risk-score gauge. See its README for
setup, and `../DEPLOYMENT.md` for getting both services live on the internet for free.

## Possible extensions

- JWT-based authentication and role-based access (borrower vs underwriter)
- EMI amortization schedule generation and outstanding-balance tracking
- Async notification service (email/SMS) on decision and disbursement
- Flyway migrations in place of `ddl-auto`
- CI pipeline (GitHub Actions) running `mvn test` on every push
