# L091 · MVCC

| | |
|---|---|
| **Module** | Transactions and Storage |
| **Level** | advanced |
| **Code** | [`L091_MVCC.java`](./L091_MVCC.java) · `./run.sh 91` |

---

## 1. The problem in plain words

If readers lock rows, a long report stops all writing. **MVCC** (multi-version concurrency control) keeps old versions, so readers look at the past while writers move on.

## 2. How it works

```
row id=1:  v(tx 5) "100"  →  v(tx 9) "80"  →  v(tx 12) "70"
a snapshot taken after tx 9 committed sees "80"
```
A transaction sees versions committed before its **snapshot**. Read committed takes a new snapshot per statement; repeatable read keeps one per transaction.

## 3. Consequences

- Readers do not block writers, and writers do not block readers.
- Writers of the **same row** still wait for each other.
- Old versions must be cleaned up (PostgreSQL `VACUUM`, InnoDB purge).
- A transaction left open for hours holds that cleanup back: tables bloat.

## 4. In real backend work

In PostgreSQL an update writes a new row version; autovacuum reclaims old ones. Watch for sessions "idle in transaction" and set a timeout for them.

---

## 5. Traps

| Trap | Effect |
|---|---|
| Hours-long reporting transaction on the primary | bloat everywhere |
| Frequent updates of one hot row | many dead versions |
| Assuming a read sees the latest committed data | it sees the snapshot |
| Disabling autovacuum | tables grow, transaction ids run short |

---

## 6. Interview questions

**Q1. Why do reads not block?**
They use an older committed version instead of waiting.

**Q2. What happens when two writers update one row?**
The second waits; at read committed it then applies to the new version, at repeatable read in PostgreSQL it fails.

**Q3. Where do InnoDB's old versions live?**
In the undo log, used to rebuild earlier versions.

---

## 7. Cheat-sheet

> - Versions instead of read locks
> - Snapshot decides visibility
> - Long transactions block cleanup
> - **#1 trap:** an idle "open" connection from a debugger or script

## 8. Try it yourself

1. Add delete.
2. When may a version be removed? *(When no active snapshot can see it.)*
3. What would a writer do on finding a newer committed version than its snapshot?
