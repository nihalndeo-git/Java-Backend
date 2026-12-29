# L146 · Retries, Backoff and Dead Letter Queues

| | |
|---|---|
| **Module** | Messaging and Async Processing |
| **Level** | core |
| **Code** | [`L146_RetriesBackoffAndDeadLetterQueues.java`](./L146_RetriesBackoffAndDeadLetterQueues.java) · `./run.sh 146` |

---

## 1. The problem in plain words

A call fails. Trying again often works. Trying again **badly** turns a small wobble into an outage.

## 2. What to retry

Retry timeouts, connection errors, `429`, `503`. Do **not** retry validation errors or `403`: they will fail identically.

## 3. Backoff with jitter

```
delay = random(0, min(cap, base × 2^attempt))
```

Exponential growth gives the service room; **jitter** stops thousands of clients returning in step.

## 4. Limits

- A maximum number of attempts and an overall deadline.
- A **retry budget**: for example retries at most 10% of requests.
- Retry at **one** layer. Three layers of 3 attempts make 27 calls.

## 5. Dead letter queue

After the last attempt, move the message aside with the error and attempt count. The main queue keeps flowing. A DLQ needs an **alert** and a way to replay, or it is just a slower delete.

## 6. In real backend work

Resilience4j or Spring Retry for calls; broker features or retry topics for messages. A **circuit breaker** stops calling a dependency that is clearly down.

## 7. Traps

| Trap | Effect |
|---|---|
| Immediate retries | you attack your own dependency |
| Infinite retry of a poison message | the partition stops |
| Retrying non-idempotent writes | duplicates |
| Sleeping inside a transaction | connections and locks held |

## 8. Interview questions

**Q1. Why jitter?** Without it, clients that failed together retry together.

**Q2. Retry topic and ordering?** Later messages overtake the failed one. If order matters, block the key instead.

## 9. Cheat-sheet

> - Transient only
> - Exponential + jitter + cap
> - One layer retries
> - **#1 trap:** retry storms

## 10. Try it yourself

1. Add an overall deadline.
2. How many calls for 4 layers with 3 attempts each? *(81.)*
