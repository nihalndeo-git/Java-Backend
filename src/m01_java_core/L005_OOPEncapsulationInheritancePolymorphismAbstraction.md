# L005 · OOP: Encapsulation, Inheritance, Polymorphism, Abstraction

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | basic |
| **Asked in interviews** | almost always |
| **Code** | [`L005_OOPEncapsulationInheritancePolymorphismAbstraction.java`](./L005_OOPEncapsulationInheritancePolymorphismAbstraction.java) · `./run.sh 5` |

---

## 1. The problem in plain words

A large program changes constantly. The question is how to change one part without breaking the others. The four ideas of object-oriented design are four answers.

---

## 2. Mental model: a car

| Idea | In a car | In code |
|---|---|---|
| **Encapsulation** | you cannot reach into the engine while driving | private data, rules enforced by methods |
| **Abstraction** | pedals and wheel, not combustion | interfaces that say what, not how |
| **Inheritance** | a sports car is a kind of car | a subclass reuses and specialises |
| **Polymorphism** | "accelerate" works on petrol and electric | one call, behaviour depends on the object |

---

## 3. Under the hood

### 3.1 Encapsulation
Not "private fields plus a getter and setter for each": that exposes the data with extra typing. It means **the object protects its own invariants**. `Wallet` has no `setBalance`; it has `deposit` and `withdraw`, which cannot produce a negative balance.

Money is stored as a whole number of the smallest unit. `double` cannot represent 0.1 exactly, so never use it for money.

### 3.2 Abstraction
`PaymentMethod` states what callers need: a fee. How it is computed is each class's business. Callers depend on the small promise, not the details.

### 3.3 Polymorphism
| Kind | Decided | By |
|---|---|---|
| **Overriding** | at run time | the object's actual class |
| **Overloading** | at compile time | the declared types of the arguments |

The JVM looks up an overridden method on the actual object (**dynamic dispatch**). Fields and static methods are **not** dispatched this way.

### 3.4 Inheritance
`extends` gives reuse, and couples the subclass to the parent's **implementation**.

---

## 4. The journey: counting what was added to a set

**Naive:** extend `HashSet`, override `add` and `addAll`, count in both.

```
addAll([a,b,c])
  ├─ added += 3
  └─ super.addAll → calls add(a), add(b), add(c) → added += 1 each
                                                          total 6, not 3
```
`addAll` using `add` is an internal detail of the parent. Nothing in your class reveals it, and it could change in another release. This is the **fragile base class** problem.

**Better:** override only `add`. Correct today, still relies on the same hidden detail.

**Production: composition.** Hold a `Set` and forward to it. You depend only on its public promises.

**Rule of thumb:** inherit for a true **is-a** relationship where the parent was designed to be extended; otherwise compose.

---

## 5. Watch it happen

Run `./run.sh 5`. Predict `inherited.added`, and what `p.field` prints when `Parent p = new Child()`.

The lambda `amount -> 50` adds a third payment method while `totalFees` stays untouched. That is the **open/closed principle** (module 4) arriving by itself from good abstraction.

---

## 6. Traps

| Trap | Truth |
|---|---|
| `if (method instanceof Card) ... else if (... Upi)` | every new type means editing every such chain; put the behaviour in the type |
| Inheriting to reuse two methods | you inherit all the others, and the coupling |
| Calling an overridable method from a constructor | it runs before the subclass fields are set |
| A getter and setter for every field | data with no rules is not encapsulated |
| Expecting fields to be polymorphic | they are **hidden**, chosen by the declared type |
| Deep hierarchies | behaviour is spread over many files; keep them shallow |

A related idea, **Liskov substitution**: code using the parent type must still work with any subclass. A `Square` that extends a mutable `Rectangle` breaks it, because setting the width also changes the height.

---

## 7. In a real backend

- Spring injects an interface; tests swap in a fake; production uses the real thing.
- An entity with public setters gets invalid states from anywhere in the codebase.
- A `BaseService` that everything extends becomes the file nobody dares to change.

---

## 8. Interview questions

**Q1. Abstraction against encapsulation?**
Abstraction is choosing what to expose; encapsulation is protecting what is behind it.

**Q2. Overloading against overriding?**
Same name with different parameters, resolved at compile time; against a subclass replacing a method, resolved at run time.

**Q3. Why prefer composition?**
It depends on a public interface rather than an implementation, can be changed at run time, and allows combining several behaviours.

**Q4. Can you override a static method?**
No. A same-signature static method in a subclass hides it.

**Q5. Can a private method be overridden?**
No. It is not visible to the subclass; a method with the same name there is unrelated.

---

## 9. Cheat-sheet

> - Encapsulate **rules**, not just fields
> - Depend on interfaces
> - Methods dispatch at run time; fields and statics do not
> - Composition by default
> - **#1 trap:** extending a class that was not designed for it

---

## 10. Try it yourself

1. Delete the `addAll` override in `CountingSetByInheritance`. What is counted, and why is this still fragile? *(3; it now relies entirely on `addAll` calling `add`.)*
2. Add a `NetBanking` method with a flat fee. Which existing lines did you edit? *(None, apart from creating the object.)*
3. Write `print(Parent p)` and `print(Child c)`, then call `print` with `Parent p = new Child()`. Which runs? *(`print(Parent)`: overloads use the declared type.)*
4. Model a `Square` and `Rectangle` so that substitution cannot break. *(Make both immutable implementations of a `Shape` interface.)*
