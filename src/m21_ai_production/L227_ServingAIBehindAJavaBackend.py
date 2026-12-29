"""L227: how holding a database connection across a slow call drains the pool. Run: ./run.sh 227"""
import threading
import time


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def serve(requests, pool_size, hold_during_model):
        pool = threading.Semaphore(pool_size)
        served = []

        def handle(i):
            if not pool.acquire(timeout=0.02):
                return
            if hold_during_model:
                time.sleep(0.1)          # waiting for the model with the connection held
                pool.release()
            else:
                pool.release()           # read, commit, give it back
                time.sleep(0.1)          # call the model
                with pool:
                    pass                 # short write
            served.append(i)

        threads = [threading.Thread(target=handle, args=(i,)) for i in range(requests)]
        for t in threads:
            t.start()
        for t in threads:
            t.join()
        return len(served)

    held = serve(30, pool_size=5, hold_during_model=True)
    released = serve(30, pool_size=5, hold_during_model=False)
    print("served holding the connection: %d, releasing it: %d" % (held, released))
    check(held <= 10, "most requests cannot get a connection")
    check(released == 30, "releasing it first serves them all")
    check(50 * 8 == 400, "50 a second at 8 s each is 400 calls in flight")
    print("All checks passed.")


if __name__ == "__main__":
    main()
