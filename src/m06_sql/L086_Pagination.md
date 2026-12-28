# L086 · Pagination

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | core |
| **Code** | [`L086_Pagination.py`](./L086_Pagination.py) · `./run.sh 86` |

---

## 1. The problem in plain words

A list has a million rows; you show 20. How you fetch "the next 20" matters.

## 2. Two ways

| | Offset | Keyset (cursor) |
|---|---|---|
| Query | `ORDER BY id LIMIT 20 OFFSET 100000` | `WHERE id > ? ORDER BY id LIMIT 20` |
| Cost of a deep page | reads and throws away 100,000 rows | index jump, constant |
| Rows added or removed meanwhile | duplicates or gaps | stable |
| Jump to page 500 | yes | no |

## 3. Sorting by a column that is not unique

Add the id as a tie-breaker, in the sort **and** in the condition:

```sql
WHERE (created, id) < (?, ?) ORDER BY created DESC, id DESC LIMIT 20
```
with an index on `(created, id)`.

## 4. API shape

Return an opaque `nextCursor`; cap `limit` on the server. A total count of a huge table is expensive: give "has more" instead (ask for one row more than the page).

## 5. In real backend work

Spring Data offers `Pageable` (offset, with a count query) and `Slice` (no count); for keyset there is scrolling with `ScrollPosition`. Put a maximum on page size at the server.

---

## 6. Traps

| Trap | Effect |
|---|---|
| `COUNT(*)` on every page of a huge table | slow endpoint |
| Unlimited `size` parameter | one request dumps the table |
| Cursor the client can edit freely | probing other data |
| Sorting by a mutable column | items move between pages |

---

## 7. Interview questions

**Q1. Why is `OFFSET 1000000` slow?**
The rows before it are still produced and discarded.

**Q2. How to show "page 7 of 120"?**
Offset with a count, perhaps cached or capped; say the cost.

**Q3. Export of all rows?**
Keyset loop in batches, or a database cursor, never offsets.

---

## 8. Cheat-sheet

> - Offset for small admin tables, keyset for feeds and exports
> - Unique sort key
> - Limit + 1 for "has more"
> - **#1 trap:** ordering by a non-unique column

## 9. Try it yourself

1. Remove the tie-breaker and find the lost rows.
2. Encode the cursor so clients cannot rely on its contents.
3. Implement "previous page".
