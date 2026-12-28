# L113 · Lazy Loading and the N+1 Problem

| | |
|---|---|
| **Module** | JPA and Hibernate |
| **Level** | advanced |
| **Code** | [`L113_LazyLoadingAndTheN1Problem.java`](./L113_LazyLoadingAndTheN1Problem.java) · `./run.sh 113` |

---

## 1. The problem in plain words

A relation marked **lazy** is loaded only when touched. Convenient, until you touch it in a loop: one query for the list and one for **each** row. That is **N+1**.

## 2. What it looks like

```java
List<Order> orders = repo.findAll();              // 1 query
for (Order o : orders) o.getCustomer().getName(); // + N queries
```

## 3. Fixes

| Fix | How | Note |
|---|---|---|
| Fetch join | `select o from Order o join fetch o.customer` | one query |
| Entity graph | `@EntityGraph(attributePaths = "customer")` | same, declarative |
| Batch size | `@BatchSize` / `default_batch_fetch_size` | N/size queries with `IN` |
| Projection | select only the columns for the screen | often best |

A fetch join on a **collection** multiplies rows, and with paging Hibernate then pages **in memory**. Page the parent ids first, then fetch the children for those ids. Fetching two `List` collections at once fails (`MultipleBagFetchException`).

## 4. LazyInitializationException

Touching an unloaded relation after the context has closed. Load what you need inside the transaction, or map to a response object there. `spring.jpa.open-in-view` hides it by keeping the context open during rendering: turn it off.

## 5. Making it visible

Log SQL in development, count queries in tests, watch query counts per request.

## 6. Traps

| Trap | Effect |
|---|---|
| Making everything eager | huge joins everywhere |
| Fixing with `open-in-view` | queries from the view layer |
| Test data with one row | N+1 is invisible |

## 7. Interview questions

**Q1. Does eager loading fix N+1?**
No. With queries (not `find`) eager relations are often loaded by extra selects.

**Q2. How do you detect it?**
Count statements in a test with several parents.

**Q3. Paging with a collection fetch?**
Two queries: ids page, then details.

## 8. Cheat-sheet

> - Lazy by default, fetch per use case
> - Fetch join, batch or projection
> - **#1 trap:** the loop over a lazy relation

## 9. Try it yourself

1. Batch size 10 with 100 orders: how many queries? *(1 + 10.)*
2. Why does a join with items repeat the order?
3. Write the two-step paging.
