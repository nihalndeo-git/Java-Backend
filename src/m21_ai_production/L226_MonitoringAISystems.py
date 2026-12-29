"""L226: a quality drop that status codes miss, found by segmenting. Run: ./run.sh 226"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    records = []
    for i in range(1000):
        hindi = i % 10 == 0
        week = 1 if i < 500 else 2
        refused = hindi and week == 2 and i % 2 == 0
        records.append({"week": week, "lang": "hi" if hindi else "en", "status": 200,
                        "refused": refused or i % 97 == 0, "tokens": 900 if week == 1 else 950})

    def rate(rows, key):
        return sum(bool(key(r)) for r in rows) / len(rows)

    one = [r for r in records if r["week"] == 1]
    two = [r for r in records if r["week"] == 2]
    check(rate(records, lambda r: r["status"] != 200) == 0, "no errors at all")
    check(rate(two, lambda r: r["refused"]) > 3 * rate(one, lambda r: r["refused"]), "yet refusals rose sharply")
    overall = rate(two, lambda r: r["refused"])
    hindi = rate([r for r in two if r["lang"] == "hi"], lambda r: r["refused"])
    english = rate([r for r in two if r["lang"] == "en"], lambda r: r["refused"])
    print("week 2 refusals: all %.1f%%, hi %.1f%%, en %.1f%%" % (overall * 100, hindi * 100, english * 100))
    check(hindi > 0.9 and english < 0.03, "segmenting shows one language is broken")
    check(sum(r["tokens"] for r in two) > sum(r["tokens"] for r in one), "and cost crept up too")
    print("All checks passed.")


if __name__ == "__main__":
    main()
