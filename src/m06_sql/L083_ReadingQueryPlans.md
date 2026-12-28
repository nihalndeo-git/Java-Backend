# L083 · Reading Query Plans

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | advanced |
| **Code** | [`L083_ReadingQueryPlans.py`](./L083_ReadingQueryPlans.py) · `./run.sh 83` |

---

## 1. The problem in plain words

SQL says **what** you want. The planner decides **how**. When a query is slow, ask it: `EXPLAIN`.

## 2. Words you will see

| PostgreSQL | MySQL (`type`) | Meaning |
|---|---|---|
| Seq Scan | `ALL` | read the whole table |
| Index Scan | `ref`, `range` | search the index, then fetch rows |
| Index Only Scan | `Using index` | covered |
| Nested Loop | | for each outer row, look up inner rows |
| Hash Join | | build a hash table of one side |
| Sort | `Using filesort` | sorting without index help |

## 3. How to read it

`EXPLAIN` shows the guess; `EXPLAIN ANALYZE` **runs** the query and shows actual rows and time (careful with writes).

1. Find the node with the most time.
2. Compare **estimated** and **actual** rows. A large gap means stale statistics → `ANALYZE`.
3. Look for scans that read many rows and keep few.
4. Look for a loop executed very many times.

## 4. N+1

One query for the list and one per item. Each plan looks fine; the count is the problem. Join or fetch in one `IN (...)`.

## 5. In real backend work

When an endpoint is slow: log the SQL it runs, count statements, run `EXPLAIN (ANALYZE, BUFFERS)` on the worst one against production-sized data, change one thing, compare.

---

## 6. Traps

| Trap | Effect |
|---|---|
| `EXPLAIN ANALYZE` on a `DELETE` | it really deletes (wrap in a rolled-back transaction) |
| Comparing timings with a warm and a cold cache | false conclusions |
| Forcing an index | breaks when the data changes |
| Ignoring the number of loops | a cheap node run 100,000 times |

---

## 7. Interview questions

**Q1. Why does the planner choose a scan although an index exists?**
It expects many rows, the table is tiny, or statistics are wrong.

**Q2. What is a cost in the plan?**
The planner's unitless estimate, useful to compare its own alternatives, not milliseconds.

**Q3. How do you fix N+1 in SQL terms?**
One join, or one query with `WHERE parent_id IN (...)`.

---

## 8. Cheat-sheet

> - Plan first, index second
> - Estimated ≠ actual → statistics
> - Rows removed by filter = wasted work
> - **#1 trap:** testing on 100 rows and reading that plan

## 9. Try it yourself

1. Which index removes the temporary sort?
2. Write the N+1 version and count statements.
3. Why may the planner ignore an index after a bulk load?
