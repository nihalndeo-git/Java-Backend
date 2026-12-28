# L111 · Entities and the Persistence Context

| | |
|---|---|
| **Module** | JPA and Hibernate |
| **Level** | core |
| **Code** | [`L111_EntitiesAndThePersistenceContext.java`](./L111_EntitiesAndThePersistenceContext.java) · `./run.sh 111` |

---

## 1. The problem in plain words

JPA lets you work with objects while Hibernate writes the SQL. To predict that SQL you must know the **persistence context**: its memory of the entities in this transaction.

## 2. An entity

```java
@Entity
class Order {
    @Id @GeneratedValue Long id;
    @Enumerated(EnumType.STRING) Status status;     // never ORDINAL
    @Version int version;
    protected Order() {}                            // JPA needs a no-argument constructor
}
```

## 3. Four states

| State | Meaning |
|---|---|
| Transient | new object, unknown to JPA |
| **Managed** | tracked: changes are saved |
| Detached | was managed, context closed |
| Removed | will be deleted |

## 4. What the context does

- **First-level cache / identity map:** the same id gives the same object within one context.
- **Dirty checking:** at flush, changed fields of managed entities become `UPDATE`s. You do not call `save`.
- **Write-behind:** SQL is sent at **flush**: before commit, before a related query, or on request.

```java
@Transactional
void ship(long id) {
    Order o = em.find(Order.class, id);   // SELECT
    o.setStatus(SHIPPED);                 // no call needed
}                                          // commit → flush → UPDATE
```

## 5. persist, merge

`persist` makes **that object** managed. `merge` **copies** a detached object's state into a managed one and returns it: the argument stays detached.

## 6. Traps

| Trap | Effect |
|---|---|
| Changing a detached entity | nothing saved |
| Ignoring what `merge` returns | later changes lost |
| Setting every field from a request on a managed entity | accidental updates |
| `equals` using a generated id naively | entity "disappears" from a `HashSet` after saving |
| Huge batch in one context | memory and slow flush |

## 7. Interview questions

**Q1. Why was it updated although I never called save?**
It was managed; dirty checking at flush.

**Q2. `persist` against `merge`?**
Section 5.

**Q3. What is the second-level cache?**
An optional cache shared across transactions; it needs a plan for invalidation.

## 8. Cheat-sheet

> - Managed = tracked
> - One id, one object per context
> - SQL at flush, not at the setter
> - **#1 trap:** detached objects

## 9. Try it yourself

1. Add `remove` to the context.
2. Why does a JPQL query trigger a flush first?
3. Why `EnumType.STRING`? *(Reordering the enum would silently change stored meanings.)*
