# L054 · Template Method and Chain of Responsibility

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | core |
| **Asked in interviews** | medium; the chain also as "how do filters work?" |
| **Code** | [`L054_TemplateMethodAndChainOfResponsibility.java`](./L054_TemplateMethodAndChainOfResponsibility.java) · `./run.sh 54` |

---

## 1. The problem in plain words

Both patterns organise **steps**:

- **Template method:** the procedure is always the same, only single steps differ. Every import opens, reads, checks, saves, closes. Only the reading depends on the format.
- **Chain of responsibility:** a request passes several stations. Each may handle it, change it, stop it or pass it on.

---

## 2. Mental model

- Template: a **form**. The order of the fields is printed, you fill in the gaps.
- Chain: **airport security**. Ticket, passport, luggage. Whoever fails at one point does not reach the next.

---

## 3. The structure

```
Template:   Importer.run()  final:  open → parse() → isValid() → save → close
                                           ▲ abstract    ▲ hook with a default

Chain:      log ──► auth ──► controller
            log ◄── auth ◄──     response comes back the same way
```

---

## 4. The journey

**Template method**
1. *Naive:* copy the import class per format. One of the copies forgets `close()`.
2. *Better:* abstract class with a `final` skeleton.
3. *Often best:* pass the open step as a **function**. No inheritance, and several steps can be combined freely. `JdbcTemplate.query(sql, rowMapper)` works like this.

**Chain**
1. *Naive:* all checks at the start of each controller method.
2. *Production:* a list of filters, configured in one place.

---

## 5. Watch it happen

- A subclass throws an exception, and the log still says `open, close`: the skeleton guarantees it.
- Allowed request: `log in, auth, controller, log out 200`. The code **after** `next.handle(...)` runs on the way back.
- With `auth` before `logging`, a refused request leaves no trace in the log. Attacks would be invisible. Order is a decision.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Skeleton not `final` | someone overrides it and loses `close()` |
| Abstract method called in the constructor | runs before the subclass's fields are set |
| Ten hooks | nobody understands which combination is valid |
| Filter forgets `next` | empty response, hard to find |
| Filter calls `next` twice | the order is created twice |
| Nobody in the chain feels responsible | request disappears; put a default at the end |

---

## 7. In a real backend

- **Template:** `HttpServlet.service()` calls `doGet`/`doPost`; `AbstractRoutingDataSource`; JUnit's lifecycle `@BeforeEach` → test → `@AfterEach`
- **Chain:** servlet `Filter`, the Spring Security filter chain, Spring `HandlerInterceptor`, Netty's pipeline, middleware in Express

Spring Security is one long chain. That is why a wrong filter order shows up as 401 or 403 although the controller is right.

---

## 8. Interview questions

**Q1. Template method against strategy?**
The template uses **inheritance**: fixed at compile time, the skeleton lies in the parent. Strategy uses **composition**: exchangeable at run time. If in doubt, strategy (or a lambda).

**Q2. Chain against decorator?**
Built the same way. A decorator normally always passes the call on and adds something. A link in the chain is expected to be able to **stop**.

**Q3. What is a hook?**
A method with a harmless default that subclasses may override but do not have to.

---

## 9. Cheat-sheet

> - Template: final skeleton + abstract steps + hooks; often a lambda is enough
> - Chain: each link gets `next` and decides
> - Before `next` = way in, after `next` = way back
> - **#1 trap:** the order of the filters

---

## 10. Try it yourself

1. Write a filter that turns every exception from further inside into status 500. Where does it belong? *(Outside, but inside logging, so that the 500 is logged.)*
2. Write a rate limit filter (3 requests per user). Before or after auth? *(Per user: after. Per IP address: before.)*
3. Change `Importer` so that the parser comes in through the constructor. Which class disappears? *(Both subclasses.)*
