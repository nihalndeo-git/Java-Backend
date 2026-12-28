# L074 · SELECT, WHERE and NULL

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | basic |
| **Asked in interviews** | often |
| **Code** | [`L074_SELECTWHEREAndNULL.py`](./L074_SELECTWHEREAndNULL.py) · `./run.sh 74` |

---

## 1. The problem in plain words

`NULL` does not mean zero or empty. It means **unknown**. Comparing with unknown gives unknown, and `WHERE` keeps only rows that are **true**. Most surprising query results come from this.

## 2. The order in which a query is evaluated

`FROM → WHERE → GROUP BY → HAVING → SELECT → ORDER BY → LIMIT`

This is why `WHERE` cannot use a column alias made in `SELECT` (standard SQL), and `ORDER BY` can.

## 3. Three-valued logic

| Expression | Result |
|---|---|
| `NULL = NULL` | unknown |
| `x <> 'a'` where x is null | unknown, so the row is **left out** |
| `x IS NULL` | true or false |
| `false AND unknown` | false |
| `true OR unknown` | true |
| `x NOT IN (1, NULL)` | never true |

## 4. Aggregates and NULL

`COUNT(*)` counts rows; `COUNT(col)` skips nulls; `SUM` and `AVG` ignore nulls; `SUM` of no rows is `NULL`, not 0. Use `COALESCE(x, 0)`.

## 5. Good habits

- List the columns; `SELECT *` breaks when the table changes and reads too much.
- Always `ORDER BY` with `LIMIT`, and add a unique column to break ties.
- Pass values as **parameters**, never by string concatenation (SQL injection).

## 6. In real backend work

JPA translates methods such as `findByCity(null)` in its own way: write `...IsNull` explicitly when you mean it. Optional search filters are built with the Criteria API or a query builder, never by concatenating input.

---

## 7. Traps

| Trap | Effect |
|---|---|
| `col = NULL` | silently no rows |
| `NOT IN (subquery)` that can return null | empty result |
| `LIMIT` without a total order | pages change between runs |
| Function on an indexed column in `WHERE` | index unused |

---

## 8. Interview questions

**Q1. `COUNT(*)`, `COUNT(1)`, `COUNT(col)`?**
The first two count rows; the last counts non-null values.

**Q2. How do nulls sort?**
It differs between databases: say `NULLS FIRST` or `LAST` where supported.

**Q3. What does `COALESCE` do?**
Returns its first non-null argument.

---

## 9. Cheat-sheet

> - NULL = unknown · `IS NULL`
> - `WHERE` keeps only true
> - `NOT IN` with a null returns nothing → use `NOT EXISTS`
> - **#1 trap:** `<> 'x'` silently dropping nulls

## 10. Try it yourself

1. List everyone not in Pune, including unknown cities.
2. Why does `AVG(score)` differ from `SUM(score) / COUNT(*)` here?
3. Run the injected string through the parameterised query.
