"""L078: ranking, running totals and frames. Run: ./run.sh 78"""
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
    CREATE TABLE emp(name TEXT, dept TEXT, salary INTEGER);
    INSERT INTO emp VALUES ('a','eng',300), ('b','eng',200), ('c','eng',200), ('d','eng',100), ('e','ops',150);
    """)
    rows = q("""SELECT salary, ROW_NUMBER() OVER w, RANK() OVER w, DENSE_RANK() OVER w FROM emp
                WHERE dept = 'eng' WINDOW w AS (ORDER BY salary DESC) ORDER BY salary DESC""")
    check([r[2] for r in rows] == [1, 2, 2, 4], "RANK leaves a gap")
    check([r[3] for r in rows] == [1, 2, 2, 3], "DENSE_RANK does not")
    check(sorted(r[1] for r in rows) == [1, 2, 3, 4], "ROW_NUMBER is always distinct")
    top = q("""SELECT dept, COUNT(*) FROM (SELECT dept, DENSE_RANK() OVER
                  (PARTITION BY dept ORDER BY salary DESC) r FROM emp) WHERE r <= 2 GROUP BY dept ORDER BY dept""")
    check(top == [("eng", 3), ("ops", 1)], "top two salary levels per department")
    default = q("SELECT SUM(salary) OVER (ORDER BY salary DESC) FROM emp WHERE dept='eng'")
    exact = q("SELECT SUM(salary) OVER (ORDER BY salary DESC ROWS UNBOUNDED PRECEDING) FROM emp WHERE dept='eng'")
    check([r[0] for r in default] == [300, 700, 700, 800], "default frame: ties are added together")
    check([r[0] for r in exact] == [300, 500, 700, 800], "ROWS adds one at a time")
    print("All checks passed.")


if __name__ == "__main__":
    main()
