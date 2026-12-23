# L006 · Interfaces, Abstract Classes and Composition

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | basic |
| **Asked in interviews** | almost always |
| **Code** | [`L006_InterfacesAbstractClassesAndComposition.java`](./L006_InterfacesAbstractClassesAndComposition.java) · `./run.sh 6` |

---

## 1. The problem in plain words

You need to send notifications. Sometimes with retries, sometimes logged, sometimes signed, sometimes all three. How do you arrange the code so that each feature is written once and combined freely?

---

## 2. Mental model

- **Interface:** a job description. "Anyone who can `send`."
- **Abstract class:** a half-built house. Walls and wiring are there; you finish one room.
- **Composition:** building blocks that snap onto each other because they share one shape.

---

## 3. Under the hood

| | Interface | Abstract class |
|---|---|---|
| Instance fields | no | yes |
| Constructors | no | yes |
| How many can a class have | many | one |
| Method bodies | `default`, `static`, `private` | any |
| Member visibility | public (or private helpers) | any |
| Says | **can do** | **is a partly built** |

Every field in an interface is implicitly `public static final`: a constant.

**Why default methods exist:** adding a method to an interface used to break every implementation. A default lets an interface grow; this is how `List` gained `sort` and `Collection` gained `stream`.

**Conflict rules**, in order:
1. A method from a **class** wins over any default.
2. Otherwise the **more specific** interface wins.
3. Otherwise it does not compile until you override, choosing with `Name.super.method()`.

---

## 4. The journey

**Naive: inheritance per combination.** `RetryingSender`, `LoggingSender`, `RetryingLoggingSender`, `SigningRetryingLoggingSender`... With n features you can need 2^n classes.

**Better: flags.** One class with `boolean retry, log, sign` and `if`s. No explosion, but every feature edits the same method and it grows forever.

**Production: wrap.** Each feature implements `Sender` and holds another `Sender`:

```
Logging ─▶ Retrying ─▶ Signing ─▶ provider
```
This is the **decorator** pattern (module 4), and it is how Java's own IO streams are built.

---

## 5. Watch it happen

The provider fails twice. Predict the number of log lines for each arrangement:

| Arrangement | Calls to provider | Log lines |
|---|---|---|
| `Logging(Retrying(...))` | 3 | 1 |
| `Retrying(Logging(...))` | 3 | 3 |

Same parts, different behaviour. Order is part of the design.

The abstract `ReportJob.run()` is `final`, so no subclass can skip the start and done steps. This is the **template method** pattern.

---

## 6. Traps

| Trap | Better |
|---|---|
| An interface for every class "just in case" | add one when there is a second implementation, or a test seam you need |
| An abstract `BaseService` holding helpers | inject helpers as fields |
| Constants kept in an interface that classes implement | use a final class or an enum |
| Retrying something that is not safe to repeat | a payment retried may charge twice: see idempotency (module 10) |
| One huge interface | split it, so callers depend only on what they use |

---

## 7. In a real backend

- Spring injects `Sender` by interface; a test supplies a fake.
- Cross-cutting features (transactions, caching, security) are applied as wrappers around your object, through proxies (module 8).
- `JdbcTemplate`-style classes use the skeleton idea: they manage the connection and let you supply the query.

---

## 8. Interview questions

**Q1. When would you choose an abstract class?**
When implementations share state or a fixed sequence of steps, and they are closely related.

**Q2. Interfaces can have method bodies now. What still differs?**
No instance state and no constructors; a class can implement many.

**Q3. What happens if two interfaces give the same default method?**
Compile error until the class overrides it.

**Q4. What is a functional interface?**
One with exactly one abstract method, so a lambda can implement it (lesson 13).

**Q5. Composition against inheritance, in one line?**
Inheritance fixes the combination at compile time; composition assembles it at run time.

---

## 9. Cheat-sheet

> - Interface: capability, many, no state
> - Abstract class: shared state and skeleton, one only
> - Defaults: class wins → specific wins → you decide
> - Features that combine → wrappers
> - **#1 trap:** wrapping in the wrong order

---

## 10. Try it yourself

1. Add a `RateLimited` wrapper allowing 2 sends. Should it sit inside or outside `Retrying`? *(Inside if the provider's limit counts attempts; outside if your limit is on user requests.)*
2. Remove the override in `TwoUnrelated` and compile. Read the error.
3. Make `Retrying` give up immediately on `IllegalArgumentException`. Why is that right? *(A bad request will fail every time.)*
