"""L193: word vectors from neighbour counts, compared by cosine. Run: ./run.sh 193"""
import math


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    corpus = ["cat drinks milk", "dog drinks water", "cat chases ball", "dog chases ball",
              "feed the cat", "feed the dog", "car needs fuel", "truck needs fuel",
              "drive car on road", "drive truck on road"]
    vectors = {}
    for sentence in corpus:
        words = [w for w in sentence.split() if w not in ("the", "on")]
        for w in words:
            row = vectors.setdefault(w, {})
            for other in words:
                if other != w:
                    row[other] = row.get(other, 0) + 1

    def cosine(a, b):
        dot = sum(a[k] * b.get(k, 0) for k in a)
        return dot / math.sqrt(sum(v * v for v in a.values()) * sum(v * v for v in b.values()))

    def nearest(word):
        return max((w for w in vectors if w != word), key=lambda w: cosine(vectors[word], vectors[w]))

    check(cosine(vectors["cat"], vectors["dog"]) > 0.6, "cat and dog keep similar company")
    check(cosine(vectors["cat"], vectors["car"]) == 0, "cat and car share none")
    check(nearest("car") == "truck" and nearest("truck") == "car", "car and truck are each other's nearest")
    check("dog" not in vectors["cat"], "cat and dog never appear together, yet they are close")
    print("All checks passed.")


if __name__ == "__main__":
    main()
