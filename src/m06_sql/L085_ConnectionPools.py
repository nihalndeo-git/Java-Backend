"""L085: a small pool: waiting, timing out and leaking. Run: ./run.sh 85"""
import queue


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    pool = queue.Queue()
    for i in range(2):
        pool.put("conn-%d" % i)

    class Borrow:
        def __enter__(self):
            self.c = pool.get(timeout=0.05)
            return self.c

        def __exit__(self, *exc):
            pool.put(self.c)

    with Borrow(), Borrow():
        check(pool.qsize() == 0, "both lent out")
        try:
            with Borrow():
                pass
            timed_out = False
        except queue.Empty:
            timed_out = True
        check(timed_out, "the third caller fails fast")
    check(pool.qsize() == 2, "returned")

    try:
        with Borrow():
            raise ValueError("query failed")
    except ValueError:
        pass
    check(pool.qsize() == 2, "returned even when the query throws")

    pool.get()  # borrowed by hand and forgotten
    check(pool.qsize() == 1, "a leak shrinks the pool for good")
    check(200 * 10 / 1000 == 2.0, "200 queries a second of 10 ms keep 2 connections busy")
    check(20 * 30 == 600, "20 instances with 30 each ask for 600")
    print("All checks passed.")


if __name__ == "__main__":
    main()
