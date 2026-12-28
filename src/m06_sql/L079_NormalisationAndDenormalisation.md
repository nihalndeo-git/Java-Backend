# L079 · Normalisation and Denormalisation

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | core |
| **Asked in interviews** | often |
| **Code** | [`L079_NormalisationAndDenormalisation.py`](./L079_NormalisationAndDenormalisation.py) · `./run.sh 79` |

---

## 1. The problem in plain words

The same fact stored twice will one day be two different facts. Normalising removes the copies. Denormalising adds some back on purpose, to read faster.

## 2. The three forms

| Form | Rule | Violation |
|---|---|---|
| 1NF | one value per cell | `phones = "1,2,3"` |
| 2NF | no column depends on **part** of a composite key | product name in `order_item(order_id, product_id)` |
| 3NF | no column depends on a non-key column | `city` and `pincode_state` in the order |

"The key, the whole key, and nothing but the key."

## 3. Anomalies

Update one copy and not the other · cannot insert a product before someone orders it · deleting the last order loses the product.

## 4. When to denormalise

Only with a measured problem. Options: a summary column, a materialised view, a cache, a read model. Each needs an answer to **"who keeps it correct?"**: a transaction, a trigger, or an asynchronous job with accepted lag.

**Not a copy:** the price on an order line is a **historical fact** ("what it cost then") and must not follow later price changes.

## 5. In real backend work

Read-heavy screens often get a read model: a denormalised table or search index filled from events. The source of truth stays normalised, and the copy can be rebuilt at any time.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Denormalising before measuring | complexity with no gain |
| Updating a copy in application code only | other writers leave it stale |
| "Fixing" historical prices by joining the current price | old invoices change |
| One giant JSON column for everything | no constraints, poor queries |

---

## 7. Interview questions

**Q1. Is 3NF always the goal?**
It is the sensible default for transactional data; reporting schemas (star schema) are deliberately denormalised.

**Q2. Trigger or application code for a derived column?**
A trigger covers every writer but is hidden; code is visible but must be the only writer.

**Q3. Materialised view?**
A stored query result, refreshed on demand or on a schedule: fast reads, possibly stale.

---

## 8. Cheat-sheet

> - Normalise first
> - Denormalise for a measured read problem, with an owner for correctness
> - A price at order time is history, not duplication
> - **#1 trap:** a counter column updated outside the transaction

## 9. Try it yourself

1. Normalise a table with `phones` as a comma list.
2. Keep `order_total` correct on delete too.
3. Why might a reporting database be denormalised?
