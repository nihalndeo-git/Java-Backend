"""L217: BM25 written out and combined with a vector ranking by rank fusion. Run: ./run.sh 217"""
import math


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    docs = {"a": "payment failed with error ERR-4012 at checkout",
            "b": "why a card transaction can be declined by the bank",
            "c": "checkout page layout and colours",
            "d": "error codes overview for the delivery system"}
    tokens = {k: v.lower().split() for k, v in docs.items()}
    average = sum(map(len, tokens.values())) / len(tokens)

    def bm25(query, k1=1.2, b=0.75):
        scores = {}
        for doc, words in tokens.items():
            total = 0.0
            for term in query.lower().split():
                n = sum(term in w for w in tokens.values())
                tf = words.count(term)
                idf = math.log(1 + (len(tokens) - n + 0.5) / (n + 0.5))
                total += idf * tf * (k1 + 1) / (tf + k1 * (1 - b + b * len(words) / average))
            scores[doc] = total
        return sorted((d for d in scores if scores[d] > 0), key=lambda d: -scores[d])

    def fuse(*rankings, k=60):
        total = {}
        for ranking in rankings:
            for position, doc in enumerate(ranking, 1):
                total[doc] = total.get(doc, 0) + 1 / (k + position)
        return sorted(total, key=lambda d: -total[d])

    keyword = bm25("err-4012 payment")
    vector = ["b", "a", "d", "c"]  # what an embedding model might return: meaning, not the code
    check(keyword[0] == "a", "the exact code is found by keywords")
    check(vector[0] == "b", "the vector ranking prefers a related page")
    check(fuse(keyword, vector)[0] == "a", "fusion puts the page both like at the top")
    check(set(fuse(keyword, vector)) == set(docs), "and keeps what only one found")
    check(bm25("zebra") == [], "no shared word, no keyword result")
    print("All checks passed.")


if __name__ == "__main__":
    main()
