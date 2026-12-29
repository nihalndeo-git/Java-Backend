# L227 · Serving AI Behind a Java Backend

| | |
|---|---|
| **Module** | Evals and AI in Production |
| **Level** | core |
| **Code** | [`L227_ServingAIBehindAJavaBackend.py`](./L227_ServingAIBehindAJavaBackend.py) · `./run.sh 227` |

---

## 1. The problem in plain words

Your system is in Java, the AI parts are often in Python. Join them without making your service fragile.

## 2. Options

| Option | When |
|---|---|
| Call the model API **from Java** | the logic is prompt plus call; an official Java SDK exists |
| A separate **Python service** | you need Python's ML libraries or own models |
| Queue and worker | long jobs; answer `202` and notify |

Do not add a second service only to forward a request.

## 3. Treat it as a slow, unreliable dependency

Timeouts, bounded concurrency, circuit breaker, fallback, idempotency keys. **Never** hold a database transaction open across a model call.

## 4. Streaming through

Model → Python (`StreamingResponse`) → Java (`SseEmitter` or WebFlux) → browser. Propagate cancellation all the way.

## 5. Threads

A call can take many seconds. With platform threads a small pool is exhausted quickly; virtual threads or async clients help, but the provider's rate limit still needs a semaphore.

## 6. Contracts

A versioned schema between the services; a trace id on every hop.

## 7. Traps

| Trap | Effect |
|---|---|
| Call inside `@Transactional` | connection pool exhausted |
| No timeout | threads pile up |
| Key passed to the front end | stolen |

## 8. Interview questions

**Q1. 50 requests a second at 8 s each?** About 400 in flight: async or virtual threads, plus limits and likely a queue.

**Q2. The AI service is down. What happens?** The core flow still works; the AI part degrades.

## 9. Cheat-sheet

> - Remote, slow, fallible
> - No transaction across it
> - Bound and fall back
> - **#1 trap:** holding a connection while waiting

## 10. Try it yourself

1. Add a circuit breaker.
2. Turn the slow path into a job with a status URL.
