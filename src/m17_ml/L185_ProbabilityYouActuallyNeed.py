"""L185: the base rate effect by formula and simulation, and log probabilities. Run: ./run.sh 185"""
import math
import random


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    prior, sensitivity, false_alarm = 0.01, 0.99, 0.05
    positive = sensitivity * prior + false_alarm * (1 - prior)
    posterior = sensitivity * prior / positive
    print("P(sick | positive) = %.3f" % posterior)
    check(abs(posterior - 1 / 6) < 0.001, "only about one positive in six is sick")

    rng = random.Random(1)
    sick_positive = all_positive = 0
    for _ in range(400_000):
        sick = rng.random() < prior
        if rng.random() < (sensitivity if sick else false_alarm):
            all_positive += 1
            sick_positive += sick
    check(abs(sick_positive / all_positive - posterior) < 0.01, "simulation agrees")

    check(sum(range(1, 7)) / 6 == 3.5, "expected value of a die")
    product = 1.0
    for _ in range(200):
        product *= 0.01
    check(product == 0.0, "200 small probabilities underflow to zero")
    log_sum = sum(math.log(0.01) for _ in range(200))
    check(abs(log_sum - 200 * math.log(0.01)) < 1e-6, "their logs add up without trouble")
    print("All checks passed.")


if __name__ == "__main__":
    main()
