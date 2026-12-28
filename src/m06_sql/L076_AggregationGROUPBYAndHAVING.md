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

## 6. Cheat-sheet

> - Selected → grouped or aggregated
> - WHERE rows · HAVING groups
> - Conditional counts with CASE
> - **#1 trap:** `COUNT(*)` after a LEFT JOIN counts 1 for "none"

## 7. Try it yourself

1. Revenue per city, only cities above 100.
2. Find duplicate e-mails.
3. Find the third highest distinct salary.
