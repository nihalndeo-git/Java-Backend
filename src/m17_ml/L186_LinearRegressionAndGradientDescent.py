"""L186: gradient descent matching the exact solution, and diverging when pushed. Run: ./run.sh 186"""
import random


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    rng = random.Random(2)
    xs = [i / 100 for i in range(100)]
    ys = [3 * x + 2 + rng.gauss(0, 0.1) for x in xs]
    n = len(xs)

    def loss(w, b):
        return sum((w * x + b - y) ** 2 for x, y in zip(xs, ys)) / n

    def train(rate, steps):
        w = b = 0.0
        for _ in range(steps):
            errors = [w * x + b - y for x, y in zip(xs, ys)]
            w -= rate * 2 * sum(e * x for e, x in zip(errors, xs)) / n
            b -= rate * 2 * sum(errors) / n
        return w, b

    mx, my = sum(xs) / n, sum(ys) / n
    exact_w = sum((x - mx) * (y - my) for x, y in zip(xs, ys)) / sum((x - mx) ** 2 for x in xs)
    exact_b = my - exact_w * mx

    w, b = train(0.5, 2000)
    print("learned w=%.3f b=%.3f, exact w=%.3f b=%.3f" % (w, b, exact_w, exact_b))
    check(abs(w - exact_w) < 0.01 and abs(b - exact_b) < 0.01, "descent finds the least squares line")
    check(abs(w - 3) < 0.2 and abs(b - 2) < 0.2, "close to the true 3x + 2")
    check(loss(*train(0.01, 100)) > loss(*train(0.5, 100)), "a tiny rate is much slower")
    check(loss(*train(1.0, 100)) > loss(0, 0) * 1000, "a rate too large diverges")
    print("All checks passed.")


if __name__ == "__main__":
    main()
