# L077 · Subqueries and CTEs

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | core |
| **Asked in interviews** | often |
| **Code** | [`L077_SubqueriesAndCTEs.py`](./L077_SubqueriesAndCTEs.py) · `./run.sh 77` |

---

## 1. The problem in plain words

Some questions need an answer to another question first: "employees earning more than their department's average".

## 2. Forms

| Form | Returns | Note |
|---|---|---|
| Scalar subquery | one value | |
| `IN (...)` / `EXISTS` | a set / a yes or no | |
| Correlated | depends on the outer row | conceptually run per row |
| Derived table (in `FROM`) | a table | |
| **CTE** (`WITH`) | a named table for one statement | readable, can be recursive |

## 3. Recursive CTE

For trees: an **anchor** query, `UNION ALL`, and a step that joins back to the result. It stops when a step adds no rows. A cycle in the data makes it run on: bound the depth.

## 4. Performance

A CTE is for reading. Depending on the database and version it is inlined or computed once; do not assume either. Check the plan (lesson 82).

## 5. In real backend work

Recursive CTEs answer category trees, comment threads and organisation charts in one round trip. If such reads dominate, consider storing the path (materialised path) or a closure table.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Scalar subquery returning two rows | runtime error (SQLite silently takes one) |
| Correlated subquery over a big table without an index | very slow |
| Unbounded recursion on cyclic data | runs until a limit |
| Assuming a CTE is cached | it may be evaluated again |

---

## 7. Interview questions

**Q1. Subquery or join?**
Choose the clearer; check the plan if it is slow.

**Q2. Anchor and recursive member?**
The anchor gives the starting rows; the recursive part refers to the CTE and adds the next level.

**Q3. `UNION` against `UNION ALL`?**
`UNION` removes duplicates, which costs work; `UNION ALL` keeps all.

---

## 8. Cheat-sheet

> - Correlated = refers to the outer row
> - `WITH` to name a step
> - Recursive = anchor + step
> - **#1 trap:** scalar subquery that returns several rows

## 9. Try it yourself

1. Rewrite the above-average query as a join with a grouped derived table.
2. Return each employee's depth in the tree.
3. Add a cycle and stop it with a depth limit.
