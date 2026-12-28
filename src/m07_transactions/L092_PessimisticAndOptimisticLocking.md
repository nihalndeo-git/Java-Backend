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

## 3. Cheat-sheet

> - Rare conflicts → version column
> - Frequent, short → row lock
> - Always check the affected row count
> - **#1 trap:** ignoring "0 rows updated"

## 4. Try it yourself

1. Remove the retry loop: how many increments succeed?
2. When would retrying be wrong? *(When a person must decide what to keep.)*
3. Write the SQL for claiming the next job.
