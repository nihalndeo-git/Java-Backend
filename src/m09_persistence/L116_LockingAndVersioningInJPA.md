# L116 · Locking and Versioning in JPA

| | |
|---|---|
| **Module** | JPA and Hibernate |
| **Level** | core |
| **Code** | [`L116_LockingAndVersioningInJPA.java`](./L116_LockingAndVersioningInJPA.java) · `./run.sh 116` |

---

## 1. The problem in plain words

Two requests load the same order, both change it, the later one silently overwrites the earlier. JPA offers both kinds of protection (lesson 92).

## 2. Optimistic

```java
@Version int version;
```
Hibernate adds `where id = ? and version = ?` and increases the version. Zero rows → `OptimisticLockException` (Spring: `ObjectOptimisticLockingFailureException`).

## 3. Pessimistic

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select a from Account a where a.id = :id")
Account lockById(long id);                       // SELECT ... FOR UPDATE
```
Set a lock timeout, and lock several rows in a fixed order.

## 4. Across requests

The version must travel to the client and back (field or `ETag`). If you simply re-read the entity and copy the new values on it, you compare the version with **itself** and protect nothing.

```java
if (order.getVersion() != request.version()) throw new Conflict();
```

Setting the version field on a managed entity does not do this for you.

## 5. Retrying

Retry only if the operation can be recomputed from fresh data, in a **new** transaction. For a human edit, show the conflict.

## 6. Traps

| Trap | Effect |
|---|---|
| No `@Version` | last write wins |
| Version not exposed in the API | lost updates across screens |
| Bulk JPQL update | version unchanged |
| Retry inside the failed transaction | it is already rollback-only |

## 7. Interview questions

**Q1. When is the check made?**
At flush, in the `UPDATE` itself.

**Q2. Which status code for the client?**
409 or 412.

**Q3. Optimistic for a counter under heavy load?**
Poor: use an atomic update.

## 8. Cheat-sheet

> - `@Version` by default for editable data
> - Send the version to the client
> - **#1 trap:** re-reading and overwriting

## 9. Try it yourself

1. Make the second writer retry and show both changes kept.
2. When is `OPTIMISTIC_FORCE_INCREMENT` useful? *(A change in a child should conflict on the parent.)*
3. Draw the lost update across two browser tabs.
