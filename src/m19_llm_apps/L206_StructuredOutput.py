"""L206: validating both the shape and the meaning of model output. Run: ./run.sh 206"""
import json


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    KNOWN = {"checkout", "payments", "search"}

    def validate(text):
        try:
            data = json.loads(text)
        except ValueError:
            return ["not JSON"]
        errors = []
        if set(data) != {"severity", "component"}:
            errors.append("wrong fields")
        if data.get("severity") not in ("low", "medium", "high", "unknown"):
            errors.append("bad severity")
        if data.get("component") not in KNOWN:
            errors.append("no such component")
        return errors

    check(validate('{"severity": "high", "component": "payments"}') == [], "a good reply passes")
    check(validate('Sure! {"severity": "high"}') == ["not JSON"], "chatty text is rejected")
    check(validate('{"severity": "high", "component": "billing-v9"}') == ["no such component"],
          "right shape, invented value")
    check(validate('{"severity": "unknown", "component": "search"}') == [], "an honest unknown is allowed")

    replies = iter(['{"severity": "urgent", "component": "search"}', '{"severity": "high", "component": "search"}'])

    def ask(limit=2):
        for _ in range(limit):
            reply = next(replies)
            if not validate(reply):
                return reply
        return None

    check(ask() is not None, "one retry fixes a bad value")
    print("All checks passed.")


if __name__ == "__main__":
    main()
