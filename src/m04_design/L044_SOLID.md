# L044 · SOLID

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | core |
| **Asked in interviews** | almost always |
| **Code** | [`L044_SOLID.java`](./L044_SOLID.java) · `./run.sh 44` |

---

## 1. The problem in plain words

Code is easy to write once and hard to change for five years. SOLID is five answers to one question: **when a requirement changes, how much code do I have to touch, and what might I break?**

---

## 2. Mental model

Kitchen appliances with standard plugs. You can replace the kettle without rewiring the house, because the kettle and the wall agree on a socket, not on each other.

---

## 3. The five, each with its smell

| | Principle | In plain words | The smell |
|---|---|---|---|
| **S** | Single responsibility | one reason to change | "and" in the class description; finance and marketing both ask you to edit it |
| **O** | Open/closed | add behaviour by adding code | a growing `if/else` on a type |
| **L** | Liskov substitution | a subtype keeps the parent's promises | `UnsupportedOperationException` in an override |
| **I** | Interface segregation | do not depend on methods you do not use | an interface with 15 methods and empty implementations |
| **D** | Dependency inversion | business code depends on abstractions it owns | `new MySqlOrderRepository()` inside a service |

### Liskov in detail
A subtype may **accept more** and **promise more**, never less: no stronger preconditions, no weaker results, no surprising exceptions, no broken invariants. The compiler checks signatures only; it cannot check promises.

### Dependency inversion is not dependency injection
**Inversion** is about which way the arrow points: `OrderService` defines `OrderStore`, and the database code implements it. **Injection** is how the object is handed over (lesson 45).

---

## 4. The journey

**Naive:** `OrderManager` calculates, stores and mails. Testing a discount needs a database.

**Better:** split into classes, but the service still creates them with `new`.

**Production:** small interfaces owned by the business code, implementations passed in, and new rules added as new classes.

---

## 5. Watch it happen

The first class works, which is why nobody fixes it. The second gives identical results, and its test needs two lambdas and a list. Then a new discount arrives without editing `OrderService`. Finally `Square` compiles, overrides correctly and still breaks a caller: 16 instead of 20.

---

## 6. Traps

| Trap | Truth |
|---|---|
| An interface for every class | one implementation and no test need: skip it until you need it |
| "Single responsibility = one method" | one **reason to change** |
| Open/closed applied everywhere | guess wrong and you have flexible code nobody flexes; wait for the second variation |
| Quoting definitions in interviews | give the smell and the refactoring |

---

## 7. In a real backend

Spring services with constructor parameters are D. A `Map<String, PaymentProvider>` of beans is O. Separate read and write repositories are I.

---

## 8. Interview questions

**Q1. Give an example of violating Liskov.**
`Square extends Rectangle`, or `List.of()` in Java itself: it is a `List` whose `add` throws. (The interface marks `add` as optional, which is how it escapes on paper.)

**Q2. Which principle does a large switch on type break?**
Open/closed. Replace with polymorphism or a map of strategies. A `switch` over a **sealed** type is a fair choice when types are fixed and operations change often.

**Q3. Can you overdo SOLID?**
Yes: ten files for one rule. The aim is cheaper change, not more classes.

---

## 9. Cheat-sheet

> - S: one reason to change
> - O: add, do not edit
> - L: keep the parent's promises
> - I: small interfaces
> - D: business code owns the abstraction
> - **#1 trap:** abstraction before there is a second case

---

## 10. Try it yourself

1. Add an SMS notifier. Which existing classes change? *(None, only the wiring.)*
2. Fix the shapes: what should `Square` and `Rectangle` share? *(An immutable `Shape` with `area()`.)*
3. Find a class at work with "Manager" or "Utils" in its name and list its reasons to change.
