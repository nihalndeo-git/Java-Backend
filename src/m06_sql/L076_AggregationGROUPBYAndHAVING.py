"""L076: grouping, HAVING and the LEFT JOIN count trap. Run: ./run.sh 76"""
import sqlite3


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    db = sqlite3.connect(":memory:")
    db.execute("PRAGMA foreign_keys = ON")
    q = lambda sql, *args: db.execute(sql, args).fetchall()
    db.executescript("""
    CREATE TABLE customer(id INTEGER PRIMARY KEY, city TEXT);
    CREATE TABLE orders(id INTEGER PRIMARY KEY, customer_id INTEGER, total INTEGER, status TEXT);
    INSERT INTO customer VALUES (1,'Pune'), (2,'Pune'), (3,'Delhi'), (4,NULL);
    INSERT INTO orders VALUES (1,1,100,'paid'), (2,1,40,'open'), (3,2,70,'paid');
    """)
    check(q("SELECT city, COUNT(*) FROM customer GROUP BY city ORDER BY city") ==
          [(None, 1), ("Delhi", 1), ("Pune", 2)], "one group per value, nulls together")
    check(q("""SELECT c.city, SUM(o.total) FROM customer c JOIN orders o ON o.customer_id = c.id
               WHERE o.status = 'paid' GROUP BY c.city HAVING SUM(o.total) > 100""") == [("Pune", 170)],
          "WHERE removes rows, HAVING removes groups")
    bad = q("""SELECT c.id, COUNT(*), COUNT(o.id) FROM customer c LEFT JOIN orders o ON o.customer_id = c.id
               WHERE c.id = 3 GROUP BY c.id""")
    check(bad == [(3, 1, 0)], "COUNT(*) says 1 order, COUNT(o.id) says 0")
    check(q("SELECT SUM(CASE WHEN status='paid' THEN 1 ELSE 0 END), COUNT(*) FROM orders") == [(2, 3)],
          "conditional count")
    check(q("SELECT MAX(total) FROM orders WHERE total < (SELECT MAX(total) FROM orders)") == [(70,)],
          "second highest")
    print("All checks passed.")


if __name__ == "__main__":
    main()
