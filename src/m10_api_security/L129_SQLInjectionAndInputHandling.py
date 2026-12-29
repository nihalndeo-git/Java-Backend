"""L129: SQL injection against a real SQLite table, and the parameterised fix. Run: ./run.sh 129"""
import os
import sqlite3


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    db = sqlite3.connect(":memory:")
    db.executescript("""
        CREATE TABLE users(name TEXT, pw TEXT, role TEXT);
        INSERT INTO users VALUES ('admin','s3cret','admin'), ('asha','pw1','user'), ('o''brien','pw2','user');
        CREATE TABLE cards(number TEXT);
        INSERT INTO cards VALUES ('4111-TEST');
    """)

    def unsafe(name, pw):
        return db.execute(f"SELECT name FROM users WHERE name = '{name}' AND pw = '{pw}'").fetchall()

    def safe(name, pw):
        return db.execute("SELECT name FROM users WHERE name = ? AND pw = ?", (name, pw)).fetchall()

    check(unsafe("admin' --", "wrong") == [("admin",)], "a comment removes the password check")
    check(len(unsafe("x", "' OR '1'='1")) == 3, "an always-true clause returns every user")
    stolen = unsafe("x' UNION SELECT number FROM cards --", "")
    check(stolen == [("4111-TEST",)], "UNION reads a different table")

    check(safe("admin' --", "wrong") == [], "as a parameter the same text is just a name")
    check(safe("x", "' OR '1'='1") == [], "and the clause is just a password")
    check(safe("o'brien", "pw2") == [("o'brien",)], "real apostrophes work")

    COLUMNS = {"name": "name", "role": "role"}

    def listing(sort):
        return db.execute(f"SELECT name FROM users ORDER BY {COLUMNS.get(sort, 'name')}").fetchall()

    check(listing("name; DROP TABLE users") == listing("name"), "an unknown sort key falls back to the default")

    root = os.path.realpath("/srv/uploads")

    def inside(filename):
        path = os.path.realpath(os.path.join(root, filename))
        return os.path.commonpath([root, path]) == root

    check(inside("cat.png"), "a normal file is allowed")
    check(not inside("../../etc/passwd"), "path traversal is refused")
    print("All checks passed.")


if __name__ == "__main__":
    main()
