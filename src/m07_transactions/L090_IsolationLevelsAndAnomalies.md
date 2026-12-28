# L090 · Isolation Levels and Anomalies

| | |
|---|---|
| **Module** | Transactions and Storage |
| **Level** | advanced |
| **Code** | [`L090_IsolationLevelsAndAnomalies.java`](./L090_IsolationLevelsAndAnomalies.java) · `./run.sh 90` |

---

## 1. The problem in plain words

Full separation between transactions is expensive, so databases offer levels. Each weaker level allows certain surprises.

## 2. The anomalies

| Anomaly | What happens |
|---|---|
| Dirty read | you see data that is later rolled back |
| Non-repeatable read | the same row reads differently twice |
| Phantom | the same query returns new rows |
| **Lost update** | two read-modify-writes, one disappears |
| **Write skew** | each checks a rule, writes a different row, together they break it |

## 3. The levels (SQL standard)

| Level | Dirty | Non-repeatable | Phantom |
|---|---|---|---|
| Read uncommitted | possible | possible | possible |
| Read committed | no | possible | possible |
| Repeatable read | no | no | possible |
| Serializable | no | no | no |

Real databases differ: PostgreSQL defaults to read committed and its repeatable read is snapshot isolation; MySQL InnoDB defaults to repeatable read. Snapshot isolation still allows write skew.

## 4. Fixing lost updates

`UPDATE ... SET n = n + 1` · `SELECT ... FOR UPDATE` · a version column · serializable plus retry.

## 5. Cheat-sheet

> - Know your database's default
> - Lost update → atomic update, lock or version
> - Write skew → serializable or lock the rows you checked
> - **#1 trap:** read, compute in code, write back

## 6. Try it yourself

1. Which level stops the lost update on your database?
2. Fix the on-call example with `FOR UPDATE`.
3. Why must serializable transactions be retryable?
