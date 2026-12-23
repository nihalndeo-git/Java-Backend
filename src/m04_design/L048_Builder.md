# L048 · Builder

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | beginner |
| **Asked in interviews** | often |
| **Code** | [`L048_Builder.java`](./L048_Builder.java) · `./run.sh 48` |

---

## 1. The problem in plain words

```java
new Request("https://...", "POST", null, "{}", 5000, true, false, null)
```
Which value is the timeout? What is that `false`? Java has no named or default parameters. A builder supplies both.

---

## 2. Mental model

Filling in an order form. You complete the lines you care about, the rest have defaults, and the clerk checks the **whole form** when you hand it in.

---

## 3. The alternatives and why they fall short

| Approach | Weakness |
|---|---|
| Many constructors (telescoping) | unreadable; two `String`s can be swapped silently |
| Empty constructor and setters | object is mutable and half-built for a while |
| **Builder** | more code; Lombok's `@Builder` or your IDE can write it |
| Record with a few fields | often all you need |

---

## 4. The parts that matter

1. **Required** values go into the first call; optional ones become methods.
2. **Defaults** live in the builder.
3. **`build()` validates** rules that involve several fields.
4. The product is **immutable** and copies collections.

---

## 5. The journey

**Naive:** eight constructor parameters.

**Better:** setters.

**Production:** a builder with validation and `toBuilder()` for modified copies.

In tests, builders are even more valuable: `anOrder().paid().withItems(3).build()` states only what the test cares about (**test data builder**).

---

## 6. Watch it happen

A wrong request reports all three mistakes at once. Then one builder is used twice, and the first request keeps its header. Remove `Map.copyOf` and that check fails.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Not copying collections | later builder calls change a "finished" object |
| Forgotten required value | fails only at run time; ask for it up front |
| Lombok `@Builder` with a field default | ignored unless marked `@Builder.Default` |
| Sharing a builder between threads | it is mutable |

---

## 8. Interview questions

**Q1. When would you use a builder?**
Four or more parameters, several optional, or several of the same type.

**Q2. Builder against factory?**
A factory decides **which** class. A builder controls **how** one object is assembled, step by step.

**Q3. Name builders in the JDK.**
`HttpRequest.newBuilder()`, `Calendar.Builder`, `Stream.builder()`. `StringBuilder` assembles in steps too, though not for a validated product.

---

## 9. Cheat-sheet

> - Required first, optional by name
> - Validate in `build()`
> - Copy collections, return an immutable object
> - **#1 trap:** a builder for two fields

---

## 10. Try it yourself

1. Remove `Map.copyOf` and see which check catches it.
2. Write a test data builder for an `Order`.
3. Make forgetting `method` a **compile** error. *(Staged builder: each step returns an interface that offers only the next required method.)*
