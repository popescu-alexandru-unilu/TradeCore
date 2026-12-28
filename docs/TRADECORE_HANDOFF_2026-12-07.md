# TradeCore — Engineering handoff and debugging journal

**Snapshot:** 7 December 2026  
**Repository:** https://github.com/popescu-alexandru-unilu/TradeCore  
**Current issue:** [TRADE-006 — Order REST API](https://github.com/popescu-alexandru-unilu/TradeCore/issues/6) — **OPEN, not yet merged**  
**Scope:** Everything implemented, learned, debugged and verified so far; a handoff for continuing work.  
**Verification convention:** "Passed" means a result was shown or explicitly reported during our sessions. "Proposed" means no successful subsequent run was shown. Local TRADE-006 source has **not** been verified as pushed to GitHub.

## 1. Mission and roadmap

TradeCore is a **simulation-only** brokerage/trading backend for learning professional Java engineering, financial invariants, PostgreSQL, REST, transactions, DSA matching, testing and deployment. No real money or live trades.

**Workflow:** issue → feature branch → implement → focused tests → PR → GitHub CI → review → squash merge → close issue. Keep PRs small.

| Ticket | Work | Status |
| --- | --- | --- |
| TRADE-001 | Java 21, Spring Boot foundation, health endpoint, Maven/CI | Earlier merged work |
| TRADE-002 | `ApiError`, global HTTP error conventions and tests | Earlier merged work |
| TRADE-003 | Financial `Instrument` domain validation | Merged, PR #19 |
| TRADE-004 | `Account`, order lifecycle/FSM, `Trade`, `CashLedgerEntry`, unit tests | Merged in PRs #25, #28 and #30 |
| TRADE-005 | PostgreSQL, Flyway V1, Docker Compose, JDBC repository, Testcontainers test, local runbook | **Merged PR #32, issue #5 closed, CI passed** |
| TRADE-006 | V2 schema, repositories, transactional order service, DTOs, GET/POST order API, tests | **In progress, issue #6 open; focused MVC test now reported passing, full suite not yet reverified** |

**Stack:** Java 21, Spring Boot 4.1.2, Spring MVC, Maven, Spring JDBC/`JdbcTemplate`, PostgreSQL 17, Flyway, Docker Compose, JUnit 5, Mockito, Testcontainers, Spring `@ServiceConnection`, GitHub Actions. We are deliberately building a monolith and delaying Kafka, Redis and AWS until the local trading MVP works.

## 2. Architecture and responsibilities

```text
HTTP client / PowerShell
       |
OrderController  --- HTTP validation, routes, status codes, DTO conversion
       |
CreateOrderCommand
       |
OrderService     --- business orchestration + @Transactional
       |             |              |
AccountRepository InstrumentRepository OrderRepository
       |             |              |
       +-------------+--------------+
                     |
                PostgreSQL

Order domain --- lifecycle invariants / applyFill / cancel / rehydrate
```

**Decisions:**

- `CreateOrderRequest` lives in `dev.tradecore.api.order`; it is a Java `record` carrying HTTP JSON, annotated with `@NotNull` and `@Positive` where needed. Its `toCommand()` converts to `CreateOrderCommand` in `dev.tradecore.service.order`.
- `OrderService` receives a **command**, not an HTTP DTO; other callers (jobs, messaging) can use it without knowing Spring MVC.
- The domain `Order` is not returned directly over HTTP. `OrderResponse.fromOrder(Order)` maps read-only domain getters into a response record in the API package.
- `OrderRepository.findById()` returns `Optional<Order>`; the **service** turns `Optional.empty()` into `OrderNotFoundException`. The API advice turns that into HTTP 404.
- Mapping helpers are in the API records for now; no mapper library or extra abstraction needed.
- Checks for account/instrument existence improve error messages; **PostgreSQL foreign keys** are the final integrity guarantee against races. Existence is **not authorization or proof of account ownership**.

## 3. Financial concepts and domain invariants

### Cash account

Use `BigDecimal`, not floating-point values, for cash. `available = balance - reserved`; require `balance >= 0` and `0 <= reserved <= balance`. The `Account` domain supports reserve, release and execution of reserved funds.

**BUY limit order:** The customer chooses quantity and **maximum price per share**. For 10 shares at limit 20, reserve `10 × 20 = 200` before execution. If the account starts with balance 1,000 and reserved 0, after order creation it has balance **1,000**, reserved **200**, available **800**. The money is *locked, not yet spent*. A later match at a lower price releases the unused reservation during settlement.

Cancellation before any fill releases the entire unspent reservation. Cancelling after partial fills releases only the remaining reservation; already purchased shares and spent cash remain. The matching/settlement system is not yet implemented.

### Order lifecycle / FSM

Order ID, account ID, instrument ID, side, quantity and limit price are stable; status and filled quantity have controlled changes. A new order starts `PENDING`, filled `0`.

| Status | Consistent filled quantity for original quantity `q` |
| --- | --- |
| `PENDING` | exactly 0 |
| `PARTIALLY_FILLED` | greater than 0 and less than q |
| `FILLED` | exactly q |
| `CANCELLED` | 0 through strictly less than q (earlier fills persist) |

Require positive IDs, quantity and price; non-null enum values; `0 <= filledQuantity <= quantity`. `applyFill(amount)` checks positive amount, terminal status, remaining amount and valid FSM transition **before** mutation. `cancel()` prevents further fills. `getRemainingQuantity()` derives `quantity - filledQuantity` and need not equal *executable* remaining quantity for cancelled orders.

**Rehydration:** `Order.createOrder(...)` initializes PENDING/zero; it must not be used to load a partly filled order or its history would be lost. `Order.rehydrate(...)` uses the existing private constructor for immutable fields, validates status/fill consistency with a Java 21 `switch`, then restores the two mutable fields. A unit test rejecting `status = FILLED`, `quantity = 100`, `filledQuantity = 40` passed.

### Trade and ledger

`Trade` is an immutable executed-match record. `CashLedgerEntry` represents immutable signed historical cash entries, distinct from balance state. They were implemented for TRADE-004; order-placement API **does not yet post ledger entries or settle actual trades**.

## 4. PostgreSQL, Flyway and repositories

### Migrations

- **V1 (merged):** `V1__create_accounts.sql`, accounts with identity ID, `NUMERIC(19,4)` cash, `reserved DEFAULT 0`, and checks for nonnegative balance/reserved and reserved <= balance.
- **V2 (local TRADE-006):** `V2__create_instruments_and_orders.sql` creates `instruments(id, symbol UNIQUE NOT NULL, name NOT NULL)` before `orders`.
- `orders` has generated `id`, `account_id REFERENCES accounts(id)`, `instrument_id REFERENCES instruments(id)`, `side`, `status DEFAULT 'PENDING'`, positive `quantity`, `filled_quantity DEFAULT 0`, positive `limit_price`. Checks cover sides BUY/SELL, four lifecycle statuses and `0 <= filled_quantity <= quantity`.
- Use SQL **snake_case**; PostgreSQL does not turn `accountId` into `account_id`. Flyway V2 was locally verified applied; **do not edit an applied V1 migration**.
- SQL checks do not fully enforce cross-field FSM consistency (e.g. FILLED with 20 of 100 executed), so domain rehydration also validates persisted rows.

### Repository contracts

| Repository | Methods / decisions |
| --- | --- |
| `AccountRepository` | `existsById()` uses `SELECT EXISTS`; `getAvailableBalance()` computes balance - reserved; `reserveFunds()` makes a single conditional SQL `UPDATE` and returns whether 1 row was modified |
| `InstrumentRepository` | `existsById()` reads the instruments table; returns boolean, no HTTP concerns |
| `OrderRepository` | `save(accountId, instrumentId, side, quantity, limitPrice)` uses PostgreSQL `INSERT ... RETURNING id`; `findById(id)` uses `jdbc.query(..., rowMapper, id).stream().findFirst()` |

Atomic cash reservation SQL:

```sql
UPDATE accounts
SET reserved = reserved + ?
WHERE id = ? AND balance - reserved >= ?;
```

`OrderRepository` maps database enums using `OrderSide.valueOf(rs.getString("side"))` / `OrderStatus.valueOf(...)` and restores with `Order.rehydrate(...)`. `jdbc.update()` returns affected row count; `queryForObject()` retrieves a single value; `query()` can yield an empty list for a missing ID. When using `INSERT ... RETURNING id`, pass all **five** parameter values in SQL column order, including `instrumentId` and `side.name()`.

## 5. TRADE-006 service and REST implementation

**POST `/api/orders`** (local implementation):

1. `@Valid @RequestBody CreateOrderRequest` checks request field values; the API maps it via `toCommand()`.
2. `@Transactional OrderService.createOrder` checks the command is not null **before** accessing fields, validates IDs, side, quantity and limit price, checks account/instrument existence.
3. **SELL is rejected** pending holdings/share-reservation support. BUY calculates `requiredFunds = quantity.multiply(limitPrice)` and atomically reserves cash using `AccountRepository`.
4. `OrderRepository.save(...)` inserts the order and returns generated ID.
5. Controller reloads it and returns `ResponseEntity.created(URI.create("/api/orders/" + id)).body(OrderResponse.fromOrder(order))`: **201 Created**, `Location`, JSON.
6. If insertion fails, Spring transaction rolls back the cash reservation.

**GET `/api/orders/{id}`:** `OrderController` calls `OrderService.getOrderById`, which calls the repository and throws `OrderNotFoundException` if absent. A found order becomes `OrderResponse` with HTTP 200; missing order yields 404.

**Error contract:** HTTP 400 for bad arguments/Bean Validation (`MethodArgumentNotValidException`), 404 for missing account/instrument/order, and generic non-leaking HTTP 500 for unexpected failures. The validation handler aggregates **all field errors** using `.collect(Collectors.joining(", "))`, instead of `.findFirst()`.

Caveats: insufficient funds currently uses a general argument exception; consider a dedicated business exception/status later. Authentication, order idempotency, holdings, currency, fees and settlement are **not yet implemented**.

## 6. Tests and confirmed observations

| Evidence | Status |
| --- | --- |
| TRADE-005 real PostgreSQL integration test and earlier 39-test suite | Reported passed; PR #32 CI passed |
| `OrderTest` rejects inconsistent rehydration | Passed locally |
| `OrderServiceIntegrationTest` — mocked order save throws after real PostgreSQL reservation; reservation rolls back to zero | Passed locally |
| `OrderCreationIntegrationTest` — real successful order save, PENDING, reserved 200 | Passed locally |
| Manual POST correct IDs: account 2, instrument 1, BUY 10 at 20 | Created order **#1**, PENDING, filled 0 |
| Manual GET `/api/orders/1` | Returned order #1 correctly |
| SQL account #2 after POST | balance **1000.0000**, reserved **200.0000**, available **800.0000** |
| Manual invalid POST: accountId -1, quantity -10, limitPrice 0 | HTTP **400**; JSON `VALIDATION_ERROR` included all three errors |
| Manual GET `/api/orders/99999999` | HTTP **404** |
| Previously run `mvn clean test` | **FAILED:** 42 tests, 0 assertion failures, **3 context errors** all in `GlobalExceptionHandlerTest` before the scoped test fix |
| First focused `GlobalExceptionHandlerTest` after scoped `@WebMvcTest` change | Spring context started but **2 of 3 tests initially failed**: expected 400/404, got 500; third 500 test passed |
| Latest focused MVC test, after explicit controller import proposed | **User reported success on 2026-12-07.** Exact test-run summary not pasted; full suite and CI for TRADE-006 still unverified |

**Do not claim TRADE-006 is finished or CI green.** The user reported the latest fix succeeded, but the complete Maven suite has not been rerun and its code has not been pushed for CI verification. A passing 500 test alone does not prove the intended controller threw the exception.

## 7. Debugging journal — what we fixed and learned

| Symptom | Cause and correction |
| --- | --- |
| JUnit/Testcontainers imports failed in **main** compilation | Integration test accidentally lived under `src/main/java`; move to `src/test/java`, where test-scoped dependencies are available |
| Integration test connected to dev DB at `localhost:5433` | Configure `@Testcontainers`, static `@Container` PostgreSQL, and Spring `@ServiceConnection` for isolated DB |
| Windows localhost 5432 conflict | Local Compose uses **127.0.0.1:5433 → container:5432** |
| SQLSTATE **28P01**, password authentication failure | Compose loaded `.env` but Maven's PowerShell process did not automatically receive `POSTGRES_PASSWORD`. Export it before `mvn spring-boot:run`; existing volume preserves initialized credentials |
| SQLSTATE **08001**, connection refused | PostgreSQL container wasn't running even though the `postgres:17` *image* existed. Fix with `docker compose up -d`, verify `docker compose ps` |
| Flyway V2 SQL draft errors | Java field declarations in SQL; `REFERENCES` misspelled; wrong FK targets; camelCase column names; extra trailing comma; bad default `quantity=0` contradicting `CHECK(quantity>0)`; corrected before migration |
| `rehydrate()` compile/logic failures | No zero-arg `Order()` constructor; immutable fields are `final`; wrong switch syntax and comparison operators. Call existing constructor, validate persisted state, then restore mutable fields |
| JDBC repository errors | Confused `queryForObject` and `query`, passed `BigDecimal.class` instead of values, omitted instrument ID, used `rs.OrderSide` instead of enum `valueOf` |
| OrderService could not compile | Missing imports for repositories, exception classes, `BigDecimal`, `OrderSide`; fixed |
| Controller called missing service method | Local `OrderService.java` changes were not saved; save file and rebuild |
| Integration-test assertion mistakes | `Optional<Order>` needs `.orElseThrow()`; compare `order.getStatus()`, not whole order; `BigDecimal.compareTo()` returns -1/0/1, not the numerical difference; call service with `CreateOrderCommand`, not `Order` |
| Manual POST unexpectedly returned 404 | We passed account=1/instrument=2, but SQL had created **account=2/instrument=1**; using actual IDs fixed the request |
| Invalid request returned HTTP 500 | Generic error advice handled `MethodArgumentNotValidException`; add specific HTTP 400 handler aggregating errors |
| Handler changes appeared ineffective | Spring Boot was not restarted after editing Java code; restart for compiled changes to take effect |
| Old MVC test context failed after adding `OrderController` | Broad `@WebMvcTest` may discover the real controller without its service; scope it to nested `TestController` |
| Focused MVC test expected 400/404, got 500 | Nested test controller likely missing from context; explicit import was proposed. **User subsequently reported success**, but full suite needs rerun |

**Debugging method:** Read the deepest `Caused by` first. Separate compiler errors, app-context errors, database connectivity, SQL errors, HTTP routing and assertions. Make one targeted change, rerun a focused test, then full suite. Record symptom → evidence → root cause → fix → confirmed result.

## 8. Latest status and exact next steps

**Previously failing:** `GlobalExceptionHandlerTest` has a nested `TestController`. After scoping `@WebMvcTest(GlobalExceptionHandlerTest.TestController.class)`, two tests initially still got 500 instead of the expected 400/404. The most recent fix proposed was:

```java
@Import({
    GlobalExceptionHandler.class,
    GlobalExceptionHandlerTest.TestController.class
})
@WebMvcTest(GlobalExceptionHandlerTest.TestController.class)
class GlobalExceptionHandlerTest { ... }
```

**Latest update (2026-12-07):** User reported success following this change, but did not paste the exact test summary. **Immediate next action:** Run `mvn clean test` to confirm all tests now pass together. If the MVC test fails again, add `.andDo(print())` after `mockMvc.perform(...)` and import `org.springframework.test.web.servlet.result.MockMvcResultHandlers.print`. Confirm the actual request handler and underlying exception; inspect `target/surefire-reports/`.

Then:

1. Get **zero errors/failures** from `mvn clean test`; consider a focused automated invalid-DTO test to guard the 400 behavior verified manually.
2. Inspect `git status` on the local TRADE-006 feature branch; ensure V2, DTOs, repositories, service/controller, exception mappings and tests are included, and `.env` isn't tracked.
3. Commit and push, open a PR referencing issue #6. Require GitHub CI green, review, then squash-merge and close the ticket. No TRADE-006 branch/PR was visible on GitHub in this review, so local work must be preserved.
4. Next: **TRADE-007**, deterministic baseline matching algorithm; then **TRADE-008**, price-time order book using `TreeMap` and FIFO queues. Holdings/settlement, idempotency, auth, Redis/Kafka/AWS follow as their real dependencies emerge.

## 9. Windows local runbook

In **`D:\TradeCore`** with Docker Desktop running:

```powershell
docker compose up -d
docker compose ps
$line = Get-Content .env | Where-Object { $_ -match '^POSTGRES_PASSWORD=' } | Select-Object -First 1
$env:POSTGRES_PASSWORD = $line.Substring('POSTGRES_PASSWORD='.Length)
mvn spring-boot:run
```

Verify schema and migrations:

```powershell
docker compose exec postgres psql -U tradecore -d tradecore -c "\dt"
docker compose exec postgres psql -U tradecore -d tradecore -c "SELECT version, description, success FROM flyway_schema_history;"
```

Focused and full tests:

```powershell
mvn "-Dtest=GlobalExceptionHandlerTest" test
mvn clean test
```

**Safety:** Never commit `.env` or real credentials. Do **not** use `docker compose down -v` to troubleshoot: `-v` deletes the persistent database volume.

## 10. Existing deeper references

- [TradeCore roadmap](https://github.com/popescu-alexandru-unilu/TradeCore/blob/main/docs/ROADMAP.md)
- [Architecture overview](https://github.com/popescu-alexandru-unilu/TradeCore/blob/main/docs/ARCHITECTURE.md)
- [ADR-0003: Order lifecycle](https://github.com/popescu-alexandru-unilu/TradeCore/blob/main/docs/decisions/0003-order-domain-lifecycle.md)
- [TRADE-004 bug log](https://github.com/popescu-alexandru-unilu/TradeCore/blob/main/docs/debugging/TRADE-004-bug-log.md)
- [TRADE-005 merged PR #32](https://github.com/popescu-alexandru-unilu/TradeCore/pull/32)
- [TRADE-006 open issue #6](https://github.com/popescu-alexandru-unilu/TradeCore/issues/6)

**Bottom line:** We have a working local simulated BUY-order API with proven database reservation and rollback. The user reports the focused MVC fix now works; TRADE-006 remains open until the full suite and its own GitHub CI pass, code is reviewed and merged.