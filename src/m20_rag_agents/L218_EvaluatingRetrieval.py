"""L218: recall, precision and MRR, and a regression hidden by the average. Run: ./run.sh 218"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def recall(found, needed, k):
        return len(set(found[:k]) & needed) / len(needed)

    def precision(found, needed, k):
        return len(set(found[:k]) & needed) / k

    def reciprocal_rank(found, needed):
        return next((1 / i for i, d in enumerate(found, 1) if d in needed), 0.0)

    found, needed = ["x", "b", "y", "a"], {"a", "b"}
    check(recall(found, needed, 2) == 0.5 and recall(found, needed, 4) == 1.0, "recall grows with k")
    check(precision(found, needed, 4) == 0.5, "half of what was returned is useful")
    check(reciprocal_rank(found, needed) == 0.5, "the first good result is second")

    before = {"refunds": 1.0, "delivery": 0.5, "billing": 0.5, "login": 0.5}
    after = {"refunds": 0.0, "delivery": 1.0, "billing": 1.0, "login": 1.0}
    mean = lambda scores: sum(scores.values()) / len(scores)
    check(mean(after) > mean(before), "the average improved")
    worse = [q for q in before if after[q] < before[q]]
    check(worse == ["refunds"], "while one question broke completely")
    print("All checks passed.")


if __name__ == "__main__":
    main()
