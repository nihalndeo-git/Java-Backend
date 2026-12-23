# L047 · Factory and Abstract Factory

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L047_FactoryAndAbstractFactory.java`](./L047_FactoryAndAbstractFactory.java) · `./run.sh 47` |

---

## 1. The problem in plain words

`new Card(...)` names a concrete class. If twenty places decide between `Card` and `Wallet`, a third payment type means twenty edits. Put the decision **in one place**.

---

## 2. Mental model

Ordering "a coffee, large" at a counter. You do not operate the machine. An abstract factory is choosing a **menu**: everything from it goes together.

---

## 3. Four things people call "factory"

| Name | What it is | Example in Java |
|---|---|---|
| **static factory method** | a named alternative to a constructor | `List.of`, `Optional.empty`, `LocalDate.parse` |
| **simple factory** | one method or object choosing a class from data | `PaymentFactory` |
| **factory method** (the classic pattern) | a superclass calls an abstract `create()`, subclasses decide | `Collection.iterator()` |
| **abstract factory** | creates a **family** of matching objects | JDBC `Connection` creating `Statement`s |

Say which one you mean. Interviewers often mean the second and ask for "the factory pattern".

---

## 4. Why static factories beat constructors

- they have **names**: `Money.parse` against `new Money(String)`;
- they may **reuse** objects;
- they may return a **subtype** the caller never sees.

---

## 5. The journey

**Naive:** `if (type.equals("CARD")) new Card(...)` wherever needed.

**Better:** one `switch` in one factory.

**Production:** a **registry**: a map from type to creator, filled at start-up. In Spring, inject `List<Payment>` or a `Map<String, Payment>` and a new implementation registers itself.

---

## 6. Watch it happen

The type string arrives as data and the factory picks the class. The unknown type lists what would have been valid, which saves someone a debugging session. The report code runs against a production family and a local family without an `if`.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Returning null for an unknown type | a `NullPointerException` far from the cause |
| `Class.forName(userInput)` | lets users choose which class to load: a security hole |
| A factory for one class with a simple constructor | noise |
| Abstract factory when a new **kind** of product is likely | every family must change |

---

## 8. Interview questions

**Q1. Factory method against abstract factory?**
One product decided by a subclass, against a family of related products from one object.

**Q2. Factory against dependency injection?**
Injection is for dependencies known at start-up. A factory is for objects chosen or created **at run time** from data.

**Q3. How do you add a type without changing the factory?**
Registration in a map, or injected implementations that each say which type they support.

---

## 9. Cheat-sheet

> - One place decides which class
> - Static factory: named, may cache, may return a subtype
> - Abstract factory: matching families
> - Fail loudly on unknown types
> - **#1 trap:** a factory where `new` was fine

---

## 10. Try it yourself

1. Add `UPI` without editing `PaymentFactory`.
2. Let each `Payment` declare `type()` and build the map from a list. What if two declare the same? *(`Collectors.toMap` throws, which is what you want at start-up.)*
3. Add a `Mailer` to the `Cloud` family and count the edits.
