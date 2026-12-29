"""L214: an IVF index measured for recall against exact search. Run: ./run.sh 214"""
import random


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    rng = random.Random(0)

    def point():
        return [rng.uniform(0, 1) for _ in range(8)]

    def dist(a, b):
        return sum((x - y) ** 2 for x, y in zip(a, b))

    data = [point() for _ in range(4000)]
    centres = data[:30]
    for _ in range(4):
        groups = [[] for _ in centres]
        for p in data:
            groups[min(range(len(centres)), key=lambda i: dist(p, centres[i]))].append(p)
        centres = [[sum(col) / len(g) for col in zip(*g)] if g else c for g, c in zip(groups, centres)]

    def exact(q):
        return sorted(data, key=lambda p: dist(q, p))[:10]

    def ivf(q, nprobe):
        near = sorted(range(len(centres)), key=lambda i: dist(q, centres[i]))[:nprobe]
        candidates = [p for i in near for p in groups[i]]
        return sorted(candidates, key=lambda p: dist(q, p))[:10], len(candidates)

    queries = [point() for _ in range(30)]
    truth = [exact(q) for q in queries]

    def measure(nprobe):
        found = looked = 0
        for q, t in zip(queries, truth):
            result, n = ivf(q, nprobe)
            found += sum(p in t for p in result)
            looked += n
        return found / 300, looked / len(queries)

    for nprobe in (1, 5, 30):
        print("nprobe %2d: recall %.2f, compared %.0f vectors" % ((nprobe,) + measure(nprobe)))
    check(measure(1)[0] < measure(5)[0], "more probes, better recall")
    check(measure(5)[1] < 2000, "while still reading under half the data")
    check(measure(30)[0] == 1.0, "probing everything is exact again")
    print("All checks passed.")


if __name__ == "__main__":
    main()
