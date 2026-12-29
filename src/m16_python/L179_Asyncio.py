"""L179: concurrent waits, a concurrency limit, a blocked loop and a timeout. Run: ./run.sh 179"""
import asyncio
import time


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    running = []
    peak = []

    async def call(i):
        await asyncio.sleep(0.05)
        return i

    async def blocking():
        time.sleep(0.05)

    async def limited(gate):
        async with gate:
            running.append(1)
            peak.append(len(running))
            await asyncio.sleep(0.01)
            running.pop()

    async def scenario():
        start = time.perf_counter()
        results = await asyncio.gather(*(call(i) for i in range(100)))
        together = time.perf_counter() - start
        check(results == list(range(100)), "results come back in order")
        check(together < 1.0, "100 waits of 50 ms overlap")

        start = time.perf_counter()
        await asyncio.gather(*(blocking() for _ in range(10)))
        check(time.perf_counter() - start >= 0.45, "a blocking call makes them run one by one")

        gate = asyncio.Semaphore(5)
        await asyncio.gather(*(limited(gate) for _ in range(30)))
        check(max(peak) == 5, "never more than five at once")

        try:
            await asyncio.wait_for(asyncio.sleep(1), 0.02)
            timed_out = False
        except asyncio.TimeoutError:
            timed_out = True
        check(timed_out, "a slow call is cut off")

    asyncio.run(scenario())
    print("All checks passed.")


if __name__ == "__main__":
    main()
