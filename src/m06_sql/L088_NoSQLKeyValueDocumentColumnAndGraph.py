"""L088: the same data as documents, as query tables and as a graph. Run: ./run.sh 88"""
import json


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    docs = {"o1": {"customer": "asha", "items": [{"sku": "pen", "qty": 2}]},
            "o2": {"customer": "ben", "items": [{"sku": "pen", "qty": 1}, {"sku": "ink", "qty": 1}]}}
    check(docs["o2"]["items"][1]["sku"] == "ink", "document: one read gets the whole order")
    with_pen = [k for k, d in docs.items() if any(i["sku"] == "pen" for i in d["items"])]
    check(len(with_pen) == 2, "but 'orders with a pen' must look in every document")

    by_sku = {}                      # a second table made for that query
    for key, d in docs.items():
        for item in d["items"]:
            by_sku.setdefault(item["sku"], []).append(key)
    check(by_sku["pen"] == ["o1", "o2"], "query table: direct answer, kept up to date by you")

    friends = {"a": {"b"}, "b": {"a", "c"}, "c": {"b", "d"}, "d": {"c"}}
    def within(start, hops):
        seen, frontier = {start}, {start}
        for _ in range(hops):
            frontier = {n for f in frontier for n in friends[f]} - seen
            seen |= frontier
        return seen - {start}
    check(within("a", 2) == {"b", "c"}, "graph: follow edges hop by hop")
    print("All checks passed.")


if __name__ == "__main__":
    main()
