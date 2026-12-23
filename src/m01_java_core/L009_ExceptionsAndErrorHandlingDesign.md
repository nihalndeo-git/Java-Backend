# L009 · Exceptions and Error Handling Design

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L009_ExceptionsAndErrorHandlingDesign.java`](./L009_ExceptionsAndErrorHandlingDesign.java) · `./run.sh 9` |

---

## 1. The problem in plain words

Networks drop, inputs are wrong, disks fill. Error handling decides whether that becomes a clear message and a clean recovery, or a silent wrong answer found three weeks later.

---

## 2. Mental model

A fire alarm. It should ring, say where, and reach someone who can act. Muffling it (`catch {}`) is worse than the fire being loud.

---

## 3. Under the hood

```
Throwable
├── Error                  the JVM is in trouble (OutOfMemoryError): do not catch
└── Exception
    ├── RuntimeException   unchecked: usually a bug or an unrecoverable condition
    └── (others)           checked: the compiler forces you to handle or declare
```

**try-with-resources** closes every `AutoCloseable` in reverse order of opening, however the block ends. If the block and a `close` both fail, the block's exception is thrown and the other is attached as **suppressed**.

**Cost:** creating an exception records the call stack. That dominates its price, so exceptions should not steer normal control flow, such as ending a loop.

---

## 4. The journey

**Naive**
```java
try { pay(order); } catch (Exception e) { }
```
The order looks paid. Nothing in the logs.

**Better:** log it. Now you know, but the caller still thinks it worked.

**Production:**
- catch only what you can **act on**: retry, fall back, translate;
- translate low-level errors into domain ones, **keeping the cause**;
- let the rest travel to **one** handler at the edge, which logs once and maps to a response.

---

## 5. Watch it happen

Predict the order of the four events, and which of the two failures is thrown. Then see `swallowing()` return `"all good"` while the database is down.

---

## 6. Traps

| Trap | Why it hurts |
|---|---|
| Empty catch | failures disappear |
| `catch (Exception e)` everywhere | catches bugs together with expected failures |
| Log **and** rethrow at each layer | one failure, five stack traces |
| `return` or `throw` in `finally` | replaces the real exception |
| `new X("failed")` without the cause | the trail is cut |
| Catching `InterruptedException` and ignoring it | the thread never stops; call `Thread.currentThread().interrupt()` |
| Internal messages sent to clients | leaks table names and paths |
| `log.error(e.getMessage())` | no stack trace; pass the exception itself |

---

## 7. In a real backend

| Situation | Response |
|---|---|
| bad input | 400, say which field |
| not found | 404 |
| state conflict | 409 |
| dependency down | 503, safe to retry later |
| anything else | 500, generic message, full detail in the log with a request id |

In Spring this single edge is `@RestControllerAdvice`. A related trap: `@Transactional` rolls back on unchecked exceptions by default, **not** on checked ones.

---

## 8. Interview questions

**Q1. Checked against unchecked?**
Checked must be handled or declared; use them when the caller can realistically recover. Much modern code prefers unchecked, because checked ones do not pass through lambdas and pile up in signatures.

**Q2. Does `finally` always run?**
Not if the JVM exits (`System.exit`), crashes or is killed.

**Q3. `throw` against `throws`?**
Throw one now; declare that a method may.

**Q4. `final`, `finally`, `finalize`?**
No reassigning or overriding; a block that runs on exit; a deprecated clean-up hook you should not use.

---

## 9. Cheat-sheet

> - Catch what you can act on
> - Keep the cause
> - Log once, at the edge
> - try-with-resources for anything closeable
> - **#1 trap:** the empty catch

---

## 10. Try it yourself

1. Make both resources fail on close and no exception in the body. What is thrown and what is suppressed? *(The first close to fail, the statement's, is thrown; the connection's is suppressed.)*
2. Add `ConflictException` mapped to 409.
3. Write `retry(Callable, attempts)` that retries only `PaymentUnavailable`.
