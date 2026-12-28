"""L079: an update anomaly, and a derived column kept correct by a trigger. Run: ./run.sh 79"""
import sqlite3


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    db = sqlite3.connect(":memory:")
    db.execute("PRAGMA foreign_keys = ON")
    q = lambda sql, *args: db.execute(sql, args).fetchall()
    db.execute("CREATE TABLE flat(order_id INTEGER, customer TEXT, email TEXT)")
    db.executemany("INSERT INTO flat VALUES (?,?,?)", [(1, "asha", "old@x"), (2, "asha", "old@x")])
    db.execute("UPDATE flat SET email = 'new@x' WHERE order_id = 1")
    check(q("SELECT COUNT(DISTINCT email) FROM flat WHERE customer = 'asha'") == [(2,)],
          "update anomaly: one customer, two addresses")

    db.executescript("""
    CREATE TABLE product(id INTEGER PRIMARY KEY, price INTEGER);
    CREATE TABLE orders(id INTEGER PRIMARY KEY, total INTEGER NOT NULL DEFAULT 0);
    CREATE TABLE item(order_id INTEGER, product_id INTEGER, qty INTEGER, unit_price INTEGER);
    CREATE TRIGGER item_added AFTER INSERT ON item BEGIN
      UPDATE orders SET total = total + NEW.qty * NEW.unit_price WHERE id = NEW.order_id; END;
    INSERT INTO product VALUES (1, 10);
    INSERT INTO orders(id) VALUES (1);
    INSERT INTO item SELECT 1, id, 3, price FROM product WHERE id = 1;
    """)
    check(q("SELECT total FROM orders") == [(30,)], "the derived total is maintained in the same transaction")
    db.execute("UPDATE product SET price = 99")
    check(q("SELECT unit_price FROM item") == [(10,)], "the order keeps the price of that day")
    db.execute("DELETE FROM item")
    check(q("SELECT total FROM orders") == [(30,)], "nobody handled delete: the copy is now wrong")
    print("All checks passed.")


if __name__ == "__main__":
    main()
