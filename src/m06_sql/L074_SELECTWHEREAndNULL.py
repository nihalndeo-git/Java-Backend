"""L074: what NULL does to filters and aggregates. Run: ./run.sh 74"""
import sqlite3


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    db = sqlite3.connect(":memory:")
    db.execute("PRAGMA foreign_keys = ON")
    q = lambda sql, *args: db.execute(sql, args).fetchall()
    db.execute("CREATE TABLE person(id INTEGER PRIMARY KEY, name TEXT, city TEXT, score INTEGER)")
    db.executemany("INSERT INTO person VALUES (?,?,?,?)",
                   [(1, "asha", "Pune", 10), (2, "ben", "Delhi", None), (3, "chi", None, 20)])

    check(q("SELECT * FROM person WHERE city = NULL") == [], "= NULL matches nothing")
    check(len(q("SELECT * FROM person WHERE city IS NULL")) == 1, "IS NULL finds it")
    check(q("SELECT name FROM person WHERE city <> 'Pune'") == [("ben",)], "the unknown city is left out")
    check(q("SELECT COUNT(*), COUNT(score), AVG(score), SUM(score) / COUNT(*) FROM person") == [(3, 2, 15.0, 10)],
          "COUNT(col) and AVG skip nulls")
    check(q("SELECT SUM(score) FROM person WHERE id > 100") == [(None,)], "SUM of nothing is NULL")
    check(q("SELECT name FROM person WHERE id NOT IN (1, NULL)") == [], "NOT IN with a null returns nothing")

    evil = "x' OR '1'='1"
    check(len(q("SELECT * FROM person WHERE name = '" + evil + "'")) == 3, "concatenation: injection returns everyone")
    check(q("SELECT * FROM person WHERE name = ?", evil) == [], "a parameter is only ever a value")
    print("All checks passed.")


if __name__ == "__main__":
    main()
