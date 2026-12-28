# L084 · JDBC and Prepared Statements

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | basic |
| **Code** | [`L084_JDBCAndPreparedStatements.py`](./L084_JDBCAndPreparedStatements.py) · `./run.sh 84` |

---

## 1. The problem in plain words

The application talks to the database through a driver. In Java that API is **JDBC**. Frameworks sit on top of it, and their errors make sense once you know it.

## 2. The pattern

```java
String sql = "SELECT id, name FROM person WHERE city = ?";
try (Connection c = dataSource.getConnection();
     PreparedStatement ps = c.prepareStatement(sql)) {
    ps.setString(1, city);                 // parameters start at 1
    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) { ... rs.getLong("id") ... }
    }
}                                          // closed in reverse order, even on exceptions
```

## 3. Why prepared statements

- **No SQL injection:** the value travels apart from the SQL text.
- The database can reuse the parsed statement.
- They do **not** work for table or column names; choose those from a fixed list in code.

## 4. Transactions

```java
c.setAutoCommit(false);
try { ...; c.commit(); }
catch (SQLException e) { c.rollback(); throw e; }
```
Auto-commit is **on** by default: each statement is its own transaction.

## 5. Batches and large results

`addBatch()` / `executeBatch()` saves round trips. `setFetchSize(n)` streams a large result instead of loading it all (drivers have their own conditions for this).

## 6. In real backend work

You will mostly use `JdbcTemplate` / `JdbcClient` or JPA, which do the closing and translate errors. For bulk inserts turn on driver rewriting (`reWriteBatchedInserts` for PostgreSQL, `rewriteBatchedStatements` for MySQL) and measure.

---

## 7. Traps

| Trap | Effect |
|---|---|
| `Statement` with concatenated input | injection |
| Catching and ignoring `SQLException` | half-done work committed later |
| Huge `IN` lists | parameter limits and poor plans |
| Reading a million rows into a list | out of memory |

---

## 8. Interview questions

**Q1. `Statement` against `PreparedStatement`?**
The prepared one sends values separately from SQL and can reuse parsing.

**Q2. What does `executeUpdate` return?**
The number of affected rows: check it, for example with optimistic locking.

**Q3. What is a SQLState?**
A standard error code, such as class 23 for constraint violations; better to test than message text.

---

## 9. Cheat-sheet

> - try-with-resources for connection, statement, result
> - `?` for every value
> - Auto-commit off for multi-step work
> - **#1 trap:** leaking a connection on an exception path

## 10. Try it yourself

1. Sort by a column chosen by the user, safely.
2. What does `rs.getInt` return for NULL? *(0: check `rs.wasNull()`.)*
3. Where does a pool change what `close()` means? *(It returns the connection.)*

*The program uses Python's `sqlite3`, because a JDBC driver is not bundled; the ideas are the same.*
