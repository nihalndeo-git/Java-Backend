"""L181: group-by and left join written out, including the duplicate-key trap. Run: ./run.sh 181"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    orders = [{"user": "a", "amount": 30}, {"user": "b", "amount": 5},
              {"user": "a", "amount": 12}, {"user": "c", "amount": None}]

    def group_sum(rows, key, value):
        out = {}
        for row in rows:
            out[row[key]] = out.get(row[key], 0) + (row[value] or 0)
        return out

    def left_join(left, right, key):
        index = {}
        for r in right:
            index.setdefault(r[key], []).append(r)
        return [dict(l, **r) for l in left for r in index.get(l[key], [{}])]

    check(sum(r["amount"] is None for r in orders) == 1, "one value is missing: find out before summing")
    check(group_sum(orders, "user", "amount") == {"a": 42, "b": 5, "c": 0}, "group and sum; the gap became 0")

    users = [{"user": "a", "city": "Pune"}, {"user": "b", "city": "Delhi"}]
    joined = left_join(orders, users, "user")
    check(len(joined) == 4, "a left join keeps every order")
    check("city" not in joined[3], "the unknown user has no city")

    dirty = users + [{"user": "a", "city": "Pune"}]
    inflated = left_join(orders, dirty, "user")
    check(len(inflated) == 6, "a duplicate key silently multiplies rows")
    check(sum(r["amount"] or 0 for r in inflated) == 89, "and the total is now wrong: 89 instead of 47")
    print("All checks passed.")


if __name__ == "__main__":
    main()
