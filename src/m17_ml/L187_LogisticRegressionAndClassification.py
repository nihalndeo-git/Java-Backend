"""L187: logistic regression trained from scratch, with softmax. Run: ./run.sh 187"""
import math
import random


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    rng = random.Random(3)

    def sigmoid(z):
        return 1 / (1 + math.exp(-z))

    hours = [rng.uniform(0, 10) for _ in range(500)]
    data = [((h - 5) / 5, int(rng.random() < sigmoid(1.5 * (h - 5)))) for h in hours]

    def log_loss(w, b):
        total = 0.0
        for x, y in data:
            p = min(max(sigmoid(w * x + b), 1e-12), 1 - 1e-12)
            total -= y * math.log(p) + (1 - y) * math.log(1 - p)
        return total / len(data)

    w = b = 0.0
    for _ in range(1000):
        gw = gb = 0.0
        for x, y in data:
            error = sigmoid(w * x + b) - y
            gw += error * x
            gb += error
        w -= 0.5 * gw / len(data) * 4
        b -= 0.5 * gb / len(data) * 4

    accuracy = sum((sigmoid(w * x + b) > 0.5) == bool(y) for x, y in data) / len(data)
    print("w=%.2f b=%.2f accuracy=%.3f" % (w, b, accuracy))
    check(log_loss(w, b) < log_loss(0, 0) / 2, "training more than halves the loss")
    check(accuracy > 0.85, "most outcomes are predicted")
    check(sigmoid(w * -0.8 + b) < 0.1 < 0.9 < sigmoid(w * 0.8 + b), "1 hour: unlikely; 9 hours: likely")
    check(-math.log(0.01) > 4 * -math.log(0.4), "a confident mistake costs far more")

    logits = [2.0, 1.0, 0.1]
    exps = [math.exp(z) for z in logits]
    probs = [e / sum(exps) for e in exps]
    check(math.isclose(sum(probs), 1.0) and probs[0] > probs[1] > probs[2], "softmax keeps the order and sums to 1")
    print("All checks passed.")


if __name__ == "__main__":
    main()
