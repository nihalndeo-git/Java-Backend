"""L225: input and output checks, card redaction with a Luhn test, and false positives. Run: ./run.sh 225"""
import re


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def luhn(digits):
        total = 0
        for i, d in enumerate(reversed(digits)):
            n = int(d) * (2 if i % 2 else 1)
            total += n - 9 if n > 9 else n
        return total % 10 == 0

    def redact(text):
        return re.sub(r"\b\d(?:[ -]?\d){12,18}\b",
                      lambda m: "[card]" if luhn(re.sub(r"\D", "", m.group())) else m.group(), text)

    check(redact("card 4111 1111 1111 1111 declined") == "card [card] declined", "a card number is removed")
    check(redact("order 1234567890123456 late") == "order 1234567890123456 late", "a long order id is kept")

    blocklist = lambda s: "kill" in s.lower()
    check(blocklist("how do I kill a stuck process?"), "a word list blocks an innocent question")
    check(not blocklist("how do I end someone's life"), "and misses a rephrasing")

    def guarded(question, model, limit=200):
        if len(question) > limit:
            return "blocked: too long", None
        answer = redact(model(question))
        if "http://" in answer:
            return "blocked: link", None
        return "ok", answer

    echo = lambda q: "you said: " + q
    check(guarded("x" * 500, echo)[0] == "blocked: too long", "input check")
    check(guarded("see http://evil.test", echo)[0] == "blocked: link", "output check")
    check(guarded("pay 4111111111111111", echo) == ("ok", "you said: pay [card]"), "redaction on the way out")
    print("All checks passed.")


if __name__ == "__main__":
    main()
