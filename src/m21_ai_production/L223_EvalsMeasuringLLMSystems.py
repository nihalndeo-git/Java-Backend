"""L223: a small eval harness, grader bugs and the noise in small samples. Run: ./run.sh 223"""
import random
import re


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    rng = random.Random(0)
    cases = [("2+2", "4"), ("capital of France", "paris"), ("3*3", "9")]

    def model(question, accuracy):
        right = dict(cases)[question]
        return "The answer is %s." % right.title() if rng.random() < accuracy else "I am not sure."

    def strict(reply, expected):
        return reply == expected

    def lenient(reply, expected):
        return re.search(r"\b%s\b" % re.escape(expected), reply.lower()) is not None

    def evaluate(grader, accuracy, runs):
        results = [grader(model(q, accuracy), e) for q, e in cases for _ in range(runs)]
        return sum(results) / len(results)

    check(evaluate(strict, 1.0, 5) == 0.0, "a grader bug scores a perfect model at zero")
    check(evaluate(lenient, 1.0, 5) == 1.0, "a checked grader scores it correctly")
    check(not lenient("The answer is 14.", "4"), "and does not accept 14 for 4")

    small = [evaluate(lenient, 0.8, 3) for _ in range(20)]
    large = [evaluate(lenient, 0.8, 300) for _ in range(20)]
    check(max(small) - min(small) > 0.2, "nine samples swing widely for the same model")
    check(max(large) - min(large) < 0.1, "900 samples are steady")
    print("All checks passed.")


if __name__ == "__main__":
    main()
