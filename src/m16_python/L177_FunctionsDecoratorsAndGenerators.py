"""L177: a retry decorator, lazy generators and the late-binding trap. Run: ./run.sh 177"""
import functools
import itertools


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def retry(times):
        def wrap(fn):
            @functools.wraps(fn)
            def call(*args, **kwargs):
                for attempt in range(times):
                    try:
                        return fn(*args, **kwargs)
                    except ConnectionError:
                        if attempt == times - 1:
                            raise
            return call
        return wrap

    attempts = []

    @retry(3)
    def flaky():
        attempts.append(1)
        if len(attempts) < 3:
            raise ConnectionError
        return "ok"

    check(flaky() == "ok" and len(attempts) == 3, "succeeds on the third attempt")
    check(flaky.__name__ == "flaky", "wraps keeps the name")

    produced = []

    def numbers():
        n = 0
        while True:
            produced.append(n)
            yield n
            n += 1

    first = list(itertools.islice(numbers(), 3))
    check(first == [0, 1, 2] and len(produced) == 3, "an endless generator does only the work asked for")

    gen = (x for x in [1, 2])
    check(list(gen) == [1, 2] and list(gen) == [], "a generator can be read once")

    late = [lambda: i for i in range(3)]
    check([f() for f in late] == [2, 2, 2], "lambdas see the final value of i")
    bound = [lambda i=i: i for i in range(3)]
    check([f() for f in bound] == [0, 1, 2], "a default argument captures each one")
    print("All checks passed.")


if __name__ == "__main__":
    main()
