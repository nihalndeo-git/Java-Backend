"""L210: prefix caching and the cost difference a timestamp makes. Run: ./run.sh 210"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def run(requests, cache):
        fresh = read = 0
        for prefix, question in requests:
            if prefix in cache:
                read += len(prefix.split())
            else:
                cache.add(prefix)
                fresh += len(prefix.split())
            fresh += len(question.split())
        return fresh, read

    manual = "policy " * 5000
    stable = [(manual, "question %d" % i) for i in range(100)]
    stamped = [("time %d " % i + manual, "question") for i in range(100)]

    good, bad = run(stable, set()), run(stamped, set())
    check(good[1] == 99 * 5000, "99 of 100 requests read the manual from cache")
    check(bad[1] == 0, "a timestamp at the start means no hits at all")

    def dollars(fresh, read, price=4.0, read_factor=0.05):
        return (fresh + read * read_factor) * price / 1e6

    check(dollars(*good) < dollars(*bad) / 10, "over ten times cheaper with the stable prefix")
    month = 10_000 * 30 * (2000 * 4.0 + 500 * 20.0) / 1e6
    check(month == 5400.0, "10,000 calls a day at 2k in and 500 out: $5,400 a month")
    print("All checks passed.")


if __name__ == "__main__":
    main()
