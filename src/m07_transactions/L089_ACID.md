# L089 · ACID

| | |
|---|---|
| **Module** | Transactions and Storage |
| **Level** | core |
| **Code** | [`L089_ACID.java`](./L089_ACID.java) · `./run.sh 89` |

---

## 1. The problem in plain words

Money leaves one account and the server dies before it reaches the other. A **transaction** makes several changes count as one.

## 2. The four letters

| Letter | Promise | How it is done |
|---|---|---|
| **Atomicity** | all or nothing | undo log / old versions |
| **Consistency** | rules hold before and after | constraints **and your code** |
| **Isolation** | concurrent transactions do not disturb each other | locks, versions (lesson 90) |
| **Durability** | committed survives a crash | write-ahead log flushed to disk (lesson 94) |

## 3. Notes interviewers like

- C is partly the application's job: the database does not know that a transfer must not create money unless you say so.
- Isolation has **levels**; the default is usually not the strongest.
- Atomicity covers one database. An e-mail or an HTTP call inside a transaction cannot be rolled back.

## 4. Good practice

Keep transactions short. No remote calls inside. Retry the whole transaction on a serialisation failure or deadlock.

## 5. In real backend work

In Spring, `@Transactional` begins before the method and commits after it. By default it rolls back on unchecked exceptions and errors, **not** on checked exceptions unless you say `rollbackFor` (lesson 107).

---

## 6. Traps

| Trap | Effect |
|---|---|
| Catching the exception inside the transaction | commit of half the work |
| Sending mail before commit | mail for something that was rolled back |
| Very long batch in one transaction | locks and log grow |
| Believing two databases share a transaction | they do not |

---

## 7. Interview questions

**Q1. How is atomicity implemented?**
By keeping the old state: an undo log, or old row versions, plus a commit record.

**Q2. What is a savepoint?**
A point inside a transaction to roll back to without abandoning everything.

**Q3. ACID against BASE?**
BASE accepts temporary inconsistency for availability; the application then handles it.

---

## 8. Cheat-sheet

> - All or nothing · rules · separation · survival
> - Short transactions, no network inside
> - **#1 trap:** assuming a send inside a transaction is undone

## 9. Try it yourself

1. Crash after the first write without the undo log.
2. Where would you send the "money received" mail? *(After commit, via an outbox.)*
3. What does auto-commit mean for two updates in a row?
