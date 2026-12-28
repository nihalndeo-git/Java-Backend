# L078 · Window Functions

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L078_WindowFunctions.py`](./L078_WindowFunctions.py) · `./run.sh 78` |

---

## 1. The problem in plain words

"Top 3 per department" or "running total": you need a calculation over a group **without collapsing the rows**.

## 2. Shape

```sql
function() OVER (PARTITION BY group ORDER BY column)
```

## 3. The functions

| Function | Ties on 300, 200, 200, 100 |
|---|---|
| `ROW_NUMBER` | 1 2 3 4 (ties broken arbitrarily) |
| `RANK` | 1 2 2 4 |
| `DENSE_RANK` | 1 2 2 3 |

Also `LAG` / `LEAD` (previous and next row), `SUM() OVER` (running total), `AVG() OVER (PARTITION BY ...)`.

## 4. Two things that surprise

- Window functions run **after** `WHERE`: filter on their result in an outer query or CTE.
- With `ORDER BY`, the default frame is up to the current row **and its ties**. For a row-by-row running total write `ROWS UNBOUNDED PRECEDING`.

## 5. Patterns

Top N per group · newest row per key (`ROW_NUMBER ... DESC = 1`) · difference to the previous day · deduplication.

## 6. Cheat-sheet

> - PARTITION = per group, rows stay
> - ROW_NUMBER / RANK / DENSE_RANK
> - Filter outside
> - **#1 trap:** running total with ties and the default frame

## 7. Try it yourself

1. Latest login per user.
2. Difference of each day to the day before.
3. Rows 7-day moving average: which frame?
