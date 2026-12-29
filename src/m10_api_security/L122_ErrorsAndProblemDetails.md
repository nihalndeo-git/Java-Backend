# L122 · Errors and Problem Details

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | core |
| **Code** | [`L122_ErrorsAndProblemDetails.java`](./L122_ErrorsAndProblemDetails.java) · `./run.sh 122` |

---

## 1. The problem in plain words

When a request fails, the caller needs to know **what went wrong, whose fault it is, and whether to try again**. A stack trace answers none of these and leaks your insides.

## 2. Problem Details (RFC 9457)

A standard JSON shape, sent as `application/problem+json`:

```json
{
  "type": "https://api.example.com/problems/insufficient-funds",
  "title": "Insufficient funds",
  "status": 409,
  "detail": "Balance 30, price 50",
  "instance": "/payments/981",
  "traceId": "a1b2c3"
}
```

`type` is the stable code that programs branch on. `title` and `detail` are for people. Extra fields are allowed.

## 3. Whose fault, and retry?

| Class | Fault | Retry? |
|---|---|---|
| 4xx | caller | not unchanged (`429` and `408` are exceptions) |
| 5xx | server | often, with backoff, if the call is idempotent |

Send `Retry-After` with `429` and `503`.

## 4. In Spring

```java
@RestControllerAdvice
class Errors {
    @ExceptionHandler(InsufficientFunds.class)
    ProblemDetail handle(InsufficientFunds e) {
        var p = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        p.setType(URI.create("https://api.example.com/problems/insufficient-funds"));
        return p;
    }
}
```

One place maps domain exceptions to HTTP, so services stay free of web concerns.

## 5. In real backend work

- Return **all** validation errors at once, each with its field.
- Log the full exception with a trace id; send the caller only the id.
- Treat the list of `type` values as part of your contract.

## 6. Traps

| Trap | Effect |
|---|---|
| `catch (Exception e) { return ok(); }` | failures become invisible |
| SQL or stack traces in the body | a map for an attacker |
| Clients matching on message text | rewording breaks them |
| `404` for a database outage | callers believe the data is gone |

## 7. Interview questions

**Q1. 401 against 403?** 401: I do not know who you are. 403: I do, and no.

**Q2. 400 against 422?** 400: cannot parse it. 422: parsed, but the content is invalid.

**Q3. Why a trace id?** It joins the user's report to your logs without exposing anything.

## 8. Cheat-sheet

> - `type` for machines, `detail` for people
> - 4xx caller, 5xx us
> - Never leak internals
> - **#1 trap:** 200 on failure

## 9. Try it yourself

1. Add `RateLimited` with a `retryAfter` value.
2. Which status for a stale `If-Match`? *(412.)*
