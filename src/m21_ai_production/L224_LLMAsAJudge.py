"""L224: detecting a length-biased judge and measuring what it wrongly passes. Run: ./run.sh 224"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    labelled = [("Paris.", True), ("It is Paris.", True), ("Lyon, a large and historic city in France, is it.", False),
                ("I think it may be many cities, it depends on several factors overall.", False),
                ("The capital is Paris.", True), ("Marseille.", False)]

    def long_judge(answer):
        return len(answer.split()) > 3

    def rubric_judge(answer):
        return "Paris" in answer

    def agreement(judge):
        return sum(judge(a) == good for a, good in labelled) / len(labelled)

    def bad_passed(judge):
        bad = [a for a, good in labelled if not good]
        return sum(judge(a) for a in bad) / len(bad)

    check(agreement(long_judge) < 0.5, "the length-loving judge disagrees with people")
    check(bad_passed(long_judge) > 0.6, "and passes most of the bad answers")
    check(agreement(rubric_judge) == 1.0, "a specific criterion matches the labels")

    def prefers_first(a, b):
        return a

    def compare(judge, a, b):
        first, second = judge(a, b), judge(b, a)
        return first if first == second else "tie"

    check(compare(prefers_first, "x", "y") == "tie", "swapping the order exposes position bias")
    better = lambda a, b: a if rubric_judge(a) else b
    check(compare(better, "Lyon.", "Paris.") == "Paris.", "a sound judge agrees with itself both ways")
    print("All checks passed.")


if __name__ == "__main__":
    main()
