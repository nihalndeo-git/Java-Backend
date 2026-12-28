# L072 · Timeouts

| | |
|---|---|
| **Module** | Networking and HTTP |
| **Level** | core |
| **Asked in interviews** | often |
| **Code** | [`L072_Timeouts.java`](./L072_Timeouts.java) · `./run.sh 72` |

---

## 1. The problem in plain words

A call that never returns is worse than one that fails: it keeps a thread, a connection and memory. Enough of them and your healthy service stops answering. **Many libraries wait for ever by default.**

---

## 2. Which timeout

| Timeout | Limits |
|---|---|
| Connect | setting up the connection |
| Read / socket | silence **between** bytes, not the whole response |
| Request / total | the whole call |
| Pool acquire | waiting for a free connection |
| Idle | how long an unused connection is kept |

A server that sends one byte every few seconds never trips a read timeout. You need a total one.

---

## 3. Choosing the value

Take the dependency's **p99.9 under healthy load**, add a margin. Too short: you fail good requests and retry them. Too long: you do not protect yourself.

## 4. Deadlines

The caller gives up after 1,000 ms. If each of three calls below may take 1,000 ms, you go on working for nobody. Pass the **remaining** time down:

```
total 1000 → call A used 300 → call B gets at most 700 → ...
```

## 5. A timeout says nothing about the result

The other side may have **done** the work. Retrying a payment blindly charges twice: use an idempotency key, and retry only idempotent operations, a few times, with backoff and jitter.

Java's `future.get(timeout)` stops **waiting**; the task runs on until you cancel it, and cancel only works if the code responds to interruption.

## 6. In real backend work

Set them on every client: `HttpClient.connectTimeout` plus `HttpRequest.timeout`; HikariCP `connectionTimeout`; a JDBC query or PostgreSQL `statement_timeout`; a `@Transactional(timeout = ...)`. Inner timeouts should be **shorter** than outer ones, so that the caller can still handle the failure.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Inner timeout longer than the outer | work continues for a caller that left |
| Retrying without a budget | retry storm on a struggling service |
| Swallowing `InterruptedException` | cancel no longer works |
| One timeout for all endpoints | too long for fast ones, too short for reports |

---

## 8. Interview questions

**Q1. The user's request timed out but the order exists. Why?**
The server finished after the client gave up. Make the create idempotent with a key, so the retry returns the same order.

**Q2. What is a circuit breaker?**
After many failures it stops calling for a while and fails fast, then lets a few trial calls through.

**Q3. Why jitter?**
Without it, all clients that failed together retry together.

---

## 9. Cheat-sheet

> - Every remote call has a connect and a total timeout
> - Value from the latency distribution
> - Pass the remaining deadline on
> - Timeout ≠ it did not happen
> - **#1 trap:** default settings

## 10. Try it yourself

1. Remove `cancel(true)`. Which check fails?
2. Three layers each retry three times. How many calls reach the bottom? *(27.)*
3. Find the default timeouts of the HTTP client you use at work.
