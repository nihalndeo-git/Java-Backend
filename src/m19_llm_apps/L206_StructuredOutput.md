# L206 · Structured Output

| | |
|---|---|
| **Module** | Building With LLMs |
| **Level** | core |
| **Code** | [`L206_StructuredOutput.py`](./L206_StructuredOutput.py) · `./run.sh 206` |

---

## 1. The problem in plain words

Code needs data, not prose. "Please reply in JSON" works until the day it does not.

## 2. Make the API enforce the shape

```python
import anthropic
from typing import List
from pydantic import BaseModel

class Ticket(BaseModel):
    severity: str
    summary: str
    components: List[str]

client = anthropic.Anthropic()
response = client.messages.parse(
    model="claude-opus-5-6",
    max_tokens=16000,
    messages=[{"role": "user", "content": "Checkout fails with a 500 in the payment service"}],
    output_format=Ticket,
)
if response.stop_reason != "end_turn":
    raise RuntimeError(f"no usable output: {response.stop_reason}")
print(response.parsed_output.severity)
```

With `create()`, pass a JSON Schema in `output_config={"format": {...}}` with `additionalProperties: False`.

## 3. Shape is not truth

A schema guarantees fields and types. It cannot guarantee the severity is right or the order id exists. **Validate the meaning** in your code.

## 4. Schema design

Use enums for fixed choices, give each field a description, allow an explicit "unknown" so the model need not invent, and keep it flat.

## 5. Traps

| Trap | Effect |
|---|---|
| Parsing text with regular expressions | breaks on small wording changes |
| Not checking `stop_reason` | half a JSON document, or none |
| Required field with no "unknown" option | a made-up value |
| Trusting ids it returned | actions on the wrong record |

## 6. Interview questions

**Q1. Schema passed but the answer is wrong. Now what?** Business validation, examples, and evaluation.

**Q2. On a validation failure?** Retry once with the error, then fall back or ask a person.

## 7. Cheat-sheet

> - Enforce the schema at the API
> - Validate meaning yourself
> - Offer "unknown"
> - **#1 trap:** valid JSON read as correct

## 8. Try it yourself

1. Add an enum for severity.
2. Reject a ticket whose component is not in your list.

*The snippets use the official `anthropic` SDK (current releases need Python 3.10+) and are not run by this repo. The lesson program imitates the API, so it needs no key and costs nothing.*
