"""L082: composite, covering and partial indexes in real plans. Run: ./run.sh 82"""
import sqlite3


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    db = sqlite3.connect(":memory:")
    q = lambda sql, *a: db.execute(sql, a).fetchall()
    plan = lambda sql: " | ".join(r[-1] for r in db.execute("EXPLAIN QUERY PLAN " + sql))

    db.execute("CREATE TABLE orders(id INTEGER PRIMARY KEY, customer INT, status TEXT, created INT, note TEXT)")
    db.executemany("INSERT INTO orders(customer,status,created,note) VALUES (?,?,?,'')",
                   [(i % 500, "open" if i % 100 == 0 else "done", i) for i in range(30000)])
    db.execute("CREATE INDEX idx_csc ON orders(customer, status, created)")
    p = plan("SELECT * FROM orders WHERE customer=7 AND status='done' AND created>100")
    print(" ", p)
    check("customer=? AND status=? AND created>?" in p, "all three columns narrow the search")
    p = plan("SELECT * FROM orders WHERE customer=7 AND created>100")
    check("(customer=?)" in p, "a gap: only the first column searches")
    check("SCAN" in plan("SELECT * FROM orders WHERE created = 5 AND note = ''"), "no leftmost column, no search")
    check("COVERING" in plan("SELECT status, created FROM orders WHERE customer=7"), "covered by the index")
    check("COVERING" not in plan("SELECT note FROM orders WHERE customer=7"), "one extra column needs the table")
    db.execute("CREATE INDEX idx_open ON orders(created) WHERE status='open'")
    check("idx_open" in plan("SELECT * FROM orders WHERE status='open' AND created>100"), "partial index used")
    check("idx_open" not in plan("SELECT * FROM orders WHERE created>100"), "not for rows it does not contain")
    print("All checks passed.")


if __name__ == "__main__":
    main()
