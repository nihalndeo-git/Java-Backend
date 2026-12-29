"""L188: under and overfitting with nearest neighbours, choosing k on validation data. Run: ./run.sh 188"""
import heapq
import random


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    rng = random.Random(4)

    def example():
        x = rng.random()
        y = x > 0.5
        if rng.random() < 0.2:
            y = not y
        return x, y

    train = [example() for _ in range(300)]
    valid = [example() for _ in range(600)]
    test = [example() for _ in range(2000)]

    def predict(x, k):
        near = heapq.nsmallest(k, train, key=lambda p: abs(p[0] - x))
        return sum(y for _, y in near) * 2 > k

    def accuracy(data, k):
        return sum(predict(x, k) == y for x, y in data) / len(data)

    for k in (1, 25, 299):
        print("k=%3d train %.3f validation %.3f" % (k, accuracy(train, k), accuracy(valid, k)))

    best = max((1, 5, 25, 75, 299), key=lambda k: accuracy(valid, k))
    check(accuracy(train, 1) == 1.0, "k=1 memorises the training set")
    check(accuracy(valid, 1) < accuracy(valid, best), "and does worse on new data: overfitting")
    check(accuracy(valid, 299) < accuracy(valid, best), "using every neighbour underfits")
    check(1 < best < 299, "validation picks a middle value: %d" % best)
    check(0.72 < accuracy(test, best) < 0.84, "the test score, read once, is near the 80% ceiling")
    print("All checks passed.")


if __name__ == "__main__":
    main()
