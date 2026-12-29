"""L211: retrying only what can succeed, honouring retry-after, and stacked retries. Run: ./run.sh 211"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def call(script, max_retries=2, sleep=lambda s: None):
        waits = []
        for attempt in range(max_retries + 1):
            status, retry_after = next(script)
            if status == 200:
                return "ok", attempt + 1, waits
            if status != 429 and status < 500:
                return "failed %d" % status, attempt + 1, waits
            if attempt < max_retries:
                waits.append(retry_after or 2 ** attempt)
                sleep(waits[-1])
        return "gave up %d" % status, max_retries + 1, waits

    check(call(iter([(429, 7), (529, None), (200, None)])) == ("ok", 3, [7, 2]), "waits as told, then backs off")
    check(call(iter([(400, None)])) == ("failed 400", 1, []), "a bad request is not retried")
    check(call(iter([(500, None)] * 3))[:2] == ("gave up 500", 3), "three attempts, then stop")

    attempts = []

    def always_down():
        while True:
            attempts.append(1)
            yield (503, None)

    script = always_down()
    for _ in range(3):
        call(script)
    check(len(attempts) == 9, "your loop around the SDK's loop makes nine calls")
    check(60 * (4 + 1) == 300, "a 60 s timeout with 4 retries can take five minutes")
    print("All checks passed.")


if __name__ == "__main__":
    main()
