"""L209: how a language model picks the next word. Run: ./run.sh 209

Standard library only. The "model" here is tiny and made up; the selection maths is the real thing.
"""
import math
import random
from collections import Counter, defaultdict

# Raw scores ("logits") a model might give for: "The build failed because the ..."
LOGITS = {"test": 4.0, "server": 3.0, "network": 2.0, "database": 1.0, "banana": -3.0}


def naive_softmax(logits):
    """The textbook formula. Breaks on large scores."""
    exps = {word: math.exp(score) for word, score in logits.items()}
    total = sum(exps.values())
    return {word: e / total for word, e in exps.items()}


def softmax(logits, temperature=1.0):
    """Stable: subtract the largest score first, which leaves the result unchanged."""
    if temperature <= 0:
        raise ValueError("temperature must be positive; use greedy() for 'temperature 0'")
    scaled = {word: score / temperature for word, score in logits.items()}
    top = max(scaled.values())
    exps = {word: math.exp(score - top) for word, score in scaled.items()}
    total = sum(exps.values())
    return {word: e / total for word, e in exps.items()}


def greedy(logits):
    return max(logits, key=logits.get)


def top_k(probs, k):
    """Keep the k most likely words and share the probability among them."""
    kept = dict(sorted(probs.items(), key=lambda item: -item[1])[:k])
    total = sum(kept.values())
    return {word: p / total for word, p in kept.items()}


def top_p(probs, p):
    """Keep the smallest set of top words whose probability reaches p (nucleus sampling)."""
    kept, running = {}, 0.0
    for word, prob in sorted(probs.items(), key=lambda item: -item[1]):
        kept[word] = prob
        running += prob
        if running >= p:
            break
    total = sum(kept.values())
    return {word: prob / total for word, prob in kept.items()}


def sample(probs, rng):
    """Spin a wheel whose slices are the probabilities."""
    spin, running = rng.random(), 0.0
    for word, prob in probs.items():
        running += prob
        if spin < running:
            return word
    return word  # rounding left a sliver at the very end


# --- A language model small enough to read: count which word follows which -------------------

CORPUS = """the test failed because the server was down .
the test failed because the network was slow .
the test passed because the server was up .
the build failed because the test was flaky ."""


def train_bigrams(text):
    table = defaultdict(Counter)
    words = text.split()
    for current, following in zip(words, words[1:]):
        table[current][following] += 1
    return table


def generate(table, start, rng, temperature, max_words=12):
    words = [start]
    while words[-1] != "." and len(words) < max_words:
        counts = table[words[-1]]
        logits = {word: math.log(count) for word, count in counts.items()}
        next_word = greedy(logits) if temperature == 0 else sample(softmax(logits, temperature), rng)
        words.append(next_word)
    return " ".join(words)


def show(title, probs):
    print(f"\n{title}")
    for word, p in sorted(probs.items(), key=lambda item: -item[1]):
        print(f"  {word:<9} {p:6.1%} {'#' * round(p * 40)}")


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok: " + claim)


def main():
    base = softmax(LOGITS)
    show("softmax, temperature 1.0", base)
    check(abs(sum(base.values()) - 1) < 1e-9, "probabilities add up to 1")

    print("\n-- Why the naive version is not enough --")
    try:
        naive_softmax({"a": 1000.0, "b": 999.0})
        overflowed = False
    except OverflowError:
        overflowed = True
    check(overflowed, "naive softmax overflows on large scores")
    big = softmax({"a": 1000.0, "b": 999.0})
    small = softmax({"a": 1.0, "b": 0.0})
    check(abs(big["a"] - small["a"]) < 1e-12, "stable softmax depends only on the differences")

    cold, hot = softmax(LOGITS, 0.5), softmax(LOGITS, 2.0)
    show("temperature 0.5 (sharper)", cold)
    show("temperature 2.0 (flatter)", hot)
    check(cold["test"] > base["test"] > hot["test"], "low temperature favours the leader")
    check(hot["banana"] > base["banana"] > cold["banana"], "high temperature revives nonsense")
    check(greedy(LOGITS) == max(hot, key=hot.get), "temperature never changes the ranking")

    show("temperature 2.0, then top-k 3", top_k(hot, 3))
    show("temperature 2.0, then top-p 0.9", top_p(hot, 0.9))
    check("banana" not in top_k(hot, 3), "top-k cuts the unlikely tail")
    check("banana" not in top_p(hot, 0.9), "top-p cuts it too")
    sure = softmax({"yes": 10.0, "no": 1.0, "maybe": 0.5})
    check(len(top_p(sure, 0.9)) == 1, "top-p keeps fewer words when the model is sure")
    check(len(top_k(sure, 3)) == 3, "top-k keeps 3 regardless")

    print("\n-- 10,000 spins --")
    rng = random.Random(0)
    seen = Counter(sample(base, rng) for _ in range(10_000))
    for word, count in seen.most_common():
        print(f"  {word:<9} {count / 10_000:6.1%}  (expected {base[word]:.1%})")
    check(all(abs(seen[w] / 10_000 - p) < 0.02 for w, p in base.items()), "frequencies match")

    print("\n-- A tiny model writes sentences --")
    table = train_bigrams(CORPUS)
    greedy_runs = {generate(table, "the", random.Random(i), 0) for i in range(5)}
    print("greedy:", greedy_runs)
    check(len(greedy_runs) == 1, "greedy gives the same text every time")
    sampled = [generate(table, "the", random.Random(i), 1.0) for i in range(8)]
    for sentence in sampled[:4]:
        print("sampled:", sentence)
    check(len(set(sampled)) > 1, "sampling gives different texts")
    print("All checks passed.")


if __name__ == "__main__":
    main()
