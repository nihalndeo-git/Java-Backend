"""L219: an agent loop with limits, repeat detection and verification. Run: ./run.sh 219"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def tools(state):
        def read_log():
            return "disk full"

        def clean():
            state["disk"] = 40
            return "removed old files"

        def run_job():
            state["job"] = "ok" if state["disk"] < 90 else "failed"
            return state["job"]

        return {"read_log": read_log, "clean": clean, "run_job": run_job}

    def agent(policy, state, max_steps=6):
        trace, seen = [], tools(state)
        for _ in range(max_steps):
            action = policy(trace)
            if action == "done":
                return ("success" if state["job"] == "ok" else "claimed but false"), trace
            if len(trace) >= 2 and trace[-1][0] == trace[-2][0] == action:
                return "stopped: repeating", trace
            trace.append((action, seen[action]()))
        return "stopped: step limit", trace

    def sensible(trace):
        plan = ["read_log", "clean", "run_job"]
        return plan[len(trace)] if len(trace) < len(plan) else "done"

    check(agent(sensible, {"disk": 99, "job": "failed"})[0] == "success", "investigate, fix, confirm")
    check(agent(lambda t: "done", {"disk": 99, "job": "failed"})[0] == "claimed but false",
          "saying done is not being done")
    check(agent(lambda t: "run_job", {"disk": 99, "job": "failed"})[0] == "stopped: repeating", "a loop is caught")
    flip = lambda t: "run_job" if len(t) % 2 else "read_log"
    check(agent(flip, {"disk": 99, "job": "failed"})[0] == "stopped: step limit", "and the budget ends the rest")
    check(round(0.95 ** 10, 2) == 0.6, "95% per step is 60% over ten steps")
    print("All checks passed.")


if __name__ == "__main__":
    main()
