"""L176: comprehensions, Counter, heaps and why sets matter. Run: ./run.sh 176"""
import heapq
import time


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    from collections import Counter, defaultdict

    orders = [("asha", 30), ("ben", 5), ("asha", 12), ("mia", 50)]
    totals = defaultdict(int)
    for name, amount in orders:
        totals[name] += amount
    check(dict(totals) == {"asha": 42, "ben": 5, "mia": 50}, "grouped and summed")
    check([n for n, t in sorted(totals.items(), key=lambda kv: -kv[1])][:2] == ["mia", "asha"], "top two")
    check(heapq.nlargest(2, totals, key=totals.get) == ["mia", "asha"], "the same with a heap")
    check(Counter("abracadabra").most_common(1) == [("a", 5)], "Counter counts")

    data = list(range(20_000))
    as_set = set(data)
    start = time.perf_counter()
    sum(1 for i in range(0, 20_000, 10) if i in data)
    list_time = time.perf_counter() - start
    start = time.perf_counter()
    sum(1 for i in range(0, 20_000, 10) if i in as_set)
    set_time = time.perf_counter() - start
    check(list_time > set_time * 10, "a set lookup is far faster than scanning a list")

    values = [2, 2, 3, 2]
    for v in values:
        if v == 2:
            values.remove(v)
    check(2 in values, "removing while iterating skips elements")
    print("All checks passed.")


if __name__ == "__main__":
    main()
