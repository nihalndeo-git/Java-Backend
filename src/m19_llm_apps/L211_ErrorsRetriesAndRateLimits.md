# L211 · Errors, Retries and Rate Limits

| | |
|---|---|
| **Module** | Building With LLMs |
| **Level** | core |
| **Code** | [`L211_ErrorsRetriesAndRateLimits.py`](./L211_ErrorsRetriesAndRateLimits.py) · `./run.sh 211` |

---

## 1. The problem in plain words

The model API is a remote service with limits. It will sometimes say "slow down", fail, or time out.

## 2. Which errors

| Status | Meaning | Retry? |
|---|---|---|
| 400 | bad request | no, fix it |
| 401 / 403 | credentials / permission | no |
| 429 | rate limited | yes, after waiting |
| 500 / 529 | server error / overloaded | yes, with backoff |
| timeout, connection | unknown outcome | usually |

## 3. The SDK already retries

It retries the retryable ones with backoff (2 retries by default). Configure it rather than wrapping your own loop around it.

```python
import anthropic

client = anthropic.Anthropic(max_retries=4, timeout=60.0)

try:
    client.messages.create(
        model="claude-opus-5-6",
        max_tokens=16000,
        messages=[{"role": "user", "content": "hello"}],
    )
except anthropic.RateLimitError:
    print("still limited after retries")
except anthropic.APIStatusError as e:
    print("API error", e.status_code, e.message)
except anthropic.APIConnectionError:
    print("network problem")
```

Order matters: specific classes first.

## 4. Staying inside limits

Limits are per minute, on requests and on tokens. Use a semaphore or queue, spread batch jobs out, honour `retry-after`, and use the Batches API for bulk work.

## 5. Degrade

Show a cached or simpler answer, queue the task, or say clearly that the feature is unavailable.

## 6. Traps

| Trap | Effect |
|---|---|
| Your retry loop around the SDK's | 3 × 3 attempts |
| Retrying a 400 | wasted time |
| Timeout × retries larger than the caller's deadline | nobody is waiting any more |

## 7. Interview questions

**Q1. 429 against 529?** You exceeded your limit, against the service being overloaded.

**Q2. Worst-case wait?** About timeout × (retries + 1) plus backoff.

## 8. Cheat-sheet

> - Retry 429 and 5xx, not 4xx
> - Let the SDK do it
> - Bound concurrency
> - **#1 trap:** stacked retries

## 9. Try it yourself

1. Honour a `retry-after` value in the program.
2. Add a deadline across attempts.

*The snippets use the official `anthropic` SDK (current releases need Python 3.10+) and are not run by this repo. The lesson program imitates the API, so it needs no key and costs nothing.*
