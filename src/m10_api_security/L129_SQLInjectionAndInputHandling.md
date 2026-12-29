# L129 · SQL Injection and Input Handling

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | core |
| **Code** | [`L129_SQLInjectionAndInputHandling.py`](./L129_SQLInjectionAndInputHandling.py) · `./run.sh 129` |

---

## 1. The problem in plain words

If user input is glued into a query, the user can write part of the query. That is **injection**: data treated as code.

## 2. The attack, on your own toy database

```python
f"SELECT * FROM users WHERE name = '{name}' AND pw = '{pw}'"
# name = "admin' --"   → the password check becomes a comment
```

`' OR '1'='1` returns every row, and `UNION SELECT` reads other tables.

## 3. The fix: parameters

```python
db.execute("SELECT * FROM users WHERE name = ?", (name,))
```

```java
var ps = conn.prepareStatement("SELECT * FROM users WHERE name = ?");
ps.setString(1, name);
```

The query's structure is fixed **before** the value arrives, so a quote is just a character.

## 4. What parameters cannot do

Table names, column names and `ASC`/`DESC` cannot be parameters. Map the user's choice through an **allow-list**. In `LIKE`, a user's `%` is still a wildcard: escape it.

## 5. The same idea elsewhere

| Input reaches | Defence |
|---|---|
| Shell command | pass an argument list, no shell |
| File path | resolve it, then check it stays inside the folder |
| HTML | output encoding (next lesson) |
| LLM prompt | treat retrieved text as untrusted; limit what tools can do |

## 6. In real backend work

ORMs parameterise for you until someone concatenates inside `@Query(nativeQuery = true)`. Give the application's database account only what it needs. Validation at the edge (type, length, range) is a second layer, not the fix.

## 7. Traps

| Trap | Effect |
|---|---|
| Escaping quotes by hand | some encoding or numeric case slips through |
| Trusting values read back from your own database | second-order injection |
| Showing database errors | guides the attacker |

## 8. Interview questions

**Q1. Why do prepared statements stop injection?** Code and data travel separately.

**Q2. Are stored procedures safe?** Only if they do not build SQL by concatenation.

## 9. Cheat-sheet

> - Parameters for values
> - Allow-list for identifiers
> - Least-privilege account
> - **#1 trap:** the one dynamic `ORDER BY`

## 10. Try it yourself

1. Add a search with an escaped `LIKE`.
2. Why does validation alone fail for names like O'Brien?
