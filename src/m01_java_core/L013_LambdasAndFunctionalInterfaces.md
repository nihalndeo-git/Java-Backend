# L013 · Lambdas and Functional Interfaces

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L013_LambdasAndFunctionalInterfaces.java`](./L013_LambdasAndFunctionalInterfaces.java) · `./run.sh 13` |

---

## 1. The problem in plain words

Sorting, filtering and retrying all need you to hand over **a piece of behaviour**: "compare like this", "keep those". Before Java 8 that took a whole anonymous class for one line of logic.

---

## 2. Mental model

Handing someone a recipe card, not a cooked dish. They cook it when, and if, they need it.

---

## 3. Under the hood

A **functional interface** has exactly one abstract method. A lambda is an instance of whichever functional interface the context expects.

| Interface | Shape | Typical use |
|---|---|---|
| `Supplier<T>` | `() → T` | create or compute later |
| `Consumer<T>` | `T → void` | do something with it |
| `Function<T,R>` | `T → R` | convert |
| `UnaryOperator<T>` | `T → T` | transform |
| `BiFunction<T,U,R>` | `(T,U) → R` | combine |
| `Predicate<T>` | `T → boolean` | test |
| `Runnable` | `() → void` | run |
| `Callable<V>` | `() → V`, may throw | a task with a result |

`IntFunction`, `ToLongFunction` and friends avoid boxing.

**Method references**

| Form | Example | Means |
|---|---|---|
| static | `Integer::sum` | `(a, b) -> Integer.sum(a, b)` |
| bound | `list::add` | `x -> list.add(x)` |
| unbound | `User::name` | `u -> u.name()` |
| constructor | `ArrayList::new` | `() -> new ArrayList<>()` |

A lambda is not just short syntax for an anonymous class: inside it, `this` means the **enclosing** object, and the class behind it is generated at run time.

---

## 4. The journey

**Naive:** a new method for each variation: `filterAdults`, `filterFromPune`.

**Better:** pass an interface implemented by an anonymous class.

**Production:** pass a lambda or method reference, and combine them with `and`, `thenComparing`, `andThen`.

---

## 5. Watch it happen

The eager log call computes its message although logging is off. The `Supplier` version does not. That is why logging libraries and `Optional.orElseGet` accept suppliers.

---

## 6. Traps

| Trap | Truth |
|---|---|
| Capturing a variable that changes | it must be **effectively final** |
| Working around it with a one-element array | legal, and a data race in parallel code |
| Long lambdas | name a method and reference it |
| Checked exceptions inside `map` | does not compile: wrap, or use a method that handles it |
| `(a, b) -> a.age() - b.age()` | can overflow for large values; use `Comparator.comparingInt` |

---

## 7. In a real backend

Comparators, stream pipelines, `computeIfAbsent`, executor tasks, Spring's `JdbcTemplate` row mappers, and retry helpers that take a `Supplier` of the call to repeat.

---

## 8. Interview questions

**Q1. What makes an interface functional?**
One abstract method. Defaults and statics do not count; the annotation only asks the compiler to check.

**Q2. Why must captured locals be effectively final?**
The lambda copies the value; a later change would leave two different versions.

**Q3. Lambda against anonymous class?**
`this` differs, a lambda has no own state, and it can only implement a functional interface.

---

## 9. Cheat-sheet

> - One abstract method
> - Supplier, Consumer, Function, Predicate
> - Effectively final capture
> - `Supplier` = lazy
> - **#1 trap:** subtraction comparators

---

## 10. Try it yourself

1. Write `<T> T retry(Supplier<T> call, int attempts)`.
2. Sort users by city, then by age descending. *(`comparing(User::city).thenComparing(User::age, Comparator.reverseOrder())`.)*
3. Replace `Discount` with `LongUnaryOperator` and compose with `andThen`.
