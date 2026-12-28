"""L077: correlated subqueries and a recursive tree query. Run: ./run.sh 77"""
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
    CREATE TABLE emp(id INTEGER PRIMARY KEY, name TEXT, dept TEXT, salary INTEGER, manager_id INTEGER);
    INSERT INTO emp VALUES (1,'root','eng',300,NULL), (2,'lead','eng',200,1), (3,'dev','eng',100,2),
                           (4,'ops','ops',150,1), (5,'sre','ops',90,4);
    """)
    corr = q("""SELECT name FROM emp e WHERE salary >
                (SELECT AVG(salary) FROM emp WHERE dept = e.dept) ORDER BY name""")
    check(corr == [("ops",), ("root",)], "above their own department's average")
    cte = q("""WITH avg_by AS (SELECT dept, AVG(salary) a FROM emp GROUP BY dept)
               SELECT name FROM emp JOIN avg_by USING (dept) WHERE salary > a ORDER BY name""")
    check(cte == corr, "the same as a CTE and a join")
    tree = q("""WITH RECURSIVE below(id, name, depth) AS (
                    SELECT id, name, 0 FROM emp WHERE id = 2
                    UNION ALL
                    SELECT e.id, e.name, b.depth + 1 FROM emp e JOIN below b ON e.manager_id = b.id)
                SELECT name, depth FROM below""")
    check(tree == [("lead", 0), ("dev", 1)], "everyone under the lead")
    db.execute("UPDATE emp SET manager_id = 3 WHERE id = 2")   # a cycle: lead <-> dev
    bounded = q("""WITH RECURSIVE up(id, depth) AS (
                       SELECT 3, 0 UNION ALL
                       SELECT e.manager_id, u.depth + 1 FROM emp e JOIN up u ON e.id = u.id WHERE u.depth < 10)
                   SELECT COUNT(*) FROM up""")
    check(bounded == [(11,)], "only the depth limit stops a cycle")
    print("All checks passed.")


if __name__ == "__main__":
    main()
