# L160 · Circuit Breakers and Bulkheads

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | core |
| **Code** | [`L160_CircuitBreakersAndBulkheads.java`](./L160_CircuitBreakersAndBulkheads.java) · `./run.sh 160` |

---

## 1. The problem in plain words

A dependency slows down. Your threads wait on it, pile up, and now **your** service is down too, then your callers'. That is a cascading failure.

## 2. Circuit breaker

```
CLOSED ──too many failures──▶ OPEN ──after a wait──▶ HALF-OPEN
   ▲                                                    │
   └──────────── trial succeeds ────────────────────────┘
                 trial fails → OPEN again
```

Open means **fail immediately**: no waiting, and the dependency gets room to recover.

## 3. Bulkhead

Give each dependency its own limit (threads or permits), so one slow one cannot use them all. Named after the walls that stop a ship flooding entirely.

## 4. With their friends

**Timeout** first (a breaker cannot count calls that never end), then retry, breaker, limit, and a **fallback**: cached data, a default, or a clear error.

## 5. In real backend work

```java
@CircuitBreaker(name = "pricing", fallbackMethod = "lastKnownPrice")
Price price(String sku) { ... }
```

Resilience4j in Java; service meshes do some of it outside your code. Put breaker state on a dashboard.

## 6. Traps

| Trap | Effect |
|---|---|
| Counting 400s as failures | one bad client opens it for everyone |
| One breaker for many hosts or routes | healthy ones are cut off |
| A fallback that calls another fragile service | two failures |
| Never testing the open path | the fallback is broken when needed |

## 7. Interview questions

**Q1. Why half-open?** To test recovery with a few calls, not a flood.

**Q2. Breaker against retry?** Retry assumes a blip; a breaker assumes an outage.

## 8. Cheat-sheet

> - Timeout, then breaker
> - Isolate with separate limits
> - Fail fast, degrade gracefully
> - **#1 trap:** no timeout

## 9. Try it yourself

1. Use a failure **rate** over a window instead of a count.
2. Allow only one trial call in half-open under concurrency.
