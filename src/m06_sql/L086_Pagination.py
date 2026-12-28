"""L086: offset drift against keyset paging. Run: ./run.sh 86"""
import sqlite3


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    db = sqlite3.connect(":memory:")
    q = lambda sql, *a: db.execute(sql, a).fetchall()
    plan = lambda sql: " | ".join(r[-1] for r in db.execute("EXPLAIN QUERY PLAN " + sql))

    db.execute("CREATE TABLE post(id INTEGER PRIMARY KEY, created INT)")
    db.executemany("INSERT INTO post VALUES (?,?)", [(i, i // 3) for i in range(1, 31)])  # ties in `created`
    order = " ORDER BY created DESC, id DESC LIMIT 10"
    first = [r[0] for r in q("SELECT id FROM post" + order)]
    db.execute("INSERT INTO post VALUES (31, 100)")  # a new post arrives
    second = [r[0] for r in q("SELECT id FROM post" + order + " OFFSET 10")]
    check(first[-1] in second, "offset: an item is shown twice")

    last_id = first[-1]
    last_created = q("SELECT created FROM post WHERE id = ?", last_id)[0][0]
    keyset = [r[0] for r in q("SELECT id FROM post WHERE (created, id) < (?, ?)" + order, last_created, last_id)]
    check(not set(first) & set(keyset) and keyset[0] == last_id - 1, "keyset continues exactly")
    loose = [r[0] for r in q("SELECT id FROM post WHERE created < ?" + order, last_created)]
    check(len(set(range(1, last_id)) - set(loose)) > 0, "without the tie-breaker rows are skipped")
    check(len(q("SELECT id FROM post ORDER BY id LIMIT 11")) == 11, "asking for 11 tells you there is a next page")
    print("All checks passed.")


if __name__ == "__main__":
    main()
