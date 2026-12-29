"""L215: fixed, overlapping and heading-aware chunking compared. Run: ./run.sh 215"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    text = ("# Returns\nItems may be returned within 30 days. A fee of 5% applies to opened items.\n"
            "# Delivery\nStandard delivery takes 4 days. Express delivery costs 99 rupees.")

    def fixed(words, size, overlap):
        step = size - overlap
        return [" ".join(words[i:i + size]) for i in range(0, max(len(words) - overlap, 1), step)]

    def by_heading(doc):
        chunks = []
        for section in doc.split("# ")[1:]:
            title, body = section.split("\n", 1)
            chunks += [title + ": " + s.strip().rstrip(".") + "." for s in body.strip().split(". ")]
        return chunks

    words = text.split()
    fact = "fee of 5% applies to opened items."
    plain = fixed(words, 12, 0)
    overlapped = fixed(words, 12, 6)
    check(not any(fact in c for c in plain), "without overlap the fact is cut in two")
    check(any(fact in c for c in overlapped), "with overlap one chunk holds it whole")
    check(sum(len(c.split()) for c in overlapped) > len(words) * 1.5, "at the price of storing text twice")

    sections = by_heading(text)
    check("Returns: A fee of 5% applies to opened items." in sections, "a structural chunk knows its topic")
    check(len(sections) == 4, "one clean chunk per statement")
    print("All checks passed.")


if __name__ == "__main__":
    main()
