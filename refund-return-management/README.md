# Refund & Return Management Module

A Spring Boot module for managing the full lifecycle of product returns
and refunds in an e-commerce backend.

## Assumptions

- **`Order` / `OrderItem` are stubs.** In a real system these would live in
  an existing Order/Checkout module and be referenced, not redefined. The
  stubs here only carry the fields the return/refund workflow needs
  (customer id, delivered date, line items with price/quantity snapshots).
- **The return window is anchored on `deliveredDate`**, not order date —
  a return can't be requested until `deliveredDate` is set, and expires
  `app.return-policy.window-days` days after that (default 30, see
  `application.yml`).
- **Restocking fee** only applies to items reported as `DAMAGED`, as a
  configurable percentage (`app.return-policy.damaged-restocking-fee-rate`,
  default 15%). Real systems might vary this by category/reason — this is
  a simplification.
- **"No return needed" refunds** (e.g. digital goods) are modeled as a
  boolean flag (`ReturnItem.noReturnNeeded`) rather than a separate entity,
  since it only changes one rule (skip the "must be received" check).
- **One refund per return request.** A `ReturnRequest` has at most one
  `Refund` (`@OneToOne`). If you need partial/multiple refunds per return,
  that relationship would need to become `@OneToMany`.

## Data model / ER summary

```
Order (1) ──< OrderItem (many)
Order (1) ──< ReturnRequest (many)
ReturnRequest (1) ──< ReturnItem (many) ──> OrderItem (many-to-one)
ReturnRequest (1) ──── Refund (0..1)
Refund (1) ──< RefundTransaction (many)   [audit trail of gateway attempts]
```

## Return lifecycle (state machine)

```
REQUESTED → UNDER_REVIEW → APPROVED → ITEM_RECEIVED → REFUND_INITIATED → REFUND_COMPLETED
                         └→ REJECTED → CLOSED
```

Enforced centrally in `ReturnStateMachine` — every controller action calls
`assertTransitionAllowed(current, target)` before mutating status, so an
invalid jump (e.g. `REQUESTED` straight to `APPROVED`) throws
`InvalidStateTransitionException` → HTTP 409.

## Running locally

```bash
mvn spring-boot:run
```

Uses an in-memory H2 database by default (see `application.yml`); the
commented-out block at the bottom of that file shows the PostgreSQL
settings to swap in for production.

## Running the tests

```bash
mvn test
```

`ReturnStateMachineTest` covers every legal/illegal transition.
`ReturnServiceImplTest` covers refund-amount and restocking-fee
calculation, and the "item must be received before refund" rule
(including its digital-goods exemption).

## A few Spring/Java things worth knowing (since you're picking up Java)

- **`record` (used for all DTOs)**: a Java class that's just immutable
  data — `record ReturnItemRequestDto(Long orderItemId, ...)` auto-generates
  the constructor, getters (`.orderItemId()`), `equals`/`hashCode`/`toString`.
  Perfect for request/response payloads that don't need behavior.
- **`@RestControllerAdvice` + `@ExceptionHandler`**: lets you catch
  exceptions thrown *anywhere* in your `@RestController`s in one place
  (`GlobalExceptionHandler`) and turn them into consistent JSON error
  responses, instead of try/catch in every controller method.
- **Constructor injection (no `@Autowired`)**: when a class has exactly
  one constructor, Spring automatically injects its dependencies through
  it — no annotation needed. This is preferred over field injection
  because it makes dependencies explicit and the class testable without
  a Spring context (see how the unit tests `new` up `ReturnServiceImpl`
  directly with mocks).
- **`@Transactional`**: wraps a service method in a database transaction —
  if anything throws partway through (e.g. after creating a `Refund` but
  before saving the parent), everything rolls back instead of leaving
  half-written data.
- **`@CreatedDate` / `@LastModifiedDate` + `@EnableJpaAuditing`**: Spring
  Data JPA fills these timestamp fields in automatically on
  /update, no manual `setCreatedAt(LocalDateTime.now())` needed.
- **`@ConfigurationProperties`** (`ReturnPolicyProperties`): binds a block
  of `application.yml` (`app.return-policy.*`) directly to a Java object's
  fields, so business rules like the return window are configurable
  without touching code.
