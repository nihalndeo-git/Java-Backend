# L207 · Streaming

| | |
|---|---|
| **Module** | Building With LLMs |
| **Level** | core |
| **Code** | [`L207_Streaming.py`](./L207_Streaming.py) · `./run.sh 207` |

---

## 1. The problem in plain words

A long answer can take many seconds. Waiting for all of it feels broken and can hit timeouts. **Streaming** delivers it as it is written.

## 2. In the SDK

```python
import anthropic

client = anthropic.Anthropic()
with client.beta.messages.stream(
    model="claude-opus-5-6",
    max_tokens=64000,
    betas=["server-side-fallback-2026-07-01"],
    fallbacks="default",
    messages=[{"role": "user", "content": "Explain idempotency"}],
) as stream:
    for text in stream.text_stream:
        print(text, end="", flush=True)
    final = stream.get_final_message()
print(final.stop_reason, final.usage.output_tokens)
```

The SDK assembles the final message for you.

## 3. Underneath

Server-sent events over one HTTP response: a message starts, blocks start, deltas arrive, blocks stop, the message stops with a `stop_reason`.

## 4. To a browser

Your backend reads the model stream and forwards it (SSE from a FastAPI `StreamingResponse` or Spring `SseEmitter`). Disable proxy buffering, and cancel upstream when the user leaves.

## 5. Measure two numbers

**Time to first token** (does it feel fast) and total time.

## 6. Traps

| Trap | Effect |
|---|---|
| Acting on partial output | a decision made on half a sentence |
| Treating a dropped stream as finished | silent truncation |
| Buffering proxy | the user gets it all at once |
| A refusal or error mid-stream | handle it after text was already shown |

## 7. Interview questions

**Q1. Does streaming make it faster?** Not in total; it shows results sooner.

**Q2. SSE or WebSocket?** SSE for one-way token streams; WebSocket when both sides talk.

## 8. Cheat-sheet

> - Stream anything long
> - Wait for the final `stop_reason`
> - Propagate cancellation
> - **#1 trap:** partial read as complete

## 9. Try it yourself

1. Stop the stream after a user cancel.
2. Flush to the screen sentence by sentence.

*The snippets use the official `anthropic` SDK (current releases need Python 3.10+) and are not run by this repo. The lesson program imitates the API, so it needs no key and costs nothing.*
