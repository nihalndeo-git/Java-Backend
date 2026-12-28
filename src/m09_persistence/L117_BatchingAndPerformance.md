# L117 · Batching and Performance

| | |
|---|---|
| **Module** | JPA and Hibernate |
| **Level** | advanced |
| **Code** | [`L117_BatchingAndPerformance.java`](./L117_BatchingAndPerformance.java) · `./run.sh 117` |

---

## 1. The problem in plain words

Saving 10,000 rows one statement at a time is 10,000 round trips and a context holding 10,000 objects.

## 2. Turning on batching

```yaml
spring.jpa.properties.hibernate:
  jdbc.batch_size: 50
  order_inserts: true
  order_updates: true
```

and in the loop:

```java
for (int i = 0; i < rows.size(); i++) {
    em.persist(rows.get(i));
    if (i % 50 == 49) { em.flush(); em.clear(); }
}
```

**`GenerationType.IDENTITY` disables insert batching:** the id is only known after each insert. Use a sequence with an allocation size.

## 3. Other costs

| Cost | Cure |
|---|---|
| Dirty checking thousands of entities | read-only, projections, `clear()` |
| Update row by row | one bulk `UPDATE ... WHERE` |
| Very large imports | plain JDBC batch or the database's `COPY` |
| One enormous transaction | commit in chunks, make it restartable |

## 4. Measure

Log statistics (`hibernate.generate_statistics`), count statements and time them. Guessing is how settings get added that do nothing.

## 5. Traps

| Trap | Effect |
|---|---|
| `IDENTITY` with `batch_size` set | no batching, silently |
| `clear()` then using old objects | detached: changes lost |
| Batch size of 10,000 | memory and packet limits |
| Cascade to large collections | more statements than you think |

## 6. Interview questions

**Q1. Why `flush` then `clear`?**
Flush sends the SQL; clear frees the memory.

**Q2. How does a sequence with allocation size 50 help?**
One call reserves 50 ids.

**Q3. When do you skip JPA here?**
Bulk loads and set-based updates.

## 7. Cheat-sheet

> - Batch size + ordering + sequence ids
> - Flush and clear in chunks
> - Set-based beats row-based
> - **#1 trap:** IDENTITY

## 8. Try it yourself

1. Compare round trips for batch sizes 1, 50 and 500.
2. Where should chunk commits go in the loop?
3. How do you make a half-finished import safe to rerun?
