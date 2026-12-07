# TRADE-006 — Debugging journal

- **Related ticket:** [TRADE-006](https://github.com/popescu-alexandru-unilu/TradeCore/issues/6)
- **Snapshot:** 2026-12-07
- **Evidence:** Failures reflect reported Maven output or code-review observations. The latest focused MVC fix was reported successful, but TRADE-006 code and full suite have not yet been verified by remote CI.
- **Complete context:** [TradeCore engineering handoff](../TRADECORE_HANDOFF_2026-12-07.md)

## Confirmed bugs and lessons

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

## Follow-up verification

Run `mvn "-Dtest=GlobalExceptionHandlerTest" test` (reported successful after the nested-controller import), then `mvn clean test` for the whole suite. Preserve the final test summaries in the TRADE-006 PR. If an MVC route still falls into the generic 500 handler, use `mockMvc.perform(...).andDo(print())` to see which controller and advice were invoked. Do not close the ticket until the code PR is reviewed and CI passes.
