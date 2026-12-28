# L081 · B-Tree Indexes

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | core |
| **Code** | [`L081_BTreeIndexes.py`](./L081_BTreeIndexes.py) · `./run.sh 81` |

---

## 1. The problem in plain words

Without an index, finding one row means reading **every** row. An index is a sorted copy of some columns with a pointer back to the row, like the index of a book.

## 2. The B+ tree

```
                [ 40 | 80 ]
        ┌──────────┼───────────┐
   [10|20|30]  [40|55|70]  [80|90|95]     leaves hold keys, linked left to right
```

- Each node is one **page** (often 8 or 16 KB) with hundreds of keys, so the tree is shallow: millions of rows need about 3 levels.
- Lookup: walk down, O(log n) page reads.
- Range and `ORDER BY`: find the start, then follow the leaf links.

## 3. What an index costs

Every insert, update and delete must maintain it; it uses disk and memory. Index what queries need, not every column.

## 4. When it is not used

| Query | Why | Fix |
|---|---|---|
| `WHERE lower(email) = ?` | the index holds `email`, not `lower(email)` | index on the expression |
| `LIKE '%abc'` | no known start | full-text or trigram index |
| `WHERE id + 0 = ?` | column inside an expression | keep the column alone |
| Low selectivity (half the table) | scanning is cheaper | none needed |

## 5. Clustered or not

In InnoDB the table **is** the primary key tree, and secondary indexes point to the primary key. PostgreSQL keeps rows in a heap and every index points into it.

## 6. Interview answers

- **"Why not a hash index?"** Equality only: no ranges, no ordering.
- **"Why are random UUID keys slow to insert?"** New keys land all over the tree; time-ordered ones append at the right.

## 7. In real backend work

Find slow queries first (`pg_stat_statements`, the MySQL slow query log), then read their plans. In PostgreSQL build indexes on live tables with `CREATE INDEX CONCURRENTLY`.

---

## 8. Traps

| Trap | Effect |
|---|---|
| Indexing every column | slow writes, wasted memory |
| Type mismatch (`varchar` column compared with a number) | index unused |
| Trusting a plan from a tiny table | a scan there says nothing |
| Never removing unused indexes | permanent write cost |

---

## 9. Interview questions

**Q1. B-tree against B+ tree?**
In a B+ tree the values live only in the leaves, which are linked: internal nodes hold more keys and range scans are easy.

**Q2. Why is the tree so shallow?**
Hundreds of keys per page: 500³ is 125 million.

**Q3. What is selectivity?**
The share of rows a condition keeps; indexes pay off when it is small.

---

## 10. Cheat-sheet

> - Sorted tree of pages: equality, range, order
> - Speeds reads, taxes writes
> - A function on the column hides it
> - **#1 trap:** assuming an index is used without reading the plan

## 11. Try it yourself

1. Drop the index and time the lookups again.
2. Index `lower(email)` and check the plan.
3. How deep is a tree with 500 keys per node and a billion rows? *(4 levels.)*
