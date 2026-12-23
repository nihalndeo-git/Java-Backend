# L055 · State Machines

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | core |
| **Asked in interviews** | often in LLD: order, vending machine, elevator, ticket |
| **Code** | [`L055_StateMachines.java`](./L055_StateMachines.java) · `./run.sh 55` |

---

## 1. The problem in plain words

An order is created, paid, shipped, delivered, or cancelled. With one boolean per event, there are 2³ = 8 combinations of `paid`, `shipped`, `cancelled`, and most make no sense. Sooner or later one of them is in the database.

**State machine:** the object is in **exactly one** state, and a table says which state may follow.

---

## 2. Mental model

A board game. Your piece stands on one square, and only the drawn lines lead on. You cannot stand on two squares, and you cannot jump.

---

## 3. The picture

```
CREATED ──► PAID ──► SHIPPED ──► DELIVERED
   │          │
   └────► CANCELLED ◄┘
```
| From | To |
|---|---|
| CREATED | PAID, CANCELLED |
| PAID | SHIPPED, CANCELLED |
| SHIPPED | DELIVERED |
| DELIVERED, CANCELLED | nothing: final |

Draw this picture **before** writing code. Every missing arrow is a question to the business: "May a shipped order be cancelled?"

---

## 4. The journey

**Naive:** booleans, and `if (paid && !cancelled && ...)` everywhere.

**Better:** an enum plus a table, and **one** method that changes the state.

**Production:** the same check in the **database**, because two servers work on the same order:

```sql
UPDATE orders SET status = 'SHIPPED' WHERE id = ? AND status = 'PAID';
-- 1 row: we did it.   0 rows: someone else was faster, or it was not allowed.
```
That is a compare-and-set (lesson 31) in SQL.

---

## 5. Three ways to build it

| Way | Good when |
|---|---|
| **Enum + table** | states differ only in what may follow. The normal case |
| **State pattern** (one class per state with `pay()`, `ship()`) | each state behaves quite differently |
| **Sealed types** (`Packed`, `Sent`, `Received`) | each state has **different data**; wrong calls do not even compile |

---

## 6. Watch it happen

1. Flags: cancelled, shipped, never paid. No error.
2. Table: `SHIPPED -> CANCELLED` is refused, and the state stays unchanged.
3. The table is data, so the program can check it: every state reachable, exactly two final ones.
4. Ship and cancel at the same time, 2000 times: always exactly one wins.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Public `setStatus()` | the table is bypassed |
| Read, check, write without a condition | two servers both "win" |
| Repeated message treated as an error | the queue retries forever; same state = do nothing |
| Side effect (mail, refund) before the state change | it happens although the change fails |
| `ordinal()` stored in the database | a new state in the middle shifts everything; store the name |

---

## 8. Interview questions

**Q1. State against strategy?**
Same class diagram. With strategy the caller chooses, and nothing changes by itself. With state the object moves on, and the states know their successors.

**Q2. How do you prevent two servers from shipping and cancelling the same order?**
Conditional update with the expected old state, or a version column (optimistic locking). Then look at the number of changed rows.

**Q3. How do you keep the history?**
A table `order_status_history` with old, new, time, who; written in the same transaction as the change.

---

## 9. Cheat-sheet

> - One state, one table, one method to change it
> - Same state again = no error, no effect
> - `UPDATE ... WHERE status = :expected`
> - **#1 trap:** `setStatus()` for everybody

---

## 10. Try it yourself

1. Add `RETURNED`. From which states? Which check fails until you extend the table? *("every state is reachable". And without its own row in the table, `ALLOWED.get(RETURNED)` is null.)*
2. Refund on cancellation, but only if it was paid. Where does that belong? *(At the transition PAID → CANCELLED, not at the state CANCELLED.)*
3. Draw the machine for a vending machine: idle, has money, dispensing, out of stock.
