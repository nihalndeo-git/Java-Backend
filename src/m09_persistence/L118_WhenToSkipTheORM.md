# L118 · When to Skip the ORM

| | |
|---|---|
| **Module** | JPA and Hibernate |
| **Level** | core |
| **Code** | [`L118_WhenToSkipTheORM.java`](./L118_WhenToSkipTheORM.java) · `./run.sh 118` |

---

## 1. The problem in plain words

An ORM is good at loading an object, changing it and saving it. It is poor at reports and bulk work. You may use both.

## 2. Choose by task

| Task | Tool |
|---|---|
| Create and update one aggregate | JPA |
| Complex report, window functions, CTEs | SQL (`JdbcClient`, jOOQ, native query) |
| Bulk update or delete | one statement |
| Huge import | JDBC batch or `COPY` |
| Simple service with few tables | Spring JDBC may be enough |

## 3. Mixing safely

Same data source and transaction manager. JPA does not know what plain SQL changed: **flush before** and **clear after** if both touch the same rows.

## 4. Native queries

Full power of the database, at the price of portability and compile-time checking. Always bind parameters. Test them against the real database.

## 5. Traps

| Trap | Effect |
|---|---|
| Reports through entities | millions of objects |
| Concatenated native SQL | injection |
| Plain SQL under a cached entity | stale reads |
| Rewriting everything to SQL out of one slow query | losing what the ORM did well |

## 6. Interview questions

**Q1. Is Hibernate slow?**
It runs the SQL your mapping and code imply. Read that SQL.

**Q2. What is jOOQ?**
Type-checked SQL written in Java, generated from the schema.

**Q3. What is CQRS in this small sense?**
One model for changes, separate queries for reads.

## 7. Cheat-sheet

> - ORM for changes, SQL for reports and bulk
> - Flush before, clear after
> - **#1 trap:** one tool for every job

## 8. Try it yourself

1. Write "raise all prices 10%" both ways and count statements.
2. Why must the context be cleared afterwards?
3. Which of your screens would you write in SQL?
