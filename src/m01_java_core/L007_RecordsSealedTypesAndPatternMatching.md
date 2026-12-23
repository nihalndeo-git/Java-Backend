# L007 · Records, Sealed Types and Pattern Matching

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | core |
| **Asked in interviews** | often, for Java 17+ roles |
| **Code** | [`L007_RecordsSealedTypesAndPatternMatching.java`](./L007_RecordsSealedTypesAndPatternMatching.java) · `./run.sh 7` |

---

## 1. The problem in plain words

A payment is approved, declined or pending, and each carries different data. With one class and a `status` string, every field is sometimes null, and adding `REFUNDED` breaks code silently.

---

## 2. Mental model

- **Record:** a labelled envelope. Its contents are its identity.
- **Sealed type:** a multiple-choice question with a fixed list of answers.
- **Pattern matching:** check which answer and unpack it in one step.

---

## 3. Under the hood

### 3.1 Records (Java 16+)
`record Money(long paise, String currency)` generates a constructor, private final fields, accessors (`paise()`, not `getPaise()`), `equals`, `hashCode` and `toString`.

A record is final and cannot extend a class; it can implement interfaces. The **compact constructor** validates or normalises parameters before assignment.

### 3.2 Sealed types (Java 17+)
`sealed interface X permits A, B` means only A and B may implement it. Each permitted type is `final`, `sealed` or `non-sealed`. Records are final already.

### 3.3 Pattern matching
| Form | Example |
|---|---|
| type pattern | `obj instanceof String s` |
| record pattern (21) | `case Approved(var reference)` |
| guard (21) | `case Declined d when d.retryable()` |
| null | `case null -> ...`, otherwise a `switch` on null throws |

Because the set is closed, a switch can be **exhaustive** with no `default`.

---

## 4. The journey

**Naive:** `String status` plus nullable fields. Typos compile. New statuses fall into `default`.

**Better:** an enum for status. No typos, but the fields are still sometimes meaningless.

**Production:** a sealed interface with one record per outcome. Each outcome has exactly its own data, and a new outcome makes the compiler list every switch you must update. That works only if you **leave `default` out**.

---

## 5. Watch it happen

The program asks the Java compiler, at run time, to compile two snippets: a switch covering both subtypes succeeds, and one missing a subtype fails. It also shows `REFUNDED` being reported as "failed" by the string version.

---

## 6. Traps

| Trap | Truth |
|---|---|
| "Records are immutable" | references are final; a `List` inside can still change. Use `List.copyOf` |
| Array components | `equals` compares references |
| `default` on a sealed switch | throws away the compile-time safety |
| Records as JPA entities | entities need to be mutable and proxied; records suit **DTOs and projections** |
| Secrets in a record | the generated `toString` prints every component |
| Guarded case after the unguarded one | the compiler rejects it as dominated |

---

## 7. In a real backend

- Request and response bodies as records.
- Domain results (`Found | NotFound | Forbidden`) as sealed types instead of exceptions for expected outcomes.
- Messages from a queue as a sealed hierarchy. Remember that an **older** consumer can still receive a newer type at run time: handle unknown input at the boundary.

---

## 8. Interview questions

**Q1. Record against class with Lombok?**
A record is a language feature that states "this is its data"; it cannot be extended and its fields are final.

**Q2. Can a record have a mutable field?**
It can hold a reference to a mutable object.

**Q3. Why seal an interface?**
To model a closed set and get exhaustiveness checking.

**Q4. Can you add methods and static factories to records?**
Yes. You cannot add instance fields beyond the components.

---

## 9. Cheat-sheet

> - Record = data carrier; compact constructor for rules
> - `List.copyOf` for collection components
> - Sealed + records = "one of these"
> - No `default`, so the compiler finds the gaps
> - **#1 trap:** assuming deep immutability

---

## 10. Try it yourself

1. Add `record Refunded(long paise) implements PaymentResult`. What breaks? *(`permits` must list it, then `describe` fails to compile until you add a case.)*
2. Give `Blob` a correct `equals` and `hashCode` using `Arrays`.
3. Model a shape calculator with a sealed `Shape` and compute areas in one switch.
