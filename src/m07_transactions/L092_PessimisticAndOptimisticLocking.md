# L092 · Pessimistic and Optimistic Locking

| | |
|---|---|
| **Module** | Transactions and Storage |
| **Level** | core |
| **Code** | [`L092_PessimisticAndOptimisticLocking.java`](./L092_PessimisticAndOptimisticLocking.java) · `./run.sh 92` |

---

## 1. The problem in plain words

Two users edit the same record. Either make the second one wait, or let both try and reject the loser.

## 2. The two styles

| | Pessimistic | Optimistic |
|---|---|---|
| How | `SELECT ... FOR UPDATE` | `UPDATE ... SET v = v+1 WHERE id=? AND v=?` |
| Conflict | the second waits | 0 rows updated → retry or tell the user |
| Good when | conflicts are frequent | conflicts are rare |
| Risk | deadlocks, held connections | retry storms |

Across a user's think time (open a form, save minutes later) only optimistic works: never hold a lock while a person types. In HTTP this is `ETag` with `If-Match` → `412`. In JPA it is `@Version`.

`SKIP LOCKED` lets several workers take different rows from a queue table.

## 3. In real backend work

JPA: a `@Version` field gives optimistic locking and throws `OptimisticLockException`; `@Lock(LockModeType.PESSIMISTIC_WRITE)` issues `FOR UPDATE`. Turn the conflict into `409` or `412` for clients.

---

## 4. Traps

| Trap | Effect |
|---|---|
| `FOR UPDATE` outside a transaction | the lock ends at once |
| Locking with no index on the condition | many more rows locked |
| Retrying with the stale object | fails for ever: re-read first |
| Version column not updated by a bulk query | lost protection |

---

## 5. Interview questions

**Q1. Is optimistic locking a lock?**
No lock is held while working; the check happens in the write.

**Q2. Which for seat booking?**
A conditional update that sets a hold with expiry.

**Q3. Distributed lock instead?**
Only when no single database row can decide, and then with fencing tokens.

---

## 6. Cheat-sheet

> - Rare conflicts → version column
> - Frequent, short → row lock
> - Always check the affected row count
> - **#1 trap:** ignoring "0 rows updated"

## 7. Try it yourself

1. Remove the retry loop: how many increments succeed?
2. When would retrying be wrong? *(When a person must decide what to keep.)*
3. Write the SQL for claiming the next job.
