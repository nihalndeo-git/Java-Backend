# L181 · pandas

| | |
|---|---|
| **Module** | Python for AI |
| **Level** | core |
| **Code** | [`L181_Pandas.py`](./L181_Pandas.py) · `./run.sh 181` |

---

## 1. The problem in plain words

Real data arrives as tables with gaps and mistakes. **pandas** is a spreadsheet you drive with code.

## 2. The basics

```python
import pandas as pd

df = pd.DataFrame({"user": ["a", "b", "a", "c"], "amount": [30, 5, 12, None]})
print(df.shape)
print(df[df["amount"] > 10])
print(df.isna().sum())
print(df.groupby("user")["amount"].sum())
```

A `DataFrame` is columns sharing an **index**; one column is a `Series`.

## 3. SQL in other words

| SQL | pandas |
|---|---|
| `WHERE` | boolean mask |
| `SELECT a, b` | `df[["a", "b"]]` |
| `GROUP BY` | `groupby().agg()` |
| `JOIN` | `merge(how="left")` |
| `ORDER BY` | `sort_values` |

```python
import pandas as pd

orders = pd.DataFrame({"user": ["a", "b", "z"], "total": [42, 5, 9]})
users = pd.DataFrame({"user": ["a", "b"], "city": ["Pune", "Delhi"]})
joined = orders.merge(users, on="user", how="left", validate="many_to_one")
print(joined)
```

## 4. In real work

Load, **look** (`head`, `info`, `describe`), clean types and missing values, check row counts after every join, then analyse.

## 5. Traps

| Trap | Effect |
|---|---|
| Chained assignment `df[m]["x"] = 1` | may change a copy; use `df.loc[m, "x"]` |
| `apply` or `iterrows` everywhere | slow |
| Duplicate join keys | rows multiply |
| Missing values ignored by `sum` | totals look complete |

## 6. Interview questions

**Q1. `loc` against `iloc`?** By label against by position.

**Q2. Data bigger than memory?** Chunks, Parquet with only needed columns, or a database or Polars.

## 7. Cheat-sheet

> - Inspect before computing
> - `loc` to assign
> - Count rows after joins
> - **#1 trap:** duplicate keys

The program implements group-by and left join itself, so it runs without pandas.

## 8. Try it yourself

1. Add an average per group that skips gaps.
2. Make the join fail on duplicate user rows.
