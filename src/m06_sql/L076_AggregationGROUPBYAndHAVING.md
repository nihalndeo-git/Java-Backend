# L076 · Aggregation, GROUP BY and HAVING

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | basic |
| **Asked in interviews** | very often |
| **Code** | [`L076_AggregationGROUPBYAndHAVING.py`](./L076_AggregationGROUPBYAndHAVING.py) · `./run.sh 76` |

---

## 1. The problem in plain words

"How many per city?" turns many rows into one row per group.

## 2. The rule

Every selected column must be **in `GROUP BY` or inside an aggregate**; otherwise which row's value should be shown? (SQLite and old MySQL settings allow it and pick one: do not rely on that.)

## 3. WHERE against HAVING

| | Filters | When |
|---|---|---|
| `WHERE` | rows | before grouping, can use an index |
| `HAVING` | groups | after grouping, can use aggregates |

Filter as early as possible.

## 4. Useful forms

```sql
COUNT(*)                                        rows
COUNT(DISTINCT city)                            different values
SUM(CASE WHEN status='paid' THEN 1 ELSE 0 END)  conditional count
```

Duplicates: `GROUP BY email HAVING COUNT(*) > 1`. Nulls form one group of their own.

## 5. Interview favourite: second highest salary

`SELECT MAX(salary) FROM emp WHERE salary < (SELECT MAX(salary) FROM emp)`. It returns `NULL` when there is no second value, and ties on the top do not fool it.

## 6. In real backend work

Dashboards over large tables do not aggregate raw rows on every request: they keep summary tables or materialised views, refreshed on a schedule, and show how fresh the data is.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Selecting an ungrouped column | error, or an arbitrary value |
| `HAVING` for a row filter | works, but aggregates rows it will discard |
| Integer division in averages | truncated results |
| `AVG` of averages | wrong unless the groups are equal |

---

## 8. Interview questions

**Q1. Can `WHERE` use `COUNT`?**
No: groups do not exist yet. Use `HAVING`.

**Q2. Second highest salary with ties?**
`DENSE_RANK() = 2`, or the `MAX` below `MAX` form.

**Q3. What does `COUNT(DISTINCT x)` cost?**
It must remember the values seen; on large data use an approximate count if the database offers one.

---

## 9. Cheat-sheet

> - Selected → grouped or aggregated
> - WHERE rows · HAVING groups
> - Conditional counts with CASE
> - **#1 trap:** `COUNT(*)` after a LEFT JOIN counts 1 for "none"

## 10. Try it yourself

1. Revenue per city, only cities above 100.
2. Find duplicate e-mails.
3. Find the third highest distinct salary.
