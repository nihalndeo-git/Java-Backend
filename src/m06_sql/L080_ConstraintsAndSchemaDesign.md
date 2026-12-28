# L080 · Constraints and Schema Design

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | core |
| **Asked in interviews** | often |
| **Code** | [`L080_ConstraintsAndSchemaDesign.py`](./L080_ConstraintsAndSchemaDesign.py) · `./run.sh 80` |

---

## 1. The problem in plain words

Code changes, scripts get run by hand, two requests arrive at once. A rule in the database holds against all of them.

## 2. The constraints

`NOT NULL` · `UNIQUE` · `PRIMARY KEY` · `FOREIGN KEY` · `CHECK` · `DEFAULT`, and **partial unique indexes** ("one active subscription per user").

## 3. Check-then-insert is a race

Two requests both find no row and both insert. A unique constraint decides; the loser gets an error you translate to `409`. Or use an upsert: `INSERT ... ON CONFLICT DO UPDATE / NOTHING`.

## 4. Types

| Data | Use | Avoid |
|---|---|---|
| Money | integer minor units or `DECIMAL` | floating point |
| Time | timestamp in UTC | local time as text |
| State | `CHECK` or lookup table | free text |

## 5. Changing a live schema

**Expand, migrate, contract:** add the new column (nullable), write both, backfill in small batches, switch reads, only then remove the old one. Old and new code run side by side during a deploy.

## 6. Cheat-sheet

> - The database is the last line of defence
> - Unique constraint instead of check-then-insert
> - No floats for money
> - Expand → migrate → contract
> - **#1 trap:** renaming a column in one step

## 7. Try it yourself

1. Allow only one `active` plan per user, any number of cancelled ones.
2. Sum 0.1 ten times as floats and as integers.
3. Plan the split of `name` into two columns without downtime.
