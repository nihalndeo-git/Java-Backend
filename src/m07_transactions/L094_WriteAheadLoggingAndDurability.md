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

## 5. Cheat-sheet

> - Log first, pages later
> - Committed = commit record on disk
> - **#1 trap:** turning off flushing for speed and keeping the durability promise

## 6. Try it yourself

1. Lose the flush: which transaction disappears?
2. Why must redo be safe to run twice?
3. What does a checkpoint let you delete?
