"""L073: keys and the constraints that protect them. Run: ./run.sh 73"""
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
    CREATE TABLE customer(id INTEGER PRIMARY KEY, email TEXT NOT NULL UNIQUE);
    CREATE TABLE orders(id INTEGER PRIMARY KEY,
        customer_id INTEGER NOT NULL REFERENCES customer(id) ON DELETE RESTRICT, total INTEGER NOT NULL);
    CREATE TABLE product(id INTEGER PRIMARY KEY, name TEXT);
    CREATE TABLE order_item(order_id INTEGER REFERENCES orders(id), product_id INTEGER REFERENCES product(id),
        qty INTEGER NOT NULL, PRIMARY KEY(order_id, product_id));
    INSERT INTO customer VALUES (1, 'asha@example.com');
    INSERT INTO orders VALUES (10, 1, 500);
    INSERT INTO product VALUES (7, 'pen');
    INSERT INTO order_item VALUES (10, 7, 2);
    """)

    def rejected(sql):
        try:
            db.execute(sql)
        except sqlite3.IntegrityError as e:
            print("  refused:", e)
            return True
        return False

    check(rejected("INSERT INTO customer VALUES (2, 'asha@example.com')"), "the natural key stays unique")
    check(rejected("INSERT INTO orders VALUES (11, 99, 1)"), "no order for a customer who does not exist")
    check(rejected("DELETE FROM customer WHERE id = 1"), "a customer with orders cannot be deleted")
    check(rejected("INSERT INTO order_item VALUES (10, 7, 5)"), "one row per order and product")
    db.execute("UPDATE customer SET email = 'new@example.com' WHERE id = 1")
    check(q("SELECT c.email FROM orders o JOIN customer c ON c.id = o.customer_id") == [("new@example.com",)],
          "one update, and every order sees the new address")
    print("All checks passed.")


if __name__ == "__main__":
    main()
