"""L183: a learned threshold against a baseline and a memoriser. Run: ./run.sh 183"""
import random


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    rng = random.Random(0)

    def example():
        x = rng.uniform(0, 10)
        label = x > 6
        if rng.random() < 0.1:
            label = not label
        return x, label

    train = [example() for _ in range(200)]
    test = [example() for _ in range(2000)]

    def accuracy(model, data):
        return sum(model(x) == y for x, y in data) / len(data)

    majority = sum(y for _, y in train) > len(train) / 2
    baseline = lambda x: majority
    threshold = max((x for x, _ in train), key=lambda t: accuracy(lambda x: x > t, train))
    learned = lambda x: x > threshold
    memory = dict(train)
    memoriser = lambda x: memory.get(x, majority)

    print("threshold %.2f  baseline %.2f  learned %.2f  memoriser %.2f"
          % (threshold, accuracy(baseline, test), accuracy(learned, test), accuracy(memoriser, test)))
    check(5.5 < threshold < 6.5, "the rule x > 6 was recovered from examples")
    check(accuracy(memoriser, train) == 1.0, "the memoriser is perfect on training data")
    check(accuracy(memoriser, test) == accuracy(baseline, test), "and no better than the baseline on new data")
    check(accuracy(learned, test) > accuracy(baseline, test) + 0.2, "the learned rule generalises")
    check(accuracy(learned, test) <= 0.93, "noise puts a ceiling on any model")
    print("All checks passed.")


if __name__ == "__main__":
    main()
