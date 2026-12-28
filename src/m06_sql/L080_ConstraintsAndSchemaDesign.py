"""L080: CHECK, upsert, partial unique index and money. Run: ./run.sh 80"""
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
    CREATE TABLE sub(id INTEGER PRIMARY KEY, user TEXT NOT NULL,
        status TEXT NOT NULL CHECK (status IN ('active','cancelled')),
        cents INTEGER NOT NULL CHECK (cents >= 0));
    CREATE UNIQUE INDEX one_active ON sub(user) WHERE status = 'active';
    CREATE TABLE hits(page TEXT PRIMARY KEY, n INTEGER NOT NULL);
    """)

    def rejected(sql):
        try:
            db.execute(sql)
        except sqlite3.IntegrityError as e:
            print("  refused:", e)
            return True
        return False

    db.execute("INSERT INTO sub VALUES (1,'asha','active',500)")
    check(rejected("INSERT INTO sub VALUES (2,'asha','active',500)"), "a second active plan is refused")
    db.execute("INSERT INTO sub VALUES (3,'asha','cancelled',500)")
    check(rejected("INSERT INTO sub VALUES (4,'ben','paused',1)"), "unknown state")
    check(rejected("INSERT INTO sub VALUES (5,'ben','active',-1)"), "negative amount")
    for _ in range(3):
        db.execute("INSERT INTO hits VALUES ('home', 1) ON CONFLICT(page) DO UPDATE SET n = n + 1")
    check(q("SELECT n FROM hits") == [(3,)], "upsert: one statement, no race between check and insert")
    check(sum([0.1] * 10) != 1.0 and sum([10] * 10) == 100, "floats drift, integer cents do not")
    print("All checks passed.")


if __name__ == "__main__":
    main()
