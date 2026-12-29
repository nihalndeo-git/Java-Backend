"""L195: byte pair encoding trained and applied from scratch. Run: ./run.sh 195"""
import collections


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def merge(tokens, pair):
        out, i = [], 0
        while i < len(tokens):
            if tuple(tokens[i:i + 2]) == pair:
                out.append(tokens[i] + tokens[i + 1])
                i += 2
            else:
                out.append(tokens[i])
                i += 1
        return out

    def train(words, count):
        corpus = [list(w) for w in words]
        merges = []
        for _ in range(count):
            pairs = collections.Counter(p for w in corpus for p in zip(w, w[1:]))
            if not pairs:
                break
            best = max(pairs, key=lambda p: (pairs[p], p))
            merges.append(best)
            corpus = [merge(w, best) for w in corpus]
        return merges

    def encode(word, merges):
        tokens = list(word)
        for pair in merges:
            tokens = merge(tokens, pair)
        return tokens

    words = "low lower lowest low low newer newest wider".split() * 5
    merges = train(words, 8)
    for w in ("low", "newest", "slowest", "zzz"):
        print(w, "->", encode(w, merges))

    check(encode("low", merges) == ["low"], "a common word became one token")
    check(1 < len(encode("slowest", merges)) < 7, "an unseen word splits into known pieces")
    check("".join(encode("slowest", merges)) == "slowest", "joining the tokens gives the text back")
    check(encode("zzz", merges) == ["z", "z", "z"], "unfamiliar text costs one token per character")
    check(sum(len(encode(w, merges)) for w in words) < sum(map(len, words)) / 2, "merges halve the sequence length")
    print("All checks passed.")


if __name__ == "__main__":
    main()
