# L204 · Calling a Model API

| | |
|---|---|
| **Module** | Building With LLMs |
| **Level** | basic |
| **Code** | [`L204_CallingAModelAPI.py`](./L204_CallingAModelAPI.py) · `./run.sh 204` |

---

## 1. The problem in plain words

Using a model from code is one HTTP request: you send a conversation, you get content blocks back. The details around it decide whether it is reliable.

## 2. The call

```python
import anthropic

client = anthropic.Anthropic()          # picks up your login or ANTHROPIC_API_KEY

response = client.beta.messages.create(
    model="claude-opus-5-6",
    max_tokens=16000,
    output_config={"effort": "medium"},
    betas=["server-side-fallback-2026-07-01"],
    fallbacks="default",                # a policy decline is retried on another model
    system="You answer in one short paragraph.",
    messages=[{"role": "user", "content": "What is an idempotency key?"}],
)

if response.stop_reason == "refusal":
    print("declined")
else:
    for block in response.content:
        if block.type == "text":
            print(block.text)
print(response.stop_reason, response.usage.input_tokens, response.usage.output_tokens)
```

Sign in with `ant auth login` or set `ANTHROPIC_API_KEY` ([CLI setup](https://platform.claude.com/docs/en/cli-sdks-libraries/cli/quickstart)). Claude Opus 5.6 requires 30-day data retention.

## 3. Read the response properly

| `stop_reason` | Meaning |
|---|---|
| `end_turn` | finished |
| `max_tokens` | **cut off** |
| `tool_use` | wants a tool run |
| `refusal` | declined |

`content` is a **list** of typed blocks (text, thinking, tool use). Check `type`; do not assume `content[0]` is text.

## 4. The API is stateless

To continue a conversation, send the earlier turns again, including the assistant's content exactly as received.

## 5. In real backend work

Keys stay on the server, never in a browser or app. Set timeouts, log the request id and token usage, and cap who can spend what.

## 6. Traps

| Trap | Effect |
|---|---|
| Ignoring `stop_reason` | truncated answers treated as complete |
| `content[0].text` | crashes when the first block is something else |
| Key in git | someone else spends your money |

## 7. Interview questions

**Q1. Why does cost grow in a long chat?** The whole history is sent each turn.

**Q2. What is `system` for?** Standing instructions from the application, separate from the user's words.

## 8. Cheat-sheet

> - Messages in, blocks out
> - Always check `stop_reason`
> - You keep the history
> - **#1 trap:** assuming the answer is complete

## 9. Try it yourself

1. Keep a running token total.
2. Handle `max_tokens` by telling the user.

*The snippets use the official `anthropic` SDK (current releases need Python 3.10+) and are not run by this repo. The lesson program imitates the API, so it needs no key and costs nothing.*
