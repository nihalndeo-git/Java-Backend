"""L198: layer norm, residual connections and parameter counting. Run: ./run.sh 198"""
import math


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def layer_norm(x):
        mean = sum(x) / len(x)
        std = math.sqrt(sum((v - mean) ** 2 for v in x) / len(x)) or 1.0
        return [(v - mean) / std for v in x]

    def weak_layer(x):
        return [0.1 * v for v in x]

    def stack(x, depth, residual):
        for _ in range(depth):
            y = weak_layer(x)
            x = [a + b for a, b in zip(x, y)] if residual else y
        return x

    out = layer_norm([10.0, 20.0, 30.0])
    check(abs(sum(out)) < 1e-9 and abs(sum(v * v for v in out) / 3 - 1) < 1e-9, "normalised: mean 0, variance 1")

    plain = stack([1.0], 20, residual=False)[0]
    kept = stack([1.0], 20, residual=True)[0]
    check(plain < 1e-19, "without a shortcut the signal vanishes through 20 layers")
    check(kept > 1, "with it, the input still gets through")

    def block_parameters(d):
        attention = 4 * d * d              # query, key, value, output
        mlp = d * 4 * d + 4 * d * d        # up to 4d and back
        return attention + mlp

    check(block_parameters(768) == 12 * 768 ** 2, "about 12 d squared per block")
    check(block_parameters(1536) == 4 * block_parameters(768), "double the width, four times the weights")
    print("12 blocks of width 768: %.1f million weights" % (12 * block_parameters(768) / 1e6))
    print("All checks passed.")


if __name__ == "__main__":
    main()
