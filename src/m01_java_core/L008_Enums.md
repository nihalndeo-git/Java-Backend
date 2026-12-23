# L008 · Enums

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | basic |
| **Code** | [`L008_Enums.java`](./L008_Enums.java) · `./run.sh 8` |

---

## 1. The problem in plain words

An order has a status. As a `String` it can be `"PIAD"`. As an `int` nobody knows what 3 means. An enum is a type with a **fixed, named set of values**.

---

## 2. Mental model

The days of the week: you cannot invent an eighth, and each one can carry its own information.

---

## 3. Under the hood

An enum is a class. Each constant is **one instance**, created when the class is initialised. So:

- compare with `==` (safe even against null);
- constants can have fields, constructors and methods, even per-constant method bodies;
- it cannot be extended, and nobody can `new` another.

| Method | Gives |
|---|---|
| `name()` | the declared identifier |
| `ordinal()` | position, starting at 0 |
| `values()` | a **new** array each call |
| `valueOf(s)` | the constant, or `IllegalArgumentException` |

`EnumSet` is stored as a bit mask and `EnumMap` as an array indexed by ordinal: both are compact and fast.

---

## 4. The journey: persisting a status

**Naive:** store `ordinal()`. Then somebody inserts `AWAITING_PAYMENT` in the middle and **every stored PAID order becomes unpaid**, with no error.

**Better:** store `name()`. Survives reordering; breaks if a constant is renamed.

**Production:** an explicit stable code (`"P"`), looked up through a map, with a defined answer for unknown codes.

In JPA this is `@Enumerated`. Its default is `ORDINAL`, so always write `@Enumerated(EnumType.STRING)` or use a converter.

---

## 5. Watch it happen

`OrderStatus.next()` puts the whole lifecycle in one place. Because the switch has no `default`, adding a constant fails to compile until you say what may follow it.

---

## 6. Traps

| Trap | Fix |
|---|---|
| `ordinal()` in a database, API or file | names or explicit codes |
| `valueOf` on user input | catch it, or look up in a map and return 400 |
| Mutable fields in constants | they are global state shared by all threads |
| A constructor reading the enum's own static map | not initialised yet: fill the map in a `static` block |
| Clients that reject unknown values | plan for new constants before you add them |

---

## 7. In a real backend

- **State machines** for orders, payments and jobs. Enforce the transition in the database too: `UPDATE ... SET status='SHIPPED' WHERE id=? AND status='PAID'`, then check one row changed.
- **Strategy tables:** `Map<Plan, RateLimiter>` as an `EnumMap`.
- **Singleton:** a one-constant enum is safe against reflection and serialisation creating a second instance.

---

## 8. Interview questions

**Q1. Why is a single-element enum a good singleton?**
The JVM creates it once, thread-safely, and serialisation and reflection cannot make another.

**Q2. `==` or `equals`?**
`==`: one instance per constant, null safe, and the compiler rejects comparing different enum types.

**Q3. Can an enum implement an interface? Extend a class?**
Implement, yes. Extend, no: it already extends `Enum`.

**Q4. Why `EnumMap` over `HashMap`?**
No hashing, compact, iterates in declaration order.

---

## 9. Cheat-sheet

> - A class with fixed instances
> - Persist a code or name, never the ordinal
> - `EnumSet` and `EnumMap`
> - Exhaustive switch, no `default`
> - **#1 trap:** `ordinal()` on disk

---

## 10. Try it yourself

1. Add `REFUNDED`, reachable from `DELIVERED`. What did the compiler ask you to do? *(Add a case for it in `next()`.)*
2. Add a `monthlyPrice` to `Plan` and a method returning the cheapest plan that covers a given daily volume.
3. Make `Plan.fromCode` case-insensitive without changing the stored codes.
