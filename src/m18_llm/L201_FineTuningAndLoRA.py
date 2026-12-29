"""L201: a rank-1 LoRA update trained with the base matrix frozen. Run: ./run.sh 201"""
import random


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    d = 4
    rng = random.Random(0)
    base = [[rng.uniform(-1, 1) for _ in range(d)] for _ in range(d)]
    change_b, change_a = [0.5, -0.5, 1.0, 0.0], [1.0, 0.0, -1.0, 0.5]
    target = [[base[i][j] + change_b[i] * change_a[j] for j in range(d)] for i in range(d)]

    B = [rng.uniform(-0.1, 0.1) for _ in range(d)]
    A = [rng.uniform(-0.1, 0.1) for _ in range(d)]
    frozen = [row[:] for row in base]

    def error():
        return sum((base[i][j] + B[i] * A[j] - target[i][j]) ** 2 for i in range(d) for j in range(d))

    start = error()
    for _ in range(3000):
        diff = [[base[i][j] + B[i] * A[j] - target[i][j] for j in range(d)] for i in range(d)]
        grad_b = [sum(diff[i][j] * A[j] for j in range(d)) for i in range(d)]
        grad_a = [sum(diff[i][j] * B[i] for i in range(d)) for j in range(d)]
        B = [b - 0.05 * g for b, g in zip(B, grad_b)]
        A = [a - 0.05 * g for a, g in zip(A, grad_a)]

    print("error %.4f -> %.2e" % (start, error()))
    check(error() < 1e-6, "8 trainable numbers reproduce the change")
    check(base == frozen, "the base matrix never changed")
    check(2 * 4096 * 8 == 65_536 and 4096 ** 2 // 65_536 == 256, "d=4096, r=8 trains 256 times fewer weights")
    print("All checks passed.")


if __name__ == "__main__":
    main()
