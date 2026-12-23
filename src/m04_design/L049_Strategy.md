# L049 · Strategy

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | beginner |
| **Asked in interviews** | very often; the most useful pattern in practice |
| **Code** | [`L049_Strategy.java`](./L049_Strategy.java) · `./run.sh 49` |

---

## 1. The problem in plain words

There are several ways to do one job, and you choose at run time: shipping methods, payment providers, discount rules. An `if` chain grows with each one and gets copied wherever the choice matters.

---

## 2. Mental model

A navigation app: fastest, shortest or no tolls. The same question goes to a different algorithm, and the screen does not care which.

---

## 3. The structure

```
Checkout ──uses──► ShippingStrategy (interface)
                     ├── PerWeight(300, 10)
                     ├── PerWeight(900, 25)     same class, different settings
                     └── Drone
```
Three roles: the **context** (Checkout), the **strategy** interface, the **concrete strategies**. A map from key to strategy replaces the `if` chain.

---

## 4. The journey

**Naive:** `if/else` on a string.

**Better:** a `switch` over an enum, so the compiler finds missing cases.

**Production:** strategies in a map. If a strategy is one stateless function, use a lambda. If it has settings, rules or dependencies, give it a class with a name.

**When to stay with the switch:** two or three cases that rarely change. Direct code is easier to read.

---

## 5. Watch it happen

First, the program shows the refactoring did not change the results: compare old and new on several inputs. That is how to refactor safely. Then it does what the `if` chain could not: ask **all** strategies and choose the cheapest.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Strategy holds per-request state | shared between threads; pass it as a parameter |
| Interface with parameters only one strategy needs | leaking details; pass a context object |
| The `if` chain moves into a "selector" | nothing gained; use a map |
| Silent default for an unknown key | wrong price instead of an error |

---

## 7. In a real backend

```java
@Service
class Checkout {
    Checkout(List<ShippingStrategy> all) { // Spring injects every implementation
        byKey = all.stream().collect(toMap(ShippingStrategy::key, s -> s));
    }
}
```
Adding a class with `@Component` is then the whole change.

---

## 8. Interview questions

**Q1. Strategy against state pattern?**
Same shape. With strategy the **caller** chooses and strategies do not know each other. With state, the object **changes its own** behaviour as it moves between states (lesson 55).

**Q2. Strategy against template method?**
Composition, against inheritance with a fixed skeleton (lesson 54).

**Q3. Which SOLID principle does it serve?**
Open/closed first, and dependency inversion.

---

## 9. Cheat-sheet

> - One interface, many algorithms, a map to choose
> - Lambda if stateless, class if it has rules
> - Unknown key = error
> - **#1 trap:** replacing two clear `if`s with five files

---

## 10. Try it yourself

1. Add `PICKUP` as a lambda. Why can a lambda implement `ShippingStrategy` although it has two methods? *(Only one is abstract.)*
2. Write a discount strategy that combines two others and takes the larger.
3. Find an `if (type == ...)` chain in code you know and list every place it is repeated.
