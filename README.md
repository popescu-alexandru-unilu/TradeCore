# TradeCore

**Java 21 · Spring Boot 4.1.2 · Maven · JUnit · GitHub Actions**

TradeCore is a **simulation-only** brokerage backend and matching-engine learning project. No live trades or real money.

## Mission

Build a professional engineering portfolio demonstrating finance-domain modelling, Java backend development, data structures and algorithms, transaction correctness, concurrency, testing, Kafka event-driven architecture, and an optional AWS deployment.

## Quick start

Requires JDK 21 and Maven 3.9+, or IntelliJ IDEA with Maven integration.

```bash
mvn test
mvn spring-boot:run
```

Verify:

```bash
curl http://localhost:8080/api/health
# {"status":"ok"}
```

In IntelliJ: File > Open > select the project directory > load the Maven project > run TradeCoreApplication.

**Kafka is planned for Stage 7, not yet implemented.** Develop against a local Kafka broker before considering Amazon MSK in AWS.

## Team workflow

Every change follows **GitHub Issue -> feature branch -> code and tests -> pull request -> CI -> review -> squash merge**.

See [Working agreement](CONTRIBUTING.md), [Roadmap](docs/ROADMAP.md), [Architecture](docs/ARCHITECTURE.md), and [ADRs](docs/decisions/README.md).

Latest implementation history: [TradeCore engineering handoff (7 Dec 2026)](docs/TRADECORE_HANDOFF_2026-12-07.md) and [TRADE-006 debugging log](docs/debugging/TRADE-006-bug-log.md). TRADE-006 work remains unmerged until its code PR and CI are complete.

## Design principles

- Use BigDecimal and explicit currencies for money; never floating point.
- Track ledger history for financial changes rather than blindly changing balances.
- Assume HTTP retries and concurrent requests; design idempotency and consistency.
- Start with an in-memory DSA engine, then introduce database boundaries.
- Use PostgreSQL as the source of truth for financial state. The planned Kafka integration will deliver committed trade events using an outbox pattern.
- Keep AWS resources, especially MSK, budget-controlled and disabled by default.
- The project uses fictional market data and simulated balances only.

## Local PostgreSQL and Flyway (TRADE-005)

Prerequisites: Docker Desktop (Linux containers), Java 21 and Maven. These instructions use PowerShell in the repository root.

1. Copy the checked-in placeholder config, then edit `.env` and choose a **local-only password** (do not commit it):

   ```powershell
   Copy-Item .env.example .env
   notepad .env
   ```

   `.env` is ignored by Git. It is read automatically by Docker Compose but **not** by the Maven/Spring Boot process.

2. Start the development database:

   ```powershell
   docker compose up -d
   docker compose ps
   ```

   PostgreSQL 17 listens inside Docker on port `5432` and is bound on the Windows host to `127.0.0.1:5433` (to avoid local conflicts on `5432`). The named `postgres_data` volume preserves database contents when the container stops or is recreated.

3. Export the same password to the PowerShell process and start the application:

   ```powershell
   $line = Get-Content .env | Where-Object { $_ -match '^POSTGRES_PASSWORD=' } | Select-Object -First 1
   $env:POSTGRES_PASSWORD = $line.Substring('POSTGRES_PASSWORD='.Length)
   mvn spring-boot:run
   ```

   Flyway automatically applies versioned migrations from `src/main/resources/db/migration` during startup (currently `V1__create_accounts.sql`).

4. Inspect the database or troubleshoot:

   ```powershell
   docker compose exec postgres psql -U tradecore -d tradecore
   ```

   In `psql`, run `\dt` and `SELECT * FROM flyway_schema_history;` **as separate commands**. Use `\q` to exit.

5. Run the tests (Docker Desktop must be running):

   ```powershell
   mvn clean test
   ```

   The repository integration test uses **Testcontainers PostgreSQL** and Spring's `@ServiceConnection`; it does not use or modify the development database at `localhost:5433`.

**Safety:** Never commit `.env` or real credentials. Do not use `docker compose down -v` unless you deliberately want to **erase the PostgreSQL data volume**. If the password in `.env` changes after the volume was initialised, PostgreSQL's stored user password does not automatically change—update it deliberately instead of deleting the volume.
