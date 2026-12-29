"""L204: reading a response correctly and keeping the conversation yourself. Run: ./run.sh 204"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def fake_model(messages, max_tokens):
        words = ("turn %d answered" % ((len(messages) + 1) // 2)).split()
        stop = "end_turn" if len(words) <= max_tokens else "max_tokens"
        return {"content": [{"type": "thinking", "thinking": ""},
                            {"type": "text", "text": " ".join(words[:max_tokens])}],
                "stop_reason": stop,
                "usage": {"input_tokens": sum(len(str(m["content"]).split()) for m in messages)}}

    def text_of(response):
        return "".join(b["text"] for b in response["content"] if b["type"] == "text")

    history, sizes = [], []
    for question in ("what is a key", "and why", "show an example"):
        history.append({"role": "user", "content": question})
        reply = fake_model(history, max_tokens=100)
        history.append({"role": "assistant", "content": reply["content"]})
        sizes.append(reply["usage"]["input_tokens"])

    check(reply["content"][0]["type"] != "text" and text_of(reply) == "turn 3 answered", "find text by block type")
    check(sizes[0] < sizes[1] < sizes[2], "each turn sends more than the last")
    check(len(history) == 6, "the client holds the whole conversation")
    short = fake_model(history[:1], max_tokens=1)
    check(short["stop_reason"] == "max_tokens" and text_of(short) == "turn", "a cut-off answer announces itself")
    print("All checks passed.")


if __name__ == "__main__":
    main()
