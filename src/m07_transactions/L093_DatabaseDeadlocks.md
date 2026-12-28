# L093 · Database Deadlocks

| | |
|---|---|
| **Module** | Transactions and Storage |
| **Level** | core |
| **Code** | [`L093_DatabaseDeadlocks.java`](./L093_DatabaseDeadlocks.java) · `./run.sh 93` |

---

## 1. The problem in plain words

Transaction A locks row 1 and wants row 2. B locks row 2 and wants row 1. Both wait for ever.

## 2. What the database does

It keeps a **wait-for graph**, finds the cycle and aborts one transaction with an error. You must be ready for that error.

## 3. Preventing them

| Measure | Why it works |
|---|---|
| Lock rows in **one order** (by id) | no cycle can form |
| Short transactions | less overlap |
| Indexes on update conditions | fewer rows locked |
| One statement instead of several | |

And always **retry** the whole transaction, a few times with backoff.

## 4. Finding them

The database logs the two statements (`SHOW ENGINE INNODB STATUS`, PostgreSQL log). Read which order each took.

## 5. Cheat-sheet

> - Cycle of waiting → database kills one
> - Consistent order + retry
> - **#1 trap:** retrying only the last statement

## 6. Try it yourself

1. Add a third transaction to the cycle.
2. Is a lock timeout the same as deadlock detection?
3. Sort the ids before transferring: show that the cycle cannot appear.
