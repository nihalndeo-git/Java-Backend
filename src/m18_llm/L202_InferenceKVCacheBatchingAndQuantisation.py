"""L202: the work a KV cache saves, int8 quantisation, and continuous batching. Run: ./run.sh 202"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def work(prompt, new, cached):
        total = 0
        for step in range(new):
            length = prompt + step
            total += 1 if cached and step else length
        return total

    check(work(1000, 100, cached=False) == sum(range(1000, 1100)), "without a cache every token re-reads everything")
    check(work(1000, 100, cached=True) == 1099, "with it, the prompt once and then one token a step")

    weights = [-0.8, -0.1, 0.0, 0.33, 1.27]
    scale = max(map(abs, weights)) / 127
    small = [round(w / scale) for w in weights]
    restored = [q * scale for q in small]
    check(all(-127 <= q <= 127 for q in small), "each weight fits in one byte")
    check(max(abs(a - b) for a, b in zip(weights, restored)) <= scale / 2, "error at most half a step")

    def steps(lengths, slots, continuous):
        queue, running, time = list(lengths), [], 0
        while queue or running:
            if continuous or not running:
                while queue and len(running) < slots:
                    running.append(queue.pop(0))
            time += 1
            running = [r - 1 for r in running if r > 1]
        return time

    jobs = [100, 2, 2, 2, 2, 2, 2, 2]
    check(steps(jobs, 4, continuous=True) < steps(jobs, 4, continuous=False), "joining mid-batch finishes sooner")
    check(7e9 * 2 / 1e9 == 14, "7 billion weights at 16 bits need about 14 GB")
    print("All checks passed.")


if __name__ == "__main__":
    main()
