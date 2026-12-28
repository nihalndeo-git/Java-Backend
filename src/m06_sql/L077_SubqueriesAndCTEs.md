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

## 5. Cheat-sheet

> - Correlated = refers to the outer row
> - `WITH` to name a step
> - Recursive = anchor + step
> - **#1 trap:** scalar subquery that returns several rows

## 6. Try it yourself

1. Rewrite the above-average query as a join with a grouped derived table.
2. Return each employee's depth in the tree.
3. Add a cycle and stop it with a depth limit.
