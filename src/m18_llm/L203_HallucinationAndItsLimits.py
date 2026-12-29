"""L203: a fluent model inventing a false sentence, and simple checks that catch it. Run: ./run.sh 203"""
import collections


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    corpus = ["paris is the capital of france .", "rome is the capital of italy .",
              "delhi is the capital of india ."]
    follows = collections.defaultdict(collections.Counter)
    for line in corpus:
        words = line.split()
        for a, b in zip(words, words[1:]):
            follows[a][b] += 1

    def probability(sentence):
        words, p = sentence.split(), 1.0
        for a, b in zip(words, words[1:]):
            p *= follows[a][b] / sum(follows[a].values())
        return p

    false = "paris is the capital of india ."
    check(false not in corpus, "this sentence was never seen")
    check(probability(false) == probability(corpus[0]), "yet it is exactly as likely as the true one")

    facts = {"france": "paris", "italy": "rome", "india": "delhi"}

    def grounded(country):
        if country not in facts:
            return "I don't know"
        return facts[country] + " is the capital of " + country

    check(grounded("india") == "delhi is the capital of india", "answering from a source")
    check(grounded("atlantis") == "I don't know", "declining when there is none")

    sources = {"doc-1", "doc-2"}
    cited = ["doc-2", "doc-9"]
    check([c for c in cited if c not in sources] == ["doc-9"], "an invented citation is caught by looking it up")
    print("All checks passed.")


if __name__ == "__main__":
    main()
