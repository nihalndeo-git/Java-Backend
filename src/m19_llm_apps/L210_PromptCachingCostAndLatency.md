# L210 · Prompt Caching, Cost and Latency

| | |
|---|---|
| **Module** | Building With LLMs |
| **Level** | core |
| **Code** | [`L210_PromptCachingCostAndLatency.py`](./L210_PromptCachingCostAndLatency.py) · `./run.sh 210` |

---

## 1. The problem in plain words

A feature that works can still be too expensive or too slow. Both are mostly about tokens.

## 2. The bill

`cost = input × input price + output × output price`. Claude Opus 5.6 is listed at $4 per million input and $20 per million output tokens (check the pricing page).

## 3. Prompt caching

A repeated **prefix** (tools, system, documents) can be cached and re-read at a small fraction of the input price; writing it costs somewhat more.

```python
import anthropic

client = anthropic.Anthropic()
response = client.messages.create(
    model="claude-opus-5-6",
    max_tokens=16000,
    system=[{"type": "text", "text": "A long, stable reference document...",
             "cache_control": {"type": "ephemeral"}}],
    messages=[{"role": "user", "content": "Summarise section 2"}],
)
print(response.usage.cache_read_input_tokens, response.usage.input_tokens)
```

It is a **prefix match**: one changed byte early on misses everything after. Put stable content first, changing content last. Short prefixes are not cached, and entries expire (minutes by default).

## 4. Other levers

Shorter context; retrieve less; lower **effort**; Batches API at half price for work that can wait; a smaller model **after** measuring quality.

## 5. Latency

Stream; cache; ask for shorter answers; run independent calls in parallel.

## 6. Traps

| Trap | Effect |
|---|---|
| Timestamp in the system prompt | the cache never hits |
| Tools listed in random order | same |
| Cutting cost without an eval | quality falls unnoticed |

## 7. Interview questions

**Q1. Cache reads are zero. Why?** Something in the prefix changes, or it is too short.

**Q2. What should you log?** Tokens in, cached and out, per feature and user.

## 8. Cheat-sheet

> - Stable first, volatile last
> - Measure before cutting
> - Batch what can wait
> - **#1 trap:** a changing prefix

## 9. Try it yourself

1. Compute a month at 10,000 requests a day.
2. Find the invalidator in a prompt of yours.

*The snippets use the official `anthropic` SDK (current releases need Python 3.10+) and are not run by this repo. The lesson program imitates the API, so it needs no key and costs nothing.*
