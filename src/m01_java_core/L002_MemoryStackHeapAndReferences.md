# L002 · Memory: Stack, Heap and References

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | basic |
| **Asked in interviews** | very often ("is Java pass by value or by reference?") |
| **Code** | [`L002_MemoryStackHeapAndReferences.java`](./L002_MemoryStackHeapAndReferences.java) · `./run.sh 2` |

---

## 1. The problem in plain words

A running program needs two kinds of storage. Some data lives exactly as long as one method call: parameters and local variables. Other data must outlive the method that made it: the order you created and saved in a list. Java keeps them in two places, the **stack** and the **heap**, and connects them with **references**.

Most "but I never changed that object" bugs come from misunderstanding this picture.

---

## 2. Mental model

The heap is a warehouse of boxes (objects). A reference is a slip of paper with a shelf number. Your variables hold slips, **never the boxes themselves**.

- Copying a variable copies the slip. Both slips lead to the same box.
- `==` asks "same shelf number?"
- `equals` asks "do the boxes hold the same thing?"

```
   STACK (one per thread)              HEAP (shared by all threads)
 ┌──────────────────────┐
 │ main                 │
 │   a    ──────────────┼──────────▶  Account{balance: 150}
 │   b    ──────────────┼──────────▶  Account{balance: 500}
 │   n = 5  (primitive) │
 ├──────────────────────┤
 │ deposit              │
 │   account ───────────┼──────────▶  (the same Account as a)
 │   amount = 50        │
 └──────────────────────┘
```

---

## 3. Under the hood

### Stack
- One stack **per thread**; one **frame** per method call.
- A frame holds parameters, locals and the operand stack (lesson 1).
- Freed instantly when the method returns: no garbage collector involved.
- Fixed maximum size (`-Xss`). Too deep a recursion gives `StackOverflowError`.

### Heap
- One per JVM, shared by all threads, which is why concurrency is hard (module 3).
- Holds all objects and arrays, including their primitive fields. An `int` **field** lives in the heap inside its object; an `int` **local** lives in the frame.
- Cleaned by the garbage collector. Maximum size is `-Xmx`; exceeding it gives `OutOfMemoryError`.

"Objects are always on the heap" is the model to reason with. The JIT may avoid an allocation altogether when it proves the object never leaves the method (**escape analysis**). Your program cannot tell the difference.

### Java is always pass by value
A method receives a **copy of the variable's value**. For an object variable that value is the reference.

| Inside the method you... | Does the caller see it? |
|---|---|
| change a field of the object (`account.balance += 50`) | **yes**, same object |
| point the parameter elsewhere (`account = new Account(0)`) | **no**, only the copy moved |
| swap two parameters | **no** |

True pass by reference (C++ `&`) would let `swap` work. Java has no such thing.

### Garbage collection by reachability
An object is alive if it can be reached by following references from a **GC root**: local variables of running threads, static fields, and a few JVM internals. Anything unreachable is garbage, even objects that reference each other in a circle.

So a Java "memory leak" is an object you no longer need but can **still reach**: an ever-growing static map, a listener never removed, a `ThreadLocal` never cleared.

---

## 4. The journey: protecting an object's data

The bug: an `Order` holds a list. Who else holds that list?

| Version | Constructor | Getter | Result |
|---|---|---|---|
| **Naive** | keeps caller's list | returns it | caller and every reader can edit the order |
| **Better** | keeps caller's list | returns a copy | readers cannot; **the caller still can** |
| **Production** | `List.copyOf` | returns the snapshot | nobody can |

### Dry run of the "better" version
```
cart ──▶ ["book"]  ◀── better.items (same list!)

better.items().add("phone")   → edits a fresh copy, list unchanged: ["book"]
cart.add("laptop")            → edits THE list:                     ["book","laptop"]
```

Three related tools that are not the same:

| Call | Is it a snapshot? | Can the receiver modify it? |
|---|---|---|
| `new ArrayList<>(list)` | yes | yes (their own copy) |
| `Collections.unmodifiableList(list)` | **no**, a live view | no |
| `List.copyOf(list)` | yes | no |

`List.copyOf` rejects `null` elements, and it copies the **list**, not the objects in it. With mutable elements you need immutable element types too (lesson 16).

---

## 5. Watch it happen

Run `./run.sh 2`. Predict each before looking:

1. `swap(a, b)`: what are the balances?
2. `Integer x = 128, y = 128; x == y`?
3. After `cart.add("laptop")`, how many items does the "better" order have?

The `Integer` result surprises people. Autoboxing calls `Integer.valueOf`, which reuses objects for -128 to 127. Above that you usually get two objects. The upper limit can be raised with a JVM option, so **never** compare boxed numbers with `==`.

---

## 6. Traps

| Trap | What goes wrong |
|---|---|
| "Java passes objects by reference" | It passes **references by value** |
| `==` on `String`, `Integer`, `Long` | Works in small tests, fails on real data |
| `final List<X> list` | The **variable** cannot be reassigned; the list can still change |
| Returning an internal collection | Callers rewrite your object's state |
| `System.gc()` to "free memory" | Only a hint, and often causes a long pause |
| Unbounded static cache | A leak with a friendly name |
| Unboxing a `null` `Integer` | `NullPointerException` on a line with no visible method call |

---

## 7. In a real backend

- An entity or DTO that hands out its collection gets modified by a "harmless" helper, and the change is saved to the database.
- A cached object is returned to a request, the request edits it, and **every later user** sees the edit.
- An `OutOfMemoryError` after days of uptime is usually reachable-but-unwanted objects: take a heap dump (module 2).

---

## 8. Interview questions

**Q1. Is Java pass by value or by reference?**
By value. For objects, the value passed is the reference, so the method can change the object but cannot change which object the caller's variable points to.

**Q2. Where do a method's local object variable and the object live?**
The variable (the reference) is in the stack frame; the object is in the heap.

**Q3. `StackOverflowError` against `OutOfMemoryError`?**
The first: a thread's stack is full, nearly always runaway recursion. The second: the JVM could not get memory, typically a full heap.

**Q4. Can Java leak memory?**
Yes, through references that are still reachable but no longer useful.

**Q5. Two objects reference each other and nothing else does. Collected?**
Yes. Java traces from roots; it does not count references.

**Q6. What is a defensive copy?**
Copying mutable data as it enters or leaves an object, so outside code cannot change the object's state.

---

## 9. Cheat-sheet

> - Stack: per thread, frames, freed on return. Heap: shared, objects, garbage collected
> - Variables hold primitives or **references**
> - Always **pass by value**
> - `==` identity, `equals` content
> - Alive = reachable from a GC root
> - Copy in (`List.copyOf`), never leak internals
> - **#1 trap:** `final` does not make an object immutable

---

## 10. Try it yourself

1. Write `void reset(StringBuilder sb) { sb = new StringBuilder(); }` and call it. Does the caller's builder change? Now use `sb.setLength(0)`. *(No; yes.)*
2. In `BetterOrder`, copy in the constructor too. Which check now fails, and why is that good? *(The one saying the caller's list still edits the order.)*
3. Replace `List.copyOf` with `Collections.unmodifiableList` in `SafeOrder`. Predict what fails. *(The "later changes do not leak in" check: a view is not a snapshot. You will need `import java.util.Collections;`.)*
4. Run with `java -Xss256k` and then `-Xss8m`. How does the recursion depth change?
