"""L081: query plans with and without an index. Run: ./run.sh 81"""
import sqlite3


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    db = sqlite3.connect(":memory:")
    q = lambda sql, *a: db.execute(sql, a).fetchall()
    plan = lambda sql: " | ".join(r[-1] for r in db.execute("EXPLAIN QUERY PLAN " + sql))

    db.execute("CREATE TABLE user(id INTEGER PRIMARY KEY, email TEXT, age INTEGER)")
    db.executemany("INSERT INTO user(email, age) VALUES (?,?)",
                   [("u%d@x.com" % i, i % 60) for i in range(20000)])
    sql = "SELECT * FROM user WHERE email = 'u19000@x.com'"
    print(" ", plan(sql))
    check("SCAN" in plan(sql), "no index: every row is read")
    db.execute("CREATE INDEX idx_email ON user(email)")
    print(" ", plan(sql))
    check("idx_email" in plan(sql), "with an index it searches")
    check("idx_email" not in plan("SELECT * FROM user WHERE lower(email) = 'u1@x.com'"), "lower(email) cannot use it")
    db.execute("CREATE INDEX idx_lower ON user(lower(email))")
    check("idx_lower" in plan("SELECT * FROM user WHERE lower(email) = 'u1@x.com'"), "an expression index can")
    check("idx_email" in plan("SELECT * FROM user WHERE email BETWEEN 'u1' AND 'u2'"), "ranges use the order")
    print("All checks passed.")


if __name__ == "__main__":
    main()
