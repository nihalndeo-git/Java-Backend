"""L208: the tool loop with authorisation, errors and a turn limit. Run: ./run.sh 208"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    ORDERS = {"A-1": ("asha", "shipped"), "B-7": ("ben", "packing")}

    def order_status(user, args):
        owner, status = ORDERS.get(args.get("order_id"), (None, None))
        if owner != user:
            raise LookupError("no such order")
        return status

    def fake_model(messages):
        results = [b for m in messages if isinstance(m["content"], list) for b in m["content"] if b["type"] == "tool_result"]
        if not results:
            ids = messages[0]["content"].split()
            return {"stop_reason": "tool_use", "calls": [{"id": str(i), "input": {"order_id": x}} for i, x in enumerate(ids)]}
        return {"stop_reason": "end_turn",
                "text": "; ".join(("error " if r["is_error"] else "") + r["content"] for r in results)}

    def run(user, question, max_turns=5, model=fake_model):
        messages = [{"role": "user", "content": question}]
        for _ in range(max_turns):
            reply = model(messages)
            if reply["stop_reason"] != "tool_use":
                return reply["text"], messages
            results = []
            for call in reply["calls"]:
                try:
                    content, failed = order_status(user, call["input"]), False
                except LookupError as e:
                    content, failed = str(e), True
                results.append({"type": "tool_result", "tool_use_id": call["id"], "content": content, "is_error": failed})
            messages.append({"role": "user", "content": results})
        return "gave up", messages

    answer, log = run("asha", "A-1 B-7")
    check(answer == "shipped; error no such order", "her order is shown, another user's is refused")
    check(len(log) == 2 and len(log[1]["content"]) == 2, "both results travel in one message")
    loop = lambda m: {"stop_reason": "tool_use", "calls": [{"id": "x", "input": {}}]}
    check(run("asha", "?", max_turns=3, model=loop)[0] == "gave up", "a looping model is stopped")
    print("All checks passed.")


if __name__ == "__main__":
    main()
