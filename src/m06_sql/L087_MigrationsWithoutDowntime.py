"""L087: a rename done in safe steps, with old code still working. Run: ./run.sh 87"""
import sqlite3


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    db = sqlite3.connect(":memory:")
    q = lambda sql, *a: db.execute(sql, a).fetchall()
    plan = lambda sql: " | ".join(r[-1] for r in db.execute("EXPLAIN QUERY PLAN " + sql))

    db.execute("CREATE TABLE schema_version(v INTEGER PRIMARY KEY)")

    def migrate(version, sql):
        if not q("SELECT 1 FROM schema_version WHERE v = ?", version):
            db.executescript(sql)
            db.execute("INSERT INTO schema_version VALUES (?)", (version,))
            return True
        return False

    migrate(1, "CREATE TABLE user(id INTEGER PRIMARY KEY, name TEXT)")
    db.executemany("INSERT INTO user(name) VALUES (?)", [("u%d" % i,) for i in range(2500)])
    check(migrate(2, "ALTER TABLE user ADD COLUMN full_name TEXT"), "expand")
    check(not migrate(2, "ALTER TABLE user ADD COLUMN full_name TEXT"), "a migration runs only once")

    db.execute("INSERT INTO user(name) VALUES ('old code')")           # old version still writing
    check(q("SELECT COUNT(*) FROM user WHERE name='old code'") == [(1,)], "old code is not broken")

    batches = 0
    while True:
        cur = db.execute("""UPDATE user SET full_name = name WHERE id IN
                            (SELECT id FROM user WHERE full_name IS NULL LIMIT 1000)""")
        db.commit()
        if cur.rowcount == 0:
            break
        batches += 1
    check(batches == 3, "backfilled in small transactions")
    check(q("SELECT COUNT(*) FROM user WHERE full_name IS NOT name") == [(0,)], "safe to switch reads")
    print("All checks passed.")


if __name__ == "__main__":
    main()
