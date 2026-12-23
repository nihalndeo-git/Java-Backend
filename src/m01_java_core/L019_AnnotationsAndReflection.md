# L019 · Annotations and Reflection

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | advanced |
| **Asked in interviews** | often, through Spring questions |
| **Code** | [`L019_AnnotationsAndReflection.java`](./L019_AnnotationsAndReflection.java) · `./run.sh 19` |

---

## 1. The problem in plain words

`@Transactional`, `@NotBlank`, `@GetMapping`: add a word and behaviour appears. It is not magic. Some code **reads** that word and acts.

---

## 2. Mental model

An annotation is a sticky note on a parcel. The note does nothing; a postal worker who reads notes does.

---

## 3. Under the hood

**Reflection** lets a program inspect classes, fields and methods at run time and use them.

| Retention | Visible to |
|---|---|
| `SOURCE` | compiler only (`@Override`) |
| `CLASS` (default) | kept in the class file, not readable by reflection |
| `RUNTIME` | reflection |

`@Target` says where it may be written. A **dynamic proxy** is a class generated at run time that implements your interfaces and sends every call to one handler.

```
caller ─▶ proxy ─▶ [begin] ─▶ your object ─▶ [commit] ─▶ back
```

---

## 4. The journey

**Naive:** validation `if`s repeated in every handler.

**Better:** one annotation-driven validator.

**Production:** use the established library (Jakarta Validation, Spring), and understand the mechanism so its limits do not surprise you.

---

## 5. Watch it happen

`transferTwice` calls `transfer` twice, yet the log shows **one** transaction. The inner calls go `this.transfer()`, straight to the object, never through the proxy.

This is the famous Spring **self-invocation** problem: `@Transactional`, `@Async` and `@Cacheable` are silently ignored on such calls. Fix: move the inner method to another bean.

---

## 6. Traps

| Trap | Truth |
|---|---|
| Forgetting `RUNTIME` retention | the annotation is silently ignored |
| Reflection in a hot loop | slower than direct calls; frameworks cache the lookups |
| `setAccessible(true)` on anything | modules can forbid it for JDK internals |
| JDK proxies for classes | they need an interface; Spring can subclass instead (CGLIB) |
| Proxying `private` or `final` methods with subclass proxies | cannot be intercepted |

---

## 7. In a real backend

Spring scans for annotations to create beans and routes; Hibernate reads them to map tables; Jackson to name JSON fields; JUnit to find tests. Heavy run-time reflection also slows start-up, which is why newer tools generate code at build time.

---

## 8. Interview questions

**Q1. What is reflection, and its cost?**
Run-time inspection and invocation; slower, weaker type checking, and it can break encapsulation.

**Q2. How does `@Transactional` work?**
A proxy around the bean begins and commits around the call.

**Q3. Why does self-invocation skip it?**
The call does not pass through the proxy.

---

## 9. Cheat-sheet

> - Annotation = data; something must read it
> - `RUNTIME` to read it
> - Proxies wrap calls **from outside**
> - **#1 trap:** self-invocation

---

## 10. Try it yourself

1. Add `@Min(18)` and enforce it.
2. Make the proxy log `ROLLBACK` when the method throws. *(Catch `InvocationTargetException` and rethrow its cause.)*
3. Write `toString` for any object using reflection, hiding fields marked `@Secret`.
