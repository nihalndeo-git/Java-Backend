"""L084: parameters, transactions and batches. Run: ./run.sh 84"""
import sqlite3


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    db = sqlite3.connect(":memory:")
    q = lambda sql, *a: db.execute(sql, a).fetchall()
    plan = lambda sql: " | ".join(r[-1] for r in db.execute("EXPLAIN QUERY PLAN " + sql))

    db.isolation_level = None  # explicit BEGIN and COMMIT
    db.execute("CREATE TABLE acct(id INTEGER PRIMARY KEY, owner TEXT, cents INT CHECK (cents >= 0))")
    db.executemany("INSERT INTO acct VALUES (?,?,?)", [(1, "asha", 100), (2, "ben", 0)])

    evil = "asha' OR '1'='1"
    check(len(q("SELECT * FROM acct WHERE owner = '" + evil + "'")) == 2, "string building leaks every row")
    check(q("SELECT * FROM acct WHERE owner = ?", evil) == [], "a parameter cannot change the query")

    def transfer(amount):
        db.execute("BEGIN")
        try:
            db.execute("UPDATE acct SET cents = cents + ? WHERE id = 2", (amount,))
            db.execute("UPDATE acct SET cents = cents - ? WHERE id = 1", (amount,))
            db.execute("COMMIT")
            return True
        except sqlite3.IntegrityError:
            db.execute("ROLLBACK")
            return False

    check(not transfer(500), "not enough money")
    check(q("SELECT cents FROM acct ORDER BY id") == [(100,), (0,)], "the credit was rolled back too")
    check(transfer(60) and q("SELECT cents FROM acct ORDER BY id") == [(40,), (60,)], "both or neither")

    allowed = {"owner": "owner", "balance": "cents"}
    column = allowed.get("balance; DROP TABLE acct", "id")
    check(column == "id", "identifiers come from a list, never from input")
    print("All checks passed.")


if __name__ == "__main__":
    main()
