# L115 · Spring Data Repositories

| | |
|---|---|
| **Module** | JPA and Hibernate |
| **Level** | core |
| **Code** | [`L115_SpringDataRepositories.java`](./L115_SpringDataRepositories.java) · `./run.sh 115` |

---

## 1. The problem in plain words

Data access code is repetitive. Spring Data writes it from an interface.

## 2. What you get

```java
interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByStatusAndTotalGreaterThanOrderByIdDesc(Status s, int total);   // derived
    boolean existsByReference(String reference);

    @Query("select o from Order o join fetch o.items where o.id = :id")
    Optional<Order> findWithItems(long id);

    @Modifying
    @Query("update Order o set o.status = 'EXPIRED' where o.createdAt < :cutoff")
    int expire(Instant cutoff);
}
```

The method **name** is parsed into a query. A wrong property name fails at start.

## 3. Behaviour to know

- `save` calls `persist` for new entities and `merge` otherwise.
- `findById` returns `Optional`; `getReferenceById` returns a lazy reference without a query.
- `@Modifying` bulk queries skip the persistence context: managed objects are now stale (`clearAutomatically`), and `@Version` is not increased for you.
- Repository methods are transactional on their own; put the transaction around the **use case** in the service.

## 4. Traps

| Trap | Effect |
|---|---|
| Very long derived names | unreadable: write the query |
| `deleteBy...` | loads each entity and deletes one by one |
| `findAll()` on a big table | out of memory |
| Calling `save` in a loop without batching | many round trips |

## 5. Interview questions

**Q1. How does an interface work without an implementation?**
Spring creates a proxy at start.

**Q2. How are dynamic filters built?**
Specifications or a query builder.

**Q3. `JpaRepository` against `CrudRepository`?**
The former adds paging, sorting and flush and batch operations.

## 6. Cheat-sheet

> - Derived for simple, `@Query` for the rest
> - Bulk updates bypass the context
> - Transaction in the service
> - **#1 trap:** stale objects after `@Modifying`

## 7. Try it yourself

1. Add `LessThan` to the parser.
2. What SQL does `existsBy` need?
3. Why does a typo fail at start and not at call time?
