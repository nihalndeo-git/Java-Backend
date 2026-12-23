# L016 · Designing Immutable Classes

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L016_DesigningImmutableClasses.java`](./L016_DesigningImmutableClasses.java) · `./run.sh 16` |

---

## 1. The problem in plain words

An object passed around a program can be changed by anyone holding it. If it **cannot** change, you never ask who changed it, and threads can share it freely.

---

## 2. Mental model

A printed receipt. To correct it you issue a new one; nobody can alter the copy in your pocket.

---

## 3. The five rules

1. Make the class `final` (or control its subclasses).
2. Make fields `private final`.
3. No methods that modify state.
4. **Copy mutable arguments in** the constructor.
5. **Copy mutable values out**, or return unmodifiable ones.

Also do not let `this` escape during construction, for example by registering a listener in the constructor.

The Java memory model gives `final` fields a special guarantee: a properly constructed object is seen fully initialised by other threads.

---

## 4. The journey

**Naive:** `final` fields. Stops reassignment only; the objects they point to still change.

**Better:** unmodifiable wrapper: `Collections.unmodifiableList(list)`. Readers cannot change it, but it is a **view**: the original owner still can.

**Production:** a real copy (`List.copyOf`), immutable types for fields (`Instant`, not `Date`), and `withX` methods for changes.

---

## 5. Watch it happen

The leaky booking is changed three ways: through the caller's date, the caller's list and the getter. The fixed one survives all three.

`AtomicReference<Config>` shows a key production pattern: never edit live configuration; build a new one and swap the reference.

---

## 6. Traps

| Trap | Fix |
|---|---|
| `unmodifiableList` thought to be a copy | `List.copyOf` |
| Arrays as fields | `clone()` in and out |
| `List.copyOf` of a list of mutable objects | the elements can still change |
| `List.copyOf` with a null element | throws; decide whether nulls are allowed |
| Copying huge collections in a hot loop | measure; persistent structures or builders may help |

---

## 7. In a real backend

Value objects (money, ids, date ranges), configuration, events and messages, cache values. A cached **mutable** object is a classic bug: one request edits it and every later request sees the edit.

---

## 8. Interview questions

**Q1. Why is `String` immutable?** See lesson 4.

**Q2. Does immutability make code thread-safe?**
The object itself, yes. Compound actions on the **reference** holding it (read, then replace) still need atomics or locks.

**Q3. What is the cost?**
More allocations. Short-lived objects are cheap for modern collectors.

---

## 9. Cheat-sheet

> - final class, private final fields, no mutators
> - Copy in, copy out
> - `withX` returns a new one
> - Swap references, do not edit
> - **#1 trap:** `final` mistaken for immutable

---

## 10. Try it yourself

1. Replace `Date` with `Instant` and remove the copies. Why is that safe? *(`Instant` is immutable.)*
2. Add an `int[] ratings` field and protect it.
3. Write a builder for a class with eight fields.
