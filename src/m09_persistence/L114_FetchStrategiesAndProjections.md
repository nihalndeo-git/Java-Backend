# L114 · Fetch Strategies and Projections

| | |
|---|---|
| **Module** | JPA and Hibernate |
| **Level** | advanced |
| **Code** | [`L114_FetchStrategiesAndProjections.java`](./L114_FetchStrategiesAndProjections.java) · `./run.sh 114` |

---

## 1. The problem in plain words

An entity carries every column and relations you may not need. For reads, ask for exactly the shape of the screen.

## 2. Options

```java
record OrderRow(long id, String customer, int total) {}

@Query("select new com.x.OrderRow(o.id, c.name, o.total) from Order o join o.customer c")
List<OrderRow> rows(Pageable page);

interface NameOnly { String getName(); }           // interface projection
List<NameOnly> findByCity(String city);
```

| | Entity | Projection |
|---|---|---|
| Tracked, dirty-checked | yes | no |
| Columns read | all | chosen |
| Lazy surprises | yes | none |
| Use for | changing data | showing data |

## 3. Fetch strategy

Declare relations `LAZY`. Decide per **use case** with a fetch join or graph. `EAGER` in the mapping cannot be switched off per query.

Fetch types describe **when**; fetch mode (join, select, subselect) describes **how**.

## 4. Read-only work

`@Transactional(readOnly = true)` lets Hibernate skip dirty checking, saving memory and time on large reads.

## 5. Traps

| Trap | Effect |
|---|---|
| Loading entities to build a list page | 30 columns for 3 |
| `findAll()` then filter in Java | reads the table |
| Computing a count by loading the collection | use a count query |
| Open projections with SpEL | select everything anyway |

## 6. Interview questions

**Q1. When do you avoid returning entities?**
At the API boundary and for list screens.

**Q2. Why is a covering index relevant to projections?**
Few columns may be answered from the index alone.

**Q3. `EntityGraph` against fetch join?**
Same aim; the graph adds fetching to a derived or existing query.

## 7. Cheat-sheet

> - Entities to write, projections to read
> - Lazy mapping, explicit fetch
> - **#1 trap:** `findAll` for everything

## 8. Try it yourself

1. Add a total per customer as a projection with `group by`.
2. Estimate bytes saved for 10,000 rows.
3. What breaks if a projection is modified?
