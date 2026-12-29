"""L209: compaction that keeps stated rules and recent turns. Run: ./run.sh 209"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def size(messages):
        return sum(len(m["text"].split()) for m in messages)

    def compact(messages, limit, keep=2):
        if size(messages) <= limit:
            return messages
        old, recent = messages[:-keep], messages[-keep:]
        rules = [m["text"] for m in old if m["text"].startswith("RULE:")]
        ids = sorted({w for m in old for w in m["text"].split() if w.startswith("ORD-")})
        note = "Summary. " + " ".join(rules) + " Orders seen: " + ", ".join(ids)
        return [{"role": "user", "text": note}] + recent

    chat = [{"role": "user", "text": "RULE: never email the customer"},
            {"role": "user", "text": "check ORD-42 please"},
            {"role": "assistant", "text": "tool output " + "row " * 500},
            {"role": "assistant", "text": "ORD-42 is delayed"},
            {"role": "user", "text": "what now"}]

    small = compact(chat, limit=100)
    check(size(small) < size(chat) / 10, "far smaller, mostly by dropping tool output")
    check("never email the customer" in small[0]["text"], "the user's rule survives")
    check("ORD-42" in small[0]["text"], "so does the order id")
    check(small[-2:] == chat[-2:], "the newest turns are untouched")
    check(compact(small, limit=100) is small, "nothing happens while it fits")
    print("All checks passed.")


if __name__ == "__main__":
    main()
