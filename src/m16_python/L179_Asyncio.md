# L179 · asyncio

| | |
|---|---|
| **Module** | Python for AI |
| **Level** | core |
| **Code** | [`L179_Asyncio.py`](./L179_Asyncio.py) · `./run.sh 179` |

---

## 1. The problem in plain words

A program that calls a model API mostly **waits**. `asyncio` lets one thread do thousands of waits at once.

## 2. The model

An **event loop** runs coroutines. At each `await` on something not ready, a coroutine gives up the thread so another can run. Switching happens **only** at `await`.

```python
import asyncio

async def call(i):
    await asyncio.sleep(0.01)
    return i

async def main():
    print(await asyncio.gather(call(1), call(2), call(3)))

asyncio.run(main())
```

Calling `call(1)` only creates a coroutine; it runs when awaited or scheduled.

## 3. Tools

| Tool | Use |
|---|---|
| `gather` | run together, results in order |
| `create_task` | start in the background (keep a reference) |
| `Semaphore` | limit concurrent calls |
| `wait_for` | timeout |
| `TaskGroup` (3.11+) | children cancelled together on failure |
| `to_thread` (3.9+) | run blocking code off the loop |

## 4. In real backend work

FastAPI runs `async def` routes on the loop. One blocking call there (a sync database driver, `time.sleep`) freezes **every** request.

## 5. Compared with Java

Virtual threads let you write blocking code that scales. Python needs `async` and `await` all the way down.

## 6. Traps

| Trap | Effect |
|---|---|
| Forgetting `await` | nothing runs, only a warning |
| Blocking inside a coroutine | the whole server stalls |
| Unbounded `gather` over 10,000 calls | rate limit errors |
| `asyncio` for CPU work | no speed-up |

## 7. Interview questions

**Q1. Is it parallel?** Concurrent on one thread, not parallel.

**Q2. Why fewer race conditions?** Switches are visible at `await`, though shared state across one can still race.

## 8. Cheat-sheet

> - `await` yields the loop
> - Semaphore for limits
> - Never block the loop
> - **#1 trap:** `time.sleep` in async code

## 9. Try it yourself

1. Add retries with backoff.
2. Use `as_completed` to print results as they arrive.
