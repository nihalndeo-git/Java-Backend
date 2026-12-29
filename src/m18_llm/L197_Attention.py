"""L197: scaled dot-product attention with a causal mask, by hand. Run: ./run.sh 197"""
import math


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def softmax(row):
        top = max(row)
        exps = [math.exp(x - top) for x in row]
        return [e / sum(exps) for e in exps]

    def attention(Q, K, V, causal):
        d = len(K[0])
        weights, out = [], []
        for i, q in enumerate(Q):
            scores = [sum(a * b for a, b in zip(q, k)) / math.sqrt(d) for k in K]
            if causal:
                scores = [s if j <= i else -math.inf for j, s in enumerate(scores)]
            w = softmax(scores)
            weights.append(w)
            out.append([sum(w[j] * V[j][c] for j in range(len(V))) for c in range(len(V[0]))])
        return weights, out

    K = [[4.0, 0.0], [0.0, 4.0], [4.0, 4.0]]
    V = [[1.0, 0.0], [0.0, 1.0], [0.5, 0.5]]
    Q = [[4.0, 0.0], [0.0, 4.0], [4.0, 0.0]]

    weights, out = attention(Q, K, V, causal=False)
    check(all(math.isclose(sum(w), 1.0) for w in weights), "each row of weights sums to 1")
    check(weights[1][1] > weights[1][0] * 100, "a query picks the key pointing its way")
    masked, _ = attention(Q, K, V, causal=True)
    check(masked[0] == [1.0, 0.0, 0.0], "the first token can only see itself")
    check(all(masked[i][j] == 0 for i in range(3) for j in range(i + 1, 3)), "nothing looks ahead")

    big = [40.0, 0.0]
    scaled = [x / math.sqrt(100) for x in big]
    check(softmax(big)[0] > 0.999999 and softmax(scaled)[0] < 0.99, "scaling keeps softmax from saturating")
    check((2000 ** 2) / (1000 ** 2) == 4, "twice the length, four times the pairs")
    print("All checks passed.")


if __name__ == "__main__":
    main()
