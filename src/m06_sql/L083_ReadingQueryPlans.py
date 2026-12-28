"""L083: sorting, joins and N+1 seen through the plan. Run: ./run.sh 83"""
import sqlite3


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    db = sqlite3.connect(":memory:")
    q = lambda sql, *a: db.execute(sql, a).fetchall()
    plan = lambda sql: " | ".join(r[-1] for r in db.execute("EXPLAIN QUERY PLAN " + sql))

    db.executescript("""CREATE TABLE author(id INTEGER PRIMARY KEY, name TEXT);
    CREATE TABLE book(id INTEGER PRIMARY KEY, author_id INT, title TEXT, year INT);""")
    db.executemany("INSERT INTO author VALUES (?,?)", [(i, "a%d" % i) for i in range(100)])
    db.executemany("INSERT INTO book(author_id,title,year) VALUES (?,?,?)",
                   [(i % 100, "t%d" % i, 1900 + i % 120) for i in range(5000)])
    sql = "SELECT title FROM book ORDER BY year LIMIT 5"
    check("TEMP B-TREE" in plan(sql), "no index on year: everything is sorted for 5 rows")
    db.execute("CREATE INDEX idx_year ON book(year)")
    check("TEMP B-TREE" not in plan(sql), "the index is already in order")
    join = "SELECT a.name, b.title FROM author a JOIN book b ON b.author_id = a.id WHERE a.id = 3"
    print(" ", plan(join))
    db.execute("CREATE INDEX idx_author ON book(author_id)")
    check("idx_author" in plan(join), "the join now looks up books by author")

    seen = []
    db.set_trace_callback(seen.append)
    for (a,) in q("SELECT id FROM author LIMIT 20"):
        q("SELECT COUNT(*) FROM book WHERE author_id = ?", a)
    n_plus_1 = len(seen)
    seen.clear()
    q("SELECT author_id, COUNT(*) FROM book WHERE author_id < 20 GROUP BY author_id")
    check(n_plus_1 == 21 and len(seen) == 1, "21 statements against 1 for the same answer")
    print("All checks passed.")


if __name__ == "__main__":
    main()
