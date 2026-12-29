"""L190: a tree grown by Gini impurity, and a bagged forest beating one deep tree. Run: ./run.sh 190"""
import random


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    rng = random.Random(6)

    def build(rows, depth):
        ones = sum(y for _, y in rows)
        if depth == 0 or ones in (0, len(rows)):
            return ones * 2 > len(rows)
        best = None
        for f in range(2):
            ordered = sorted(rows, key=lambda r: r[0][f])
            left = 0
            for i in range(1, len(ordered)):
                left += ordered[i - 1][1]
                a, b = ordered[i - 1][0][f], ordered[i][0][f]
                if a == b:
                    continue
                p, q = left / i, (ones - left) / (len(rows) - i)
                score = i * p * (1 - p) + (len(rows) - i) * q * (1 - q)
                if best is None or score < best[0]:
                    best = (score, f, (a + b) / 2)
        if best is None:
            return ones * 2 > len(rows)
        _, f, t = best
        return (f, t,
                build([r for r in rows if r[0][f] <= t], depth - 1),
                build([r for r in rows if r[0][f] > t], depth - 1))

    def predict(node, x):
        while isinstance(node, tuple):
            f, t, low, high = node
            node = low if x[f] <= t else high
        return node

    def accuracy(model, rows):
        return sum(model(x) == y for x, y in rows) / len(rows)

    xor = [((0, 0), 0), ((0, 1), 1), ((1, 0), 1), ((1, 1), 0)]
    stump, two = build(xor, 1), build(xor, 2)
    check(accuracy(lambda x: predict(stump, x), xor) <= 0.75, "one question cannot do XOR")
    check(accuracy(lambda x: predict(two, x), xor) == 1.0, "two levels can")

    def example():
        x = (rng.random(), rng.random())
        y = x[0] + x[1] > 1
        return x, int(y != (rng.random() < 0.2))

    train = [example() for _ in range(200)]
    test = [example() for _ in range(1000)]
    tree = build(train, 50)
    forest = [build([rng.choice(train) for _ in train], 50) for _ in range(25)]
    single = accuracy(lambda x: predict(tree, x), test)
    many = accuracy(lambda x: sum(predict(t, x) for t in forest) > 12, test)
    print("one tree %.3f, forest %.3f" % (single, many))
    check(accuracy(lambda x: predict(tree, x), train) == 1.0, "a deep tree memorises even the noise")
    check(many > single, "the vote of 25 trees generalises better")
    print("All checks passed.")


if __name__ == "__main__":
    main()
