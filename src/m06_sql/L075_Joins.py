"""L075: joins, the ON/WHERE trap and fan-out. Run: ./run.sh 75"""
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
    CREATE TABLE customer(id INTEGER PRIMARY KEY, name TEXT);
    CREATE TABLE orders(id INTEGER PRIMARY KEY, customer_id INTEGER, total INTEGER, status TEXT);
    CREATE TABLE ticket(id INTEGER PRIMARY KEY, customer_id INTEGER);
    INSERT INTO customer VALUES (1,'asha'), (2,'ben');
    INSERT INTO orders VALUES (1,1,100,'paid'), (2,1,50,'open');
    INSERT INTO ticket VALUES (1,1), (2,1), (3,1);
    """)
    check(len(q("SELECT * FROM customer c JOIN orders o ON o.customer_id = c.id")) == 2, "inner: ben has no row")
    check(len(q("SELECT * FROM customer c LEFT JOIN orders o ON o.customer_id = c.id")) == 3, "left: ben stays")
    where = q("SELECT c.name FROM customer c LEFT JOIN orders o ON o.customer_id = c.id WHERE o.status = 'paid'")
    on = q("SELECT c.name FROM customer c LEFT JOIN orders o ON o.customer_id = c.id AND o.status = 'paid'")
    check(where == [("asha",)] and len(on) == 2, "a filter in WHERE turns the left join into an inner one")

    wrong = q("""SELECT SUM(o.total) FROM customer c JOIN orders o ON o.customer_id = c.id
                 JOIN ticket t ON t.customer_id = c.id""")[0][0]
    check(wrong == 450, "three tickets triple the order total")
    right = q("SELECT (SELECT SUM(total) FROM orders WHERE customer_id = 1)")[0][0]
    check(right == 150, "aggregate first")
    check(q("""SELECT name FROM customer c
               WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.customer_id = c.id)""") == [("ben",)],
          "anti join")
    print("All checks passed.")


if __name__ == "__main__":
    main()
