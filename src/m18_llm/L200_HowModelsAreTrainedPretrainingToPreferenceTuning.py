"""L200: learning scores from preference pairs, including a rater bias. Run: ./run.sh 200"""
import math


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def fit(pairs, names, steps=500, rate=0.1):
        score = {n: 0.0 for n in names}
        for _ in range(steps):
            for winner, loser in pairs:
                p = 1 / (1 + math.exp(score[loser] - score[winner]))
                score[winner] += rate * (1 - p)
                score[loser] -= rate * (1 - p)
        return score

    names = ["correct", "vague", "rude"]
    pairs = [("correct", "vague"), ("correct", "rude"), ("vague", "rude")] * 3 + [("vague", "correct")]
    score = fit(pairs, names, steps=200)
    check(score["correct"] > score["vague"] > score["rude"], "the ranking is recovered from pairs")

    def p(a, b):
        return 1 / (1 + math.exp(score[b] - score[a]))

    check(0.5 < p("correct", "vague") < 0.9, "a disagreeing rater leaves some doubt")

    flattered = fit([("confident and wrong", "unsure and right")] * 3 + [("unsure and right", "confident and wrong")],
                    ["confident and wrong", "unsure and right"], steps=200)
    check(flattered["confident and wrong"] > flattered["unsure and right"],
          "if raters usually prefer confidence, that is what gets rewarded")
    print("All checks passed.")


if __name__ == "__main__":
    main()
