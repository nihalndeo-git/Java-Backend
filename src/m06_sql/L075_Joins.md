# L075 · Joins

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | basic |
| **Asked in interviews** | very often |
| **Code** | [`L075_Joins.py`](./L075_Joins.py) · `./run.sh 75` |

---

## 1. The problem in plain words

Facts live in separate tables. A join puts matching rows side by side.

## 2. The kinds

| Join | Keeps |
|---|---|
| INNER | only matches |
| LEFT | every left row; `NULL` where there is no match |
| RIGHT / FULL | the other side / both |
| CROSS | every combination |
| Self join | a table with itself (employee and manager) |

## 3. The two classic mistakes

**A condition in the wrong place.** With a `LEFT JOIN`, filtering the right table in `WHERE` throws away the unmatched rows and turns it into an inner join. Put that condition in `ON`.

**Fan-out.** Join orders to two child tables and each row of one repeats for each row of the other: `SUM` is too large. Aggregate each child first, then join.

## 4. Semi and anti joins

"Customers who have ordered": `EXISTS` (no duplicates, unlike a join). "Never ordered": `NOT EXISTS`, or `LEFT JOIN ... WHERE right.id IS NULL`.

## 5. How the database does it

| Algorithm | Good for |
|---|---|
| Nested loop with index | few outer rows |
| Hash join | large, unsorted, equality |
| Merge join | both already sorted |

## 6. In real backend work

An ORM hides joins: touching a lazy relation in a loop runs one query per row (lesson 113). Read the SQL your repository methods generate at least once.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Missing join condition | every row with every row |
| Filtering the right table in `WHERE` after `LEFT JOIN` | becomes inner |
| `DISTINCT` to hide duplicates | wrong sums stay wrong, and it costs a sort |
| Joining on columns of different types | index unused |

---

## 8. Interview questions

**Q1. `ON` against `WHERE`?**
For inner joins the result is the same. For outer joins `ON` decides what matches; `WHERE` filters the result.

**Q2. When hash join, when nested loop?**
Nested loop when few outer rows and an index on the inner; hash join for two large inputs with equality.

**Q3. `EXISTS` or `IN`?**
Modern planners often treat them alike; `NOT EXISTS` is the safe form with nulls.

---

## 9. Cheat-sheet

> - LEFT keeps the left side; its filters for the right go in `ON`
> - One-to-many twice → sums multiply
> - Existence → `EXISTS`
> - **#1 trap:** fan-out

## 10. Try it yourself

1. Write "customers who never ordered" both ways.
2. Why does `DISTINCT` not repair a fan-out sum?
3. Find each employee's manager with a self join.
