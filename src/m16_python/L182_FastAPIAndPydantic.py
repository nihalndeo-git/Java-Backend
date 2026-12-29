"""L182: a tiny router with validation and response filtering, the ideas behind FastAPI. Run: ./run.sh 182"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    routes = {}

    def route(path, fields, out):
        def wrap(fn):
            routes[path] = (fn, fields, out)
            return fn
        return wrap

    def call(path, payload):
        if path not in routes:
            return 404, None
        fn, fields, out = routes[path]
        args, errors = {}, []
        for name, (kind, default) in fields.items():
            raw = payload.get(name, default)
            if raw is None:
                errors.append(name + ": required")
                continue
            try:
                args[name] = kind(raw)
            except (TypeError, ValueError):
                errors.append(name + ": not " + kind.__name__)
        if errors:
            return 422, errors
        result = fn(**args)
        return 200, {k: result[k] for k in out}

    @route("/ask", {"question": (str, None), "top_k": (int, 3)}, out=["answer", "used"])
    def ask(question, top_k):
        return {"answer": question.upper(), "used": top_k, "api_key": "secret"}

    check(call("/ask", {"question": "hi", "top_k": "5"}) == (200, {"answer": "HI", "used": 5}), "types are converted")
    check(call("/ask", {"question": "hi"})[1]["used"] == 3, "defaults apply")
    check(call("/ask", {"top_k": "x"}) == (422, ["question: required", "top_k: not int"]), "all errors at once")
    check("api_key" not in call("/ask", {"question": "q"})[1], "only declared fields leave the service")
    check(call("/nope", {})[0] == 404, "unknown path")
    print("All checks passed.")


if __name__ == "__main__":
    main()
