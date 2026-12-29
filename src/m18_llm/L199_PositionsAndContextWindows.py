"""L199: order blindness, position vectors and trimming a conversation to a budget. Run: ./run.sh 199"""
import math


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def pool(tokens, vectors, positions):
        total = [0.0, 0.0]
        for i, t in enumerate(tokens):
            for c in range(2):
                total[c] += vectors[t][c] * (1 + (positions(i)[c] if positions else 0))
        return [round(v, 6) for v in total]

    vectors = {"dog": [1.0, 0.0], "bites": [0.0, 1.0], "man": [0.5, 0.5]}
    wave = lambda i: [math.sin(i), math.cos(i)]
    a, b = ["dog", "bites", "man"], ["man", "bites", "dog"]
    check(pool(a, vectors, None) == pool(b, vectors, None), "without positions both sentences are identical")
    check(pool(a, vectors, wave) != pool(b, vectors, wave), "with positions they differ")

    def trim(system, history, budget, reserve, size=lambda s: len(s.split())):
        room = budget - reserve - size(system)
        kept = []
        for message in reversed(history):
            if size(message) > room:
                break
            room -= size(message)
            kept.append(message)
        return [system] + kept[::-1]

    history = ["first question about billing", "a long answer " * 10, "second question", "short reply", "latest question"]
    sent = trim("You are a support bot", history, budget=30, reserve=10)
    check(sent[0] == "You are a support bot", "the instructions always stay")
    check(sent[-1] == "latest question" and "first question about billing" not in sent, "the newest turns win")
    check(sum(len(m.split()) for m in sent) <= 20, "room is left for the answer")
    print("All checks passed.")


if __name__ == "__main__":
    main()
