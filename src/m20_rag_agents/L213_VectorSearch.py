"""L213: exact nearest-neighbour search, and why filtering must come first. Run: ./run.sh 213"""
import math


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    docs = [("refund policy", [0.9, 0.1, 0.0], "public"), ("delivery times", [0.1, 0.9, 0.0], "public"),
            ("salary bands", [0.85, 0.15, 0.0], "hr"), ("password reset", [0.0, 0.1, 0.9], "public")]

    def cosine(a, b):
        return sum(x * y for x, y in zip(a, b)) / math.sqrt(sum(x * x for x in a) * sum(y * y for y in b))

    def search(query, k, rows):
        return [name for name, vector, _ in sorted(rows, key=lambda r: -cosine(query, r[1]))[:k]]

    money_back = [0.95, 0.05, 0.0]
    check(search(money_back, 1, docs) == ["refund policy"], "found by meaning, with no shared word")
    check("salary bands" in search(money_back, 2, docs), "unfiltered search returns a private page")

    visible = [d for d in docs if d[2] == "public"]
    check(search(money_back, 2, visible) == ["refund policy", "delivery times"], "filtering first: two safe results")
    after = [n for n in search(money_back, 2, docs) if n in [d[0] for d in visible]]
    check(len(after) == 1, "filtering afterwards: one result where two were asked for")

    def unit(v):
        n = math.sqrt(sum(x * x for x in v))
        return [x / n for x in v]

    u = [(name, unit(vector), who) for name, vector, who in docs]
    by_dot = sorted(u, key=lambda r: -sum(x * y for x, y in zip(unit(money_back), r[1])))
    check([r[0] for r in by_dot] == search(money_back, 4, docs), "on unit vectors dot and cosine rank alike")
    print("All checks passed.")


if __name__ == "__main__":
    main()
