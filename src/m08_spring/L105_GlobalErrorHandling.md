# L105 · Global Error Handling

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | core |
| **Code** | [`L105_GlobalErrorHandling.java`](./L105_GlobalErrorHandling.java) · `./run.sh 105` |

---

## 1. The problem in plain words

Every endpoint can fail. Without one plan you get stack traces in responses, different shapes per team and `200` with an error inside.

## 2. In Spring

```java
@RestControllerAdvice
class ApiErrors {

    @ExceptionHandler(OrderNotFound.class)
    ProblemDetail notFound(OrderNotFound e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalid(MethodArgumentNotValidException e) { ... field errors ... }

    @ExceptionHandler(Exception.class)                     // the net
    ProblemDetail unexpected(Exception e) {
        String id = UUID.randomUUID().toString();
        log.error("errorId={}", id, e);                    // details go to the log
        ...return 500 with only the id...
    }
}
```

The most specific handler wins.

## 3. The response shape

**Problem Details** (RFC 9457):

```json
{"type":"https://example.com/errors/out-of-stock","title":"Out of stock",
 "status":409,"detail":"Only 2 left","instance":"/orders/81"}
```

## 4. Which status

| Situation | Status |
|---|---|
| Bad input | 400 |
| Not logged in / not allowed | 401 / 403 |
| Not found | 404 |
| State conflict, duplicate | 409 |
| Our fault | 500 |
| A dependency failed | 502 or 503 |

## 5. Traps

| Trap | Effect |
|---|---|
| Returning `e.getMessage()` for any exception | SQL and internals leak |
| Catching and logging at every layer | the same error five times |
| Swallowing | silent data loss |
| Handler expected to catch filter errors | it does not see them |

Log once, where it is handled.

## 6. Interview questions

**Q1. `@ControllerAdvice` against try/catch in each controller?**
One place, one format; controllers stay about the success path.

**Q2. Checked or unchecked exceptions for business errors?**
Spring services usually use unchecked ones; note that they also trigger rollback.

**Q3. How does support find the cause of a 500?**
By the error or trace id in the response and the log.

## 7. Cheat-sheet

> - One advice, one format
> - Specific before general
> - Log detail, return an id
> - **#1 trap:** leaking internals

## 8. Try it yourself

1. Add a duplicate-order exception mapped to 409.
2. Remove the general handler: what reaches the client?
3. Should a 404 be logged as an error? *(Usually not: it is normal traffic.)*
