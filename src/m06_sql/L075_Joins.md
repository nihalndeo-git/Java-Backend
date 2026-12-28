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

## 6. Cheat-sheet

> - LEFT keeps the left side; its filters for the right go in `ON`
> - One-to-many twice → sums multiply
> - Existence → `EXISTS`
> - **#1 trap:** fan-out

## 7. Try it yourself

1. Write "customers who never ordered" both ways.
2. Why does `DISTINCT` not repair a fan-out sum?
3. Find each employee's manager with a self join.
