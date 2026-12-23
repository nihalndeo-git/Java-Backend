# L010 · Generics, Wildcards and Type Erasure

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L010_GenericsWildcardsAndTypeErasure.java`](./L010_GenericsWildcardsAndTypeErasure.java) · `./run.sh 10` |

---

## 1. The problem in plain words

Without generics a list holds `Object`, you cast on the way out, and a wrong element is discovered at run time. Generics move that error to compile time.

---

## 2. Mental model

A label on a box, checked **at the door** by the compiler. Inside the warehouse (the JVM) the labels have been removed.

---

## 3. Under the hood

### 3.1 Erasure
The compiler checks types, then replaces type parameters with their bound (usually `Object`) and inserts casts. This kept old code and new code compatible. Consequences:

| Cannot | Because |
|---|---|
| `new T()` or `new T[n]` | `T` is unknown at run time |
| `obj instanceof List<String>` (from `Object`) | the `String` is gone |
| overload `f(List<String>)` and `f(List<Integer>)` | same signature after erasure |
| `List<int>` | type arguments must be reference types; values get boxed |

Declarations (of fields, superclasses, method signatures) **do** keep generic information, which is how libraries such as Jackson read it.

### 3.2 Variance
`Integer` is a `Number`, but `List<Integer>` is **not** a `List<Number>`. If it were, you could add a `Double` to it.

---

## 4. PECS: Producer Extends, Consumer Super

| You want to | Declare | You can read | You can add |
|---|---|---|---|
| take items **out** | `List<? extends Number>` | `Number` | nothing (but `null`) |
| put items **in** | `List<? super Integer>` | `Object` | `Integer` |
| both | `List<Integer>` | `Integer` | `Integer` |

`Collections.copy(List<? super T> dest, List<? extends T> src)` shows both at once.

---

## 5. Watch it happen

`pollute` puts an `Integer` into a `List<String>` and **nothing happens**. The exception arrives later, in innocent code that reads the list. That is why raw types and unchecked casts deserve suspicion.

---

## 6. Traps

| Trap | Fix |
|---|---|
| Raw types (`List` alone) | always give the type argument |
| `List<?>` thought to mean `List<Object>` | it is "a list of one unknown type": read only |
| Wildcards in return types | they push the problem to every caller |
| `@SuppressWarnings` on a whole class | on the smallest line, with the reason |
| Deserialising `List<Order>` with `List.class` | elements become maps; use the library's type reference |

---

## 7. In a real backend

`ApiResponse<T>`, `Page<T>`, `Repository<T, ID>`, `Result<T>`. The Jackson and `RestTemplate` type-token objects (`new TypeReference<List<Order>>() {}`) exist purely to work around erasure.

---

## 8. Interview questions

**Q1. What is type erasure?**
Generic types are checked at compile time and removed from the compiled operations.

**Q2. Why is `List<Integer>` not a `List<Number>`?**
You could then insert a `Double` through the `List<Number>` view.

**Q3. Explain PECS with an example.**
`addAll(Collection<? extends E>)` produces elements for you; a comparator parameter `Comparator<? super E>` consumes them.

**Q4. Why `<T extends Comparable<? super T>>`?**
So a subclass can be compared using a `compareTo` inherited from its parent.

---

## 9. Cheat-sheet

> - Checked at compile time, erased after
> - Invariant; arrays are covariant and check at run time
> - PECS
> - `Class<T>` when you need the type at run time
> - **#1 trap:** raw types

---

## 10. Try it yourself

1. Uncomment the `List<Object> objects = new ArrayList<String>();` line and read the error.
2. Write `<K, V> Map<V, List<K>> invert(Map<K, V>)`.
3. Why can't `sum` add to `source`? *(The list might be a `List<Double>`; the compiler cannot know.)*
