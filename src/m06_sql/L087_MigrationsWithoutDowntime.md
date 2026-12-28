# L087 · Migrations Without Downtime

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | advanced |
| **Code** | [`L087_MigrationsWithoutDowntime.py`](./L087_MigrationsWithoutDowntime.py) · `./run.sh 87` |

---

## 1. The problem in plain words

You must change a table while the old and the new version of the application are **both running**. A change that breaks either one is an outage.

## 2. Versioned migrations

Tools such as Flyway and Liquibase apply numbered scripts once and record them. Never edit an applied script: add a new one.

## 3. Expand, migrate, contract

Renaming `name` to `full_name`:

| Step | Schema | Code |
|---|---|---|
| 1 | add `full_name`, nullable | — |
| 2 | — | write **both**, read old |
| 3 | backfill in batches | — |
| 4 | — | read new |
| 5 | — | stop writing old |
| 6 | drop `name` | — |

Each step is deployable and reversible on its own.

## 4. Locks

Some changes rewrite or lock the whole table. In PostgreSQL use `CREATE INDEX CONCURRENTLY`; set a `lock_timeout` so a waiting `ALTER` does not queue everyone behind it. Behaviour differs by database and version: check the documentation and rehearse on a copy of production size.

## 5. In real backend work

Flyway runs `V12__add_full_name.sql` at start-up or, safer for big changes, as a separate deploy step. Backfills of millions of rows run as a job with pauses, watched for replication lag.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Editing an applied migration | checksum failure on the next start |
| One huge `UPDATE` | long locks, bloated log, replica lag |
| Dropping a column the old version still reads | errors during the rollout |
| Untested rollback | stuck half way |

---

## 7. Interview questions

**Q1. Can you roll back a migration?**
Forward-fix is usual; keep every step compatible so that the **code** can be rolled back.

**Q2. Which changes are safe?**
Adding a nullable column or a table; an index built without blocking writes.

**Q3. Who runs migrations with 20 instances?**
One, guarded by the tool's lock or by the pipeline.

---

## 8. Cheat-sheet

> - Forward-only, numbered scripts
> - Backward compatible at every step
> - Backfill in small batches
> - **#1 trap:** `ALTER TABLE ... RENAME` in the same release as the code

## 9. Try it yourself

1. Why batches of 1,000 and not one `UPDATE`?
2. Add a `NOT NULL` column safely.
3. What do you do if step 4 shows wrong data?
