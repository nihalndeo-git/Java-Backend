"""L222: notes that outlive a context, and parallel workers that combine results. Run: ./run.sh 222"""
import concurrent.futures
import time


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    memory = {}

    def remember(user, key, value, source):
        memory.setdefault(user, {})[key] = (value, source)

    def recall(user, key):
        return memory.get(user, {}).get(key, (None, None))[0]

    remember("asha", "units", "metric", "said on day 1")
    remember("asha", "units", "imperial", "corrected on day 3")
    check(recall("asha", "units") == "imperial", "a correction replaces the old fact")
    check(recall("ben", "units") is None, "memory belongs to one user")

    sources = {"logs": "disk full at 02:00", "deploys": "none this week", "metrics": "disk rising 2% a day"}

    def worker(brief):
        time.sleep(0.05)
        return (brief["source"], sources[brief["source"]]) if "source" in brief else ("?", "what should I look at?")

    start = time.perf_counter()
    with concurrent.futures.ThreadPoolExecutor() as pool:
        findings = dict(pool.map(worker, [{"goal": "why did the job fail", "source": s} for s in sources]))
    check(time.perf_counter() - start < 0.14, "three independent searches overlap")
    check("disk" in findings["logs"] and "disk" in findings["metrics"], "the combined view points to one cause")
    check(worker({"goal": "look into it"})[0] == "?", "a vague brief gets a vague result")
    print("All checks passed.")


if __name__ == "__main__":
    main()
