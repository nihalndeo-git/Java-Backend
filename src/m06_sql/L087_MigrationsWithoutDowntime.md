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

## 5. Cheat-sheet

> - Forward-only, numbered scripts
> - Backward compatible at every step
> - Backfill in small batches
> - **#1 trap:** `ALTER TABLE ... RENAME` in the same release as the code

## 6. Try it yourself

1. Why batches of 1,000 and not one `UPDATE`?
2. Add a `NOT NULL` column safely.
3. What do you do if step 4 shows wrong data?
