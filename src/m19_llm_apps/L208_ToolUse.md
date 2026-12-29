# L208 · Tool Use

| | |
|---|---|
| **Module** | Building With LLMs |
| **Level** | core |
| **Code** | [`L208_ToolUse.py`](./L208_ToolUse.py) · `./run.sh 208` |

---

## 1. The problem in plain words

The model cannot look up your order or send an email. You describe **tools**; it asks for one; **your code** runs it and returns the result.

## 2. The loop

```
you: messages + tool definitions
model: tool_use (name, input)        stop_reason = tool_use
you: run it, send tool_result
model: final answer                  stop_reason = end_turn
```

## 3. In the SDK

```python
import anthropic
from anthropic import beta_tool

client = anthropic.Anthropic()

@beta_tool
def order_status(order_id: str) -> str:
    """Look up the status of one of the signed-in user's orders.

    Args:
        order_id: The order number, for example "A-1001".
    """
    return "shipped"

runner = client.beta.messages.tool_runner(
    model="claude-opus-5-6",
    max_tokens=16000,
    tools=[order_status],
    messages=[{"role": "user", "content": "Where is order A-1001?"}],
)
for message in runner:
    print(message.stop_reason)
```

The runner does the loop (beta). Write it by hand when you need approvals or custom logging.

## 4. Rules

- Several calls can arrive in one reply: return **all** results in **one** user message.
- A failure is a result with `is_error: true`, so the model can adapt.
- Cap the number of turns.
- Run calls only when `stop_reason` is `tool_use`.

## 5. Security

Tool input is **untrusted**. Authorise with the signed-in user's identity, never one the model supplies. Ask a person before anything destructive.

## 6. Traps

| Trap | Effect |
|---|---|
| Vague descriptions | wrong tool or wrong arguments |
| Crashing on a tool error | the conversation dies |
| No turn limit | endless loops and bills |

## 7. Interview questions

**Q1. Who executes the tool?** Your application.

**Q2. How does the model know the arguments?** From the tool's name, description and JSON Schema.

## 8. Cheat-sheet

> - Model proposes, code disposes
> - All results together
> - Authorise every call
> - **#1 trap:** trusting tool input

## 9. Try it yourself

1. Add a `cancel_order` tool that needs confirmation.
2. Return an error and see how the script model reacts.

*The snippets use the official `anthropic` SDK (current releases need Python 3.10+) and are not run by this repo. The lesson program imitates the API, so it needs no key and costs nothing.*
