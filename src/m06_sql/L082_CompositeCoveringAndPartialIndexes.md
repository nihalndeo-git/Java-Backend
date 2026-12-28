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

## 6. In real backend work

A typical list endpoint, "a customer's orders, newest first", wants `(customer_id, created_at DESC, id)`: it filters, sorts and paginates from one index.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Separate indexes on each column | the composite case stays slow |
| Range column before equality columns | most of the index is scanned |
| Very wide covering indexes | large and costly to maintain |
| Query condition that does not imply the partial index's | index ignored |

---

## 8. Interview questions

**Q1. Order of `(status, customer_id)` if both are equality?**
Either serves that query; choose the order that also serves other queries by their leftmost column.

**Q2. What is an index-only scan?**
All needed columns come from the index. PostgreSQL also needs the visibility map to be current.

**Q3. Unique composite index?**
Uniqueness of the combination, for example one rating per user per product.

---

## 9. Cheat-sheet

> - Leftmost prefix · equality before range
> - Covering = no table visit
> - Partial = only the rows you care about
> - **#1 trap:** range column first

## 10. Try it yourself

1. Put `created` first and read the plans.
2. Make the last query covering.
3. Which index serves `WHERE customer=? ORDER BY created DESC LIMIT 10`?
