"""L207: assembling a stream and detecting one that was cut off. Run: ./run.sh 207"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def events(words, fail_after=None):
        yield ("start", None)
        for i, word in enumerate(words):
            if i == fail_after:
                return
            yield ("delta", word + " ")
        yield ("stop", "end_turn")

    def consume(stream, on_text):
        parts, stop = [], None
        for kind, value in stream:
            if kind == "delta":
                parts.append(value)
                on_text(value)
            elif kind == "stop":
                stop = value
        return "".join(parts).strip(), stop

    shown = []
    text, stop = consume(events(["a", "key", "per", "intention"]), shown.append)
    check(shown[0] == "a " and len(shown) == 4, "text is shown as it arrives")
    check(text == "a key per intention" and stop == "end_turn", "and assembles into the whole answer")
    text, stop = consume(events(["delete", "nothing", "else"], fail_after=1), shown.append)
    check(stop is None, "a dropped stream has no stop reason")
    check(text == "delete", "acting on the partial text would be dangerous")

    produced = []

    def generate():
        for i in range(1000):
            produced.append(i)
            yield i

    for token in generate():
        if token == 2:
            break
    check(len(produced) == 3, "stopping the reader stops the work")
    print("All checks passed.")


if __name__ == "__main__":
    main()
