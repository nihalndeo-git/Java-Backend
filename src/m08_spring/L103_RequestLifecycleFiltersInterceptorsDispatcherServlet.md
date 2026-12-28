# L103 · Request Lifecycle: Filters, Interceptors, DispatcherServlet

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | core |
| **Code** | [`L103_RequestLifecycleFiltersInterceptorsDispatcherServlet.java`](./L103_RequestLifecycleFiltersInterceptorsDispatcherServlet.java) · `./run.sh 103` |

---

## 1. The problem in plain words

Logging, authentication and tracing apply to many endpoints. Where do they go, and in what order do things happen?

## 2. The path of a request

```
client → servlet container → FILTERS → DispatcherServlet
        → handler mapping → INTERCEPTOR preHandle → argument conversion + validation
        → CONTROLLER → return value written → interceptor after → filters (on the way back)
exceptions from the handler → @ControllerAdvice
```

`DispatcherServlet` is the single front door that finds the handler.

## 3. Filter, interceptor or aspect

| | Sees | Use for |
|---|---|---|
| **Filter** | raw request and response, every path | security, CORS, request id, compression |
| **Interceptor** | the chosen handler | per-handler checks, timing |
| **Aspect** | a method call | business cross-cutting concerns |

```java
class RequestIdFilter extends OncePerRequestFilter {
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) ... {
        MDC.put("requestId", UUID.randomUUID().toString());
        try { chain.doFilter(req, res); }
        finally { MDC.remove("requestId"); }          // threads are reused
    }
}
```

## 4. Why `finally`

Pool threads serve many requests. A thread-local left behind belongs to the **next** user.

## 5. Traps

| Trap | Effect |
|---|---|
| Not calling `chain.doFilter` | empty response |
| Reading the request body in a filter | the controller finds it consumed |
| Expecting `@ControllerAdvice` to catch filter errors | it does not |
| Wrong filter order | logging misses rejected requests |

## 6. Real use

Spring Security is a chain of filters. That is why a rejected request never reaches your controller.

## 7. Interview questions

**Q1. Filter against interceptor?**
The filter belongs to the servlet container and runs before Spring MVC chooses a handler; the interceptor knows the handler.

**Q2. How does the request reach the right method?**
The handler mapping matches path, method and content types; adapters resolve the arguments.

**Q3. How is one request traced through logs?**
A request or trace id put in the logging context by a filter and passed to downstream calls.

## 8. Cheat-sheet

> - Filters → servlet → interceptor → controller, then back
> - Clean thread-locals in `finally`
> - **#1 trap:** leaking context to the next request

## 9. Try it yourself

1. Put the auth filter first. What does logging lose?
2. Remove the `finally` and find the leak.
3. Where would you add rate limiting?
