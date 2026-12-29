"""L228: the estimates and the request path of a support assistant. Run: ./run.sh 228"""
import math


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    per_day = 100_000
    average = per_day / 86_400
    check(1.1 < average < 1.2, "about 1.2 questions a second")
    check(10 * 5 == 50, "10 a second at 5 s is 50 in flight")
    cost = (3000 * 4.0 + 300 * 20.0) / 1e6
    check(math.isclose(cost, 0.018) and math.isclose(cost * per_day, 1800), "1.8 cents each, $1,800 a day")

    POLICY = {"returns": "Returns are accepted within 30 days."}
    ORDERS = {"A-1": "asha", "B-7": "ben"}
    approvals = []

    def handle(user, question):
        q = question.lower()
        if "refund" in q:
            approvals.append((user, question))
            return "a person will confirm your refund"
        for order, owner in ORDERS.items():
            if order.lower() in q:
                return "your order is on its way" if owner == user else "no such order"
        for topic, text in POLICY.items():
            if topic.rstrip("s") in q:
                return text + " [policy:%s]" % topic
        return "I will connect you to a person"

    check(handle("asha", "what is the return window?").endswith("[policy:returns]"), "grounded and cited")
    check(handle("asha", "where is B-7?") == "no such order", "another user's order stays private")
    check(handle("asha", "refund A-1 now") == "a person will confirm your refund" and len(approvals) == 1,
          "money moves only through a person")
    check(handle("asha", "can you book me a flight?") == "I will connect you to a person", "unknown goes to a human")
    print("All checks passed.")


if __name__ == "__main__":
    main()
