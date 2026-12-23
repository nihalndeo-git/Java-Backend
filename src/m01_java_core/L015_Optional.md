# L015 · Optional

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | basic |
| **Asked in interviews** | often |
| **Code** | [`L015_Optional.java`](./L015_Optional.java) · `./run.sh 15` |

---

## 1. The problem in plain words

`User find(String id)` might return `null`. Nothing in the signature says so, and the caller finds out with a `NullPointerException` somewhere else.

---

## 2. Mental model

A gift box that may be empty. You can see it is a box, so you know to look before using what is inside.

---

## 3. Under the hood

`Optional<T>` holds a value or nothing.

| Create | Transform | Unwrap |
|---|---|---|
| `of(v)` (not null) | `map` | `orElse(value)` |
| `ofNullable(v)` | `flatMap` (function returns Optional) | `orElseGet(supplier)` |
| `empty()` | `filter` | `orElseThrow(supplier)` |
| | `stream` | `ifPresentOrElse` |

`map` on an empty Optional does nothing, so a whole chain is safe.

---

## 4. The journey

**Naive**
```java
if (user != null && user.getAddress() != null && user.getAddress().getCity() != null) ...
```
**Better:** return `Optional<User>` so callers cannot forget the missing case.

**Production:** `Optional` for **return values** that may be absent; `requireNonNull` at boundaries; empty collections instead of null collections.

---

## 5. Watch it happen

`orElse(buildDefault())` runs `buildDefault` even though the user exists, because Java evaluates arguments before the call. If that method queried a database or created a record, this would be a real bug.

---

## 6. Traps

| Trap | Instead |
|---|---|
| `isPresent()` then `get()` | `map`, `orElseThrow`, `ifPresent` |
| `Optional` fields or parameters | allow the field to be null internally, or overload |
| `Optional<List<T>>` | return an empty list |
| Returning `null` from an `Optional` method | return `Optional.empty()` |
| `orElse(expensiveCall())` | `orElseGet` |
| Comparing Optionals with `==` | it is a value; use `equals` |

---

## 7. In a real backend

`repository.findById(id).orElseThrow(() -> new OrderNotFound(id))` is the standard shape, turning absence into a 404 at the edge (lesson 9). Note that absence and failure differ: a database error must not become `Optional.empty()`.

---

## 8. Interview questions

**Q1. `orElse` against `orElseGet`?**
Eager against lazy.

**Q2. `map` against `flatMap`?**
`flatMap` when the function already returns an Optional, avoiding `Optional<Optional<T>>`.

**Q3. Why not use Optional for fields?**
It was designed for return types, adds an object, and is not serialisable.

---

## 9. Cheat-sheet

> - Return type, not field or parameter
> - `map` chain, then `orElse...`
> - Empty collection over null
> - **#1 trap:** `orElse` with a side effect

---

## 10. Try it yourself

1. Add `Optional<String> postcode()` to `Address` and print it with `flatMap`.
2. Rewrite `cityOf` with `if` statements and compare.
3. What does `Optional.ofNullable(null).map(x -> 1).isPresent()` print? *(false.)*
