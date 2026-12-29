# L205 · Prompt Engineering

| | |
|---|---|
| **Module** | Building With LLMs |
| **Level** | core |
| **Code** | [`L205_PromptEngineering.py`](./L205_PromptEngineering.py) · `./run.sh 205` |

---

## 1. The problem in plain words

The model knows a lot, but nothing about your situation. Most bad answers come from a prompt that left out what a new colleague would need.

## 2. What a good prompt carries

1. **The goal** and why it matters.
2. **Context:** who the reader is, what has been tried.
3. **The material**, clearly marked off (XML-style tags work well).
4. **Constraints** and the output format.
5. **What to do when unsure.**

```python
SYSTEM = """You triage bug reports for a payments team.
The reader is an on-call engineer who has not seen the report.
Give: severity (low, medium, high), a two-sentence summary, and what to check first.
If the report lacks the information to judge severity, say what is missing."""

def prompt(report):
    return f"<report>\n{report}\n</report>"

print(prompt("Checkout returns 500 for some users"))
```

## 3. Techniques that help

- Explain the **reason** behind a rule; it generalises better than a bare command.
- Show a few varied **examples** when format is hard to describe.
- Put long documents first and the question after.
- Split a hard job into steps with a check between.
- Say what to do, rather than only what to avoid.

## 4. Test it like code

Keep a set of real inputs, including ugly ones. Change one thing, rerun all, compare. Keep prompts in version control.

## 5. Traps

| Trap | Effect |
|---|---|
| Tuning on one example | breaks the others |
| SHOUTING every rule | the model over-applies them |
| Instructions and data mixed together | the data is read as instructions |
| Contradictory rules added over time | erratic behaviour |

## 6. Interview questions

**Q1. System or user message?** Standing rules in `system`; the task and data in the user turn.

**Q2. How do you know a change helped?** An evaluation set, not one try.

## 7. Cheat-sheet

> - Brief it like a new colleague
> - Delimit data
> - Say what to do when unsure
> - **#1 trap:** judging by one sample

## 8. Try it yourself

1. Write five test reports, two of them vague.
2. Add one example and see what it changes.

*The snippets use the official `anthropic` SDK (current releases need Python 3.10+) and are not run by this repo. The lesson program imitates the API, so it needs no key and costs nothing.*
