# L107 · @Transactional Deep Dive

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | advanced |
| **Code** | [`L107_TransactionalDeepDive.java`](./L107_TransactionalDeepDive.java) · `./run.sh 107` |

---

## 1. The problem in plain words

One annotation starts, commits and rolls back transactions. Its defaults surprise people in production.

## 2. What happens

```
proxy: get connection → autocommit off → your method → commit, or rollback on failure
```
The connection is bound to the **thread** until the method ends.

## 3. Rollback rules

| Thrown | Default |
|---|---|
| `RuntimeException`, `Error` | rollback |
| checked exception | **commit** (change with `rollbackFor = Exception.class`) |
| exception caught inside the method | commit, the proxy never sees it |

## 4. Propagation

| Value | If a transaction exists | If not |
|---|---|---|
| `REQUIRED` (default) | join it | start one |
| `REQUIRES_NEW` | suspend it, start another | start one |
| `NESTED` | savepoint inside it | start one |
| `SUPPORTS` / `MANDATORY` / `NEVER` | join / join / fail | none / fail / none |

With `REQUIRED`, an inner failure marks the **whole** transaction rollback-only. Catching it outside then gives `UnexpectedRollbackException` at commit.

`REQUIRES_NEW` needs a **second connection**.

## 5. Other settings

`isolation`, `timeout`, `readOnly` (a hint: less dirty checking, possible replica routing).

## 6. When it does nothing

Self-invocation · `private` method · object made with `new` · a different thread (`@Async`, parallel stream) · the wrong transaction manager.

## 7. Traps

| Trap | Effect |
|---|---|
| HTTP call inside | locks and a connection held for seconds |
| Publishing an event before commit | consumers cannot find the data: use `@TransactionalEventListener(AFTER_COMMIT)` |
| On the controller | spans far too much |

## 8. Interview questions

**Q1. A checked exception is thrown. Is the data saved?**
Yes, by default it commits.

**Q2. You want an audit row even when the business action fails.**
Write it with `REQUIRES_NEW` in another bean.

**Q3. Why did my annotation do nothing?**
Walk the list in section 6.

## 9. Cheat-sheet

> - Runtime rolls back, checked commits
> - `REQUIRED` shares fate
> - Short, no network
> - **#1 trap:** catching the exception inside

## 10. Try it yourself

1. Add `rollbackFor` for the checked case.
2. Which rows survive with `REQUIRES_NEW` when the outer one fails?
3. Where should the retry for a deadlock sit?
