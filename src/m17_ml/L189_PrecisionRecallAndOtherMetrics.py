"""L189: precision and recall across thresholds on rare positives. Run: ./run.sh 189"""
import random


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    rng = random.Random(5)
    data = []
    for i in range(10_000):
        fraud = i % 100 == 0
        data.append((rng.gauss(2.5 if fraud else 0.0, 1.0), fraud))

    def measure(threshold):
        tp = sum(1 for s, y in data if y and s > threshold)
        fp = sum(1 for s, y in data if not y and s > threshold)
        fn = sum(1 for s, y in data if y and s <= threshold)
        precision = tp / (tp + fp) if tp + fp else 0.0
        return precision, tp / (tp + fn), tp, fp, fn

    always_no = sum(1 for _, y in data if not y) / len(data)
    check(always_no == 0.99, "saying 'no' every time is 99% accurate")
    check(measure(float("inf"))[1] == 0, "and finds no fraud at all")

    low, high = measure(1.0), measure(3.5)
    for t in (1.0, 2.0, 3.5):
        print("threshold %.1f precision %.2f recall %.2f" % ((t,) + measure(t)[:2]))
    check(high[0] > low[0] and high[1] < low[1], "raising the threshold trades recall for precision")

    def cost(t):
        _, _, _, fp, fn = measure(t)
        return 100 * fn + fp

    best = min([x / 10 for x in range(0, 50)], key=cost)
    check(best < 2.0, "when a miss costs 100 alarms, the best threshold is low: %.1f" % best)
    print("All checks passed.")


if __name__ == "__main__":
    main()
