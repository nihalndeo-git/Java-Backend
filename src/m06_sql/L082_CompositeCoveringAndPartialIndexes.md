# L082 · Composite, Covering and Partial Indexes

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | advanced |
| **Code** | [`L082_CompositeCoveringAndPartialIndexes.py`](./L082_CompositeCoveringAndPartialIndexes.py) · `./run.sh 82` |

---

## 1. The problem in plain words

Real queries filter on several columns. One index on `(a, b, c)` is a phone book sorted by last name, then first name: useless if you only know the first name.

## 2. The leftmost prefix rule

| Condition | Uses `(customer, status, created)` |
|---|---|
| `customer = ?` | yes |
| `customer = ? AND status = ?` | yes, two columns |
| `customer = ? AND status = ? AND created > ?` | all three |
| `status = ?` | not for searching |
| `customer = ? AND created > ?` | searches by `customer` only |

**Order the columns:** equality first, then the range or sort column. After a range, later columns no longer narrow the search.

## 3. Covering index

If the index holds every column the query needs, the table is never touched (an **index-only scan**).

## 4. Partial index

Index only the rows you search for: `... WHERE status = 'open'`. Small, cheap to maintain, and good when the wanted rows are rare. The query's condition must imply the index's condition.

## 5. Interview answers

- **"Two single indexes or one composite?"** For `a = ? AND b = ?` the composite is far better; the database usually picks just one of two singles, or combines them at a cost.
- **"Is `(a)` needed if `(a, b)` exists?"** Usually not.

## 6. Cheat-sheet

> - Leftmost prefix · equality before range
> - Covering = no table visit
> - Partial = only the rows you care about
> - **#1 trap:** range column first

## 7. Try it yourself

1. Put `created` first and read the plans.
2. Make the last query covering.
3. Which index serves `WHERE customer=? ORDER BY created DESC LIMIT 10`?
