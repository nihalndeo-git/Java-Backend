# L094 · Write-Ahead Logging and Durability

| | |
|---|---|
| **Module** | Transactions and Storage |
| **Level** | advanced |
| **Code** | [`L094_WriteAheadLoggingAndDurability.java`](./L094_WriteAheadLoggingAndDurability.java) · `./run.sh 94` |

---

## 1. The problem in plain words

Changing pages in place on disk is slow, and a crash half way leaves garbage. So first write **what you are about to do** to an append-only log.

## 2. The rule

The log record reaches disk **before** the data page does. A commit is acknowledged after the commit record is flushed (`fsync`).

```
log: [tx1 set x=5][tx1 COMMIT][tx2 set y=9] ☠
recovery: redo tx1 · ignore tx2
```

## 3. Why it is fast

Sequential appends are cheap. Data pages can be written later, in batches. Many commits can share one flush (**group commit**).

## 4. The same log also feeds

Replicas · point-in-time recovery · change data capture.

A **checkpoint** records that pages up to a point are safely written, so recovery does not replay everything.

## 5. In real backend work

PostgreSQL calls it WAL, InnoDB the redo log (MySQL also writes a binary log for replication). `synchronous_commit` and `innodb_flush_log_at_trx_commit` trade durability for speed: know what your setting can lose.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Storage that acknowledges writes before they are safe | committed data lost on power failure |
| A full log disk | the database stops accepting writes |
| A stalled replication slot | log files pile up |
| Treating the log as a backup | you also need base backups |

---

## 7. Interview questions

**Q1. Why not just write the data pages at commit?**
Many scattered writes against one sequential append.

**Q2. Point-in-time recovery?**
Restore a base backup, then replay the log up to the chosen moment.

**Q3. Change data capture?**
Reading the log to publish every change to other systems.

---

## 8. Cheat-sheet

> - Log first, pages later
> - Committed = commit record on disk
> - **#1 trap:** turning off flushing for speed and keeping the durability promise

## 9. Try it yourself

1. Lose the flush: which transaction disappears?
2. Why must redo be safe to run twice?
3. What does a checkpoint let you delete?
