# L033 · wait, notify and Conditions

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | core |
| **Asked in interviews** | very often, as a coding question |
| **Code** | [`L033_WaitNotifyAndConditions.java`](./L033_WaitNotifyAndConditions.java) · `./run.sh 33` |

---

## 1. The problem in plain words

A consumer has nothing to consume. Looping "anything yet?" burns a CPU core. It should **sleep until told**.

---

## 2. Mental model

A restaurant pager: you sit down, it buzzes when your table **might** be ready, and you check before sitting at it.

---

## 3. Under the hood

`wait()` does three things: releases the monitor, sleeps, and re-acquires the monitor before returning.

| Call | Effect |
|---|---|
| `wait()` | release and sleep |
| `notify()` | wake **one** waiter, unspecified which |
| `notifyAll()` | wake all; they compete |

All must be called while holding that object's monitor.

**Always wait in a `while` loop**, because:
1. another thread may take the item before you run;
2. **spurious wake-ups** are permitted;
3. with one wait set, you may be woken for a different condition.

With `Condition` you get **separate queues**, so a producer wakes only consumers, and `signal` is safe here.

---

## 4. The journey

**Naive:** `while (empty) {}`: busy waiting.

**Better:** sleep in the loop: wastes time or CPU.

**Good:** `wait`/`notifyAll`.

**Production:** `BlockingQueue` (lesson 34). Write this by hand only in interviews or when nothing fits.

---

## 5. Watch it happen

Forty thousand items pass through a buffer of 10 with eight threads; the sum proves none is lost or duplicated, and the buffer never exceeds 10.

---

## 6. Traps

| Trap | Effect |
|---|---|
| `if` instead of `while` | takes from an empty buffer |
| `notify` with producers and consumers on one monitor | may wake the wrong kind: everyone sleeps |
| Signalling before changing state | the waiter sees the old state |
| `signal` on a `Condition` confused with `notify` | `condition.notify()` compiles and is wrong |
| Swallowing interrupts | cannot shut down |

---

## 7. Interview questions

**Q1. `wait` against `sleep`?**
`wait` releases the lock and needs it held; `sleep` keeps its locks.

**Q2. Why is `wait` on `Object`?**
Any object can be a monitor.

**Q3. Print odd and even numbers alternately with two threads.**
A shared turn variable: each thread waits while it is not its turn, prints, flips, notifies.

---

## 8. Cheat-sheet

> - `while (!condition) wait();`
> - Change state, then signal
> - Two conditions beat one monitor
> - **#1 trap:** `if` around `wait`

---

## 9. Try it yourself

1. Change `while` to `if` in `take` and run repeatedly.
2. Change `notifyAll` to `notify` with capacity 1. Can it hang?
3. Write the odd/even printer.
