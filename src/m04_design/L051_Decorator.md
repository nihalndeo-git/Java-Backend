# L051 · Decorator

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | core |
| **Asked in interviews** | often, usually compared with proxy |
| **Code** | [`L051_Decorator.java`](./L051_Decorator.java) · `./run.sh 51` |

---

## 1. The problem in plain words

A price service should be cached. Elsewhere it should be retried. In a third place both, plus metrics. With inheritance you get `CachingRetryingPrices`, `RetryingMeteredPrices`, ...: one class per combination.

**Decorator:** each extra is a wrapper with the **same interface**. You stack the ones you need.

---

## 2. Mental model

Clothes. Shirt, pullover, raincoat: each layer adds something, and you remain the same person for everyone who talks to you. The order matters too: the raincoat belongs on the outside.

---

## 3. The structure

```
caller ─► Caching ─► Retrying ─► RemotePrices
             └── all three are a PriceSource ──┘
```
A decorator **is** a `PriceSource` and **has** a `PriceSource`. It does something before or after, and otherwise passes the call on.

---

## 4. The journey

**Naive:** put the cache, the retry loop and the counter straight into `RemotePrices`. Works, but cannot be combined or tested separately.

**Better:** subclasses. With 4 features there are 15 combinations.

**Production:** one decorator per feature, put together in **one** place (the configuration). Business code only knows the interface.

---

## 5. Watch it happen

| Stack | Counter after 10 equal requests |
|---|---|
| `Counting(Caching(remote))` | 10: requests |
| `Caching(Counting(remote))` | 1: cache misses |

Neither is wrong. They answer different questions. The same thinking applies to retry and timeout: a timeout **inside** the retry limits each attempt, **outside** it limits everything together.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Wrong order | cached errors, or metrics that measure something else |
| Interface with 20 methods | each decorator must pass on 20 methods |
| `instanceof` on the concrete class | false as soon as someone wraps it |
| Retry around something not idempotent | the customer pays twice |
| Decorators with a call order they rely on | then it is one class, not three |

---

## 7. In a real backend

- `java.io`: `new BufferedReader(new InputStreamReader(new GZIPInputStream(...)))`
- `Collections.unmodifiableList(list)`, `Collections.synchronizedMap(map)`
- Resilience4j: `Decorators.ofSupplier(s).withRetry(r).withCircuitBreaker(cb)`
- Servlet: `HttpServletRequestWrapper`

In Spring, one often lets annotations do the same (`@Cacheable`, `@Retryable`): there a **proxy** does the wrapping (lesson 53).

---

## 8. Interview questions

**Q1. Decorator against proxy?**
Same shape, different purpose. A decorator **adds** behaviour, and the caller puts the stack together. A proxy **controls access** (lazy, remote, rights, transaction), and the caller usually does not know it is there.

**Q2. Decorator against inheritance?**
Inheritance is fixed at compile time and per class. Decorators are combined at run time and per object.

**Q3. Which SOLID principles?**
Single responsibility (one extra per class) and open/closed (new extra, no change to the old).

---

## 9. Cheat-sheet

> - Is-a **and** has-a the same interface
> - One extra per wrapper, assembled in one place
> - Think about the order out loud
> - **#1 trap:** retry around non-idempotent calls

---

## 10. Try it yourself

1. Swap to `Retrying(Caching(remote))`. Does the result change here? *(No: the cache stores only successes. With a cache that also stores failures it would matter a lot.)*
2. Write a `Fallback` decorator that returns the last known price in case of an error. Where does it belong? *(Outside the retry.)*
3. Write `Retrying` as a function `UnaryOperator<PriceSource>` and build the stack with `andThen`.
