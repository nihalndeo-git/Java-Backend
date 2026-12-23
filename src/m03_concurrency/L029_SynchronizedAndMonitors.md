# L029 · synchronized and Monitors

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | core |
| **Asked in interviews** | almost always |
| **Code** | [`L029_SynchronizedAndMonitors.java`](./L029_SynchronizedAndMonitors.java) · `./run.sh 29` |

---

## 1. The problem in plain words

Only one thread at a time should run a critical section. `synchronized` is the simplest way to say so.

---

## 2. Mental model

A toilet with one key hanging by the door. Whoever holds the key goes in; others wait. **The key matters, not the door**: two rooms sharing a key cannot both be used.

---

## 3. Under the hood

Every object has a **monitor**.

| Code | Monitor used |
|---|---|
| `synchronized void m()` | `this` |
| `static synchronized void m()` | the `Class` object |
| `synchronized (lock) { }` | `lock` |

A monitor is **reentrant**: the owner may acquire it again; a count tracks this. It is released when the block exits, **also by exception**.

It gives two guarantees: **mutual exclusion** and **visibility** (what you wrote before releasing is seen by the next owner, lesson 30).

---

## 4. The journey

**Naive:** `synchronized` on every method.

**Better:** lock only the critical section.

**Production:** a `private final Object` lock per group of related state, hold it briefly, and never call slow or unknown code while holding it.

---

## 5. Watch it happen

Each method takes 150 ms. About 300 ms means they queued; about 150 ms means they ran together.

---

## 6. Traps

| Trap | Why |
|---|---|
| Locking on `this` in a public class | outsiders can lock it too |
| Locking a `String` literal or boxed number | shared across the program |
| Locking a field that gets reassigned | threads hold different monitors |
| Guarding writes only | reads need the same lock |
| Network or database call inside | everyone queues behind it |
| Two locks in different orders | deadlock (lesson 40) |

**Virtual threads:** in Java 21, blocking inside `synchronized` pins the carrier thread; `ReentrantLock` avoids that. Java 24 removed this limitation.

---

## 7. Interview questions

**Q1. Method against block?**
A block can lock a smaller region and a chosen object.

**Q2. Can two threads run two different synchronized methods of one object?**
No: same monitor.

**Q3. What is reentrancy for?**
So a synchronized method can call another on the same object without deadlocking itself.

---

## 8. Cheat-sheet

> - Lock = an object's monitor
> - Instance, class or chosen lock
> - Reentrant; released on exception
> - Short and private
> - **#1 trap:** believing different monitors exclude each other

---

## 9. Try it yourself

1. Give `Account` a `transfer(Account to, long amount)`. What can deadlock? *(Two opposite transfers, if each locks source then target.)*
2. Fix it by locking in order of an account id.
3. Make `balance()` unsynchronised. Why is it now wrong in principle?
