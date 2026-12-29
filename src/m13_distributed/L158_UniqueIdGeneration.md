# L158 · Unique Id Generation

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | core |
| **Code** | [`L158_UniqueIdGeneration.java`](./L158_UniqueIdGeneration.java) · `./run.sh 158` |

---

## 1. The problem in plain words

Many servers create records and no two ids may collide. Asking one database for every number works until it becomes the bottleneck.

## 2. Options

| Method | Size | Sortable by time | Note |
|---|---|---|---|
| Database sequence | 64 bit | roughly | simple; central |
| Sequence **blocks** | 64 bit | roughly | each server takes 1,000 at a time |
| UUID v4 | 128 bit | no | random; hurts index locality |
| **UUID v7** | 128 bit | yes | timestamp first, then random |
| **Snowflake** | 64 bit | yes | time + machine id + counter |

## 3. Snowflake layout

`41 bits time | 10 bits machine | 12 bits sequence`: about 69 years, 1,024 machines, 4,096 ids per millisecond each.

It depends on the clock: if it goes **backwards**, wait or fail rather than repeat ids. Machine ids must be unique.

## 4. Public ids

Sequential ids reveal volume and invite guessing. Use an unguessable public id, and still check authorisation.

## 5. In real backend work

In Postgres or MySQL, a `bigint` identity is often right. Choose UUID v7 when ids must be made by clients or many independent nodes.

## 6. Traps

| Trap | Effect |
|---|---|
| Random UUID as a clustered primary key | scattered inserts, bigger indexes |
| 64-bit ids in JavaScript | precision lost above 2^53: send as strings |
| Two machines with one worker id | duplicates |

## 7. Interview questions

**Q1. Why are time-ordered ids good for B-trees?** Inserts go to the same end of the index.

**Q2. Gaps in a sequence: a bug?** No: rollbacks and cached blocks cause them.

## 8. Cheat-sheet

> - Sequence if you have one database
> - v7 or Snowflake if distributed
> - Watch clocks and worker ids
> - **#1 trap:** JavaScript number precision

## 9. Try it yourself

1. Decode the timestamp from a Snowflake id.
2. Handle a clock that moves back 5 ms.
