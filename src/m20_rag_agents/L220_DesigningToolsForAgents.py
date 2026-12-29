"""L220: a tool with helpful errors, truncation that says so, and a dry run. Run: ./run.sh 220"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    ORDERS = [{"id": i, "email": "asha@x.io", "status": "shipped", "blob": "x" * 500} for i in range(40)]
    deleted = set()

    def search_orders(user, status="any", limit=5):
        if status not in ("any", "shipped", "packing"):
            return {"error": "status must be one of: any, shipped, packing"}
        rows = [o for o in ORDERS if o["email"] == user and status in ("any", o["status"])]
        result = {"orders": [{"id": o["id"], "status": o["status"]} for o in rows[:limit]]}
        if len(rows) > limit:
            result["note"] = "showing %d of %d; narrow the status or raise limit" % (limit, len(rows))
        return result

    def cancel_order(order_id, dry_run=True):
        if dry_run:
            return "would cancel %d" % order_id
        deleted.add(order_id)
        return "cancelled %d" % order_id

    out = search_orders("asha@x.io")
    check(len(out["orders"]) == 5 and "of 40" in out["note"], "a short result that admits it is short")
    check(len(str(out)) < len(str(ORDERS)) / 50, "a small fraction of the raw dump")
    check("any, shipped, packing" in search_orders("asha@x.io", "sent")["error"], "the error says how to fix it")
    check(search_orders("ben@x.io")["orders"] == [], "scoped to the signed-in user")
    check(cancel_order(3) == "would cancel 3" and not deleted, "dry run by default")
    cancel_order(3, dry_run=False)
    cancel_order(3, dry_run=False)
    check(deleted == {3}, "cancelling twice is harmless")
    print("All checks passed.")


if __name__ == "__main__":
    main()
