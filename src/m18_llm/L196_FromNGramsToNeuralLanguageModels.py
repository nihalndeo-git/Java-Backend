"""L196: a bigram model with smoothing and perplexity. Run: ./run.sh 196"""
import collections
import math


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    train = "the cat sat on the mat . the dog sat on the rug . the cat ran .".split()
    pairs = collections.Counter(zip(train, train[1:]))
    starts = collections.Counter(train[:-1])
    vocab = sorted(set(train))

    def prob(prev, word, k):
        return (pairs[(prev, word)] + k) / (starts[prev] + k * len(vocab))

    def perplexity(text, k):
        words = text.split()
        total = 0.0
        for a, b in zip(words, words[1:]):
            p = prob(a, b, k)
            if p == 0:
                return float("inf")
            total += math.log(p)
        return math.exp(-total / (len(words) - 1))

    check(max(vocab, key=lambda w: prob("sat", w, 0)) == "on", "after 'sat' it predicts 'on'")
    check(math.isclose(sum(prob("the", w, 1) for w in vocab), 1.0), "probabilities sum to 1")
    check(perplexity("the dog ran .", 0) == float("inf"), "one unseen pair and it says impossible")
    check(perplexity("the dog ran .", 0.1) < float("inf"), "smoothing fixes that")
    check(perplexity("the cat sat on the mat .", 0.1) < perplexity("mat the on sat cat the .", 0.1),
          "sensible order is less surprising than scrambled")
    print("All checks passed.")


if __name__ == "__main__":
    main()
