"""L191: a two-layer network learning XOR, which a single unit cannot. Run: ./run.sh 191"""
import math
import random


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    rng = random.Random(1)
    data = [((0, 0), 0), ((0, 1), 1), ((1, 0), 1), ((1, 1), 0)]
    H = 4

    def sigmoid(z):
        return 1 / (1 + math.exp(-z))

    def train(hidden):
        w1 = [[rng.uniform(-1, 1), rng.uniform(-1, 1)] for _ in range(hidden)]
        b1 = [rng.uniform(-1, 1) for _ in range(hidden)]
        w2 = [rng.uniform(-1, 1) for _ in range(hidden)]
        direct = [rng.uniform(-1, 1), rng.uniform(-1, 1)]
        b2 = 0.0

        def forward(x):
            h = [math.tanh(w[0] * x[0] + w[1] * x[1] + b) for w, b in zip(w1, b1)]
            z = b2 + (sum(w * v for w, v in zip(w2, h)) if hidden else direct[0] * x[0] + direct[1] * x[1])
            return h, sigmoid(z)

        for _ in range(3000):
            g2, gb1, gdirect, gb2 = [0.0] * hidden, [0.0] * hidden, [0.0, 0.0], 0.0
            g1 = [[0.0, 0.0] for _ in range(hidden)]
            for x, y in data:                 # collect gradients over the whole batch
                h, p = forward(x)
                d = p - y
                gb2 += d
                gdirect = [gdirect[0] + d * x[0], gdirect[1] + d * x[1]]
                for i in range(hidden):
                    dh = d * w2[i] * (1 - h[i] ** 2)
                    g2[i] += d * h[i]
                    g1[i][0] += dh * x[0]
                    g1[i][1] += dh * x[1]
                    gb1[i] += dh
            b2 -= 0.5 * gb2                   # then take one step
            direct[0] -= 0.5 * gdirect[0]
            direct[1] -= 0.5 * gdirect[1]
            for i in range(hidden):
                w2[i] -= 0.5 * g2[i]
                w1[i][0] -= 0.5 * g1[i][0]
                w1[i][1] -= 0.5 * g1[i][1]
                b1[i] -= 0.5 * gb1[i]
        return lambda x: forward(x)[1]

    single, network = train(0), train(H)
    line = sum((single(x) > 0.5) == bool(y) for x, y in data)
    right = sum((network(x) > 0.5) == bool(y) for x, y in data)
    print("single unit %d/4, network %d/4" % (line, right))
    check(line <= 3, "one linear unit cannot solve XOR")
    check(right == 4, "one hidden layer can")
    check(all(abs(network(x) - y) < 0.1 for x, y in data), "and it is confident")
    print("All checks passed.")


if __name__ == "__main__":
    main()
