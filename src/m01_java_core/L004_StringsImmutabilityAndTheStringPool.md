# L004 · Strings, Immutability and the String Pool

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | basic |
| **Asked in interviews** | very often |
| **Code** | [`L004_StringsImmutabilityAndTheStringPool.java`](./L004_StringsImmutabilityAndTheStringPool.java) · `./run.sh 4` |

---

## 1. The problem in plain words

Strings are everywhere in a backend: ids, URLs, JSON, SQL, log lines. They are shared between threads and used as map keys. Java makes them **immutable**, which solves several problems and creates one: building text piece by piece makes many objects.

---

## 2. Mental model

A String is a printed page. You cannot edit the ink; you print a new page. The **pool** is a library that keeps one copy of each page named in your source code.

---

## 3. Under the hood

### 3.1 Why immutable
| Benefit | Example |
|---|---|
| Safe to share | many threads read the same id without locks |
| Safe as a key | the hash cannot change after insertion (lesson 3) |
| Safe to check then use | a file path cannot change after it was validated |
| Poolable | sharing one object is harmless |
| Hash cached | computed once, reused |

Since Java 9, a String stores its characters in a `byte[]`: one byte each when all fit in Latin-1, else two (**compact strings**).

### 3.2 The pool
Literals and compile-time constants are **interned**: one shared object per distinct text. `new String("x")` deliberately makes another. `intern()` returns the pooled copy.

```
literal1 ─┐
literal2 ─┼──▶ "payment"   (pool)
folded   ─┘
created  ────▶ "payment"   (a separate object on the heap)
```
The pool itself also lives in the heap (since Java 7).

`==` therefore **sometimes** works, which is worse than never: it passes tests written with literals and fails on text read from a request or database.

### 3.3 Concatenation
`javac` handles a single expression such as `"id=" + id + "&x=" + x` efficiently; write it that way. The problem is `+=` **in a loop**: each step creates a new String and copies everything built so far.

```
step 1 copies 1, step 2 copies 2, ... step n copies n  →  n(n+1)/2  →  O(n²)
n = 20,000  →  about 200,000,000 characters copied
```
`StringBuilder` appends into one growing array: O(n) in total.

| | Thread-safe | Use |
|---|---|---|
| `String` | yes (immutable) | values |
| `StringBuilder` | no | building, inside one method |
| `StringBuffer` | yes (synchronised) | rarely needed |

---

## 4. The journey

**Naive:** `for (...) csv += row;` Fine with 10 rows, a stalled service with 100,000.

**Better:** `StringBuilder`, appending in the loop.

**Production:** use what states the intent (`String.join`, `Collectors.joining`), and for large output do not build one giant String at all: **stream** it to the response or file.

---

## 5. Watch it happen

Run `./run.sh 4`. Predict each `==` in the pool section before looking. The one that catches people:

| Code | `== literal1`? | Why |
|---|---|---|
| `"pay" + "ment"` | true | folded by javac |
| `part + "ment"` (`part` is a variable) | false | built at run time |
| the same with `final String part` | true | a constant again |

The timing numbers vary by machine; only "far slower" is checked.

---

## 6. Traps

| Trap | Fix |
|---|---|
| `if (status == "PAID")` | `"PAID".equals(status)` (also null safe), or use an enum |
| `s.trim();` with the result ignored | `s = s.strip();` |
| `split(".")` | the argument is a **regex**: use `split("\\.")` |
| `toLowerCase()` for protocol text | pass `Locale.ROOT`; some locales change the letter I differently |
| `length()` as "number of characters" | it counts UTF-16 units; an emoji counts 2 |
| `new String(bytes)` with no charset | say `StandardCharsets.UTF_8` |
| Passwords in a `String` | cannot be wiped; APIs often take `char[]` for that reason |

---

## 7. In a real backend

- **SQL built by concatenation** is how injection happens. Use parameters (module 6).
- **Logging:** `log.debug("user " + user)` builds the text even when debug is off. Use `log.debug("user {}", user)`.
- **Database column limits** are often in characters or bytes, which may not match `length()`.

---

## 8. Interview questions

**Q1. Why is String immutable?**
Safe sharing across threads, stable hash keys, security checks that stay true, and pooling.

**Q2. How many objects does `new String("abc")` create?**
Up to two: the pooled literal `"abc"` (if not already present) and the new object.

**Q3. `String`, `StringBuilder`, `StringBuffer`?**
Immutable; mutable and unsynchronised; mutable and synchronised.

**Q4. What does `intern()` do, and should you use it?**
Returns the pooled instance. It can save memory for many repeated values, but measure first: it is rarely the right tool.

**Q5. Is a `final String` immutable because it is final?**
No. Strings are immutable anyway; `final` only stops the variable being reassigned.

---

## 9. Cheat-sheet

> - Immutable; every "change" returns a new object
> - Compare with `equals`
> - Constants are pooled; run-time strings are not
> - Loops: `StringBuilder`, `join`, or stream
> - UTF-8 and `Locale.ROOT`, stated
> - **#1 trap:** `==`

---

## 10. Try it yourself

1. Double `n` to 40,000. What happens to each timing, roughly? *(`+=` about four times longer; the builder about twice. Expect noise.)*
2. Reverse `"go🚀"` with a `char` loop, print it, then use `StringBuilder.reverse()`. *(The loop splits the surrogate pair; `reverse()` keeps it together.)*
3. What is printed by `"a.b".split(".").length`? *(0.)*
4. Write `isPalindrome` that works on code points.
