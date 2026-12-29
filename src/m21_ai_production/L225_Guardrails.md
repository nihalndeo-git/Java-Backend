# L225 · Guardrails

| | |
|---|---|
| **Module** | Evals and AI in Production |
| **Level** | core |
| **Code** | [`L225_Guardrails.py`](./L225_Guardrails.py) · `./run.sh 225` |

---

## 1. The problem in plain words

A prompt asks the model to behave. **Guardrails** are code around it that checks, whether or not it did.

## 2. Where they go

| Stage | Examples |
|---|---|
| Input | length limit, rate limit, topic or abuse check, remove secrets |
| Retrieval and tools | permissions, allow-lists, approval |
| Output | schema, redaction, fact or policy check, link allow-list |
| Around | spend caps, kill switch, logging |

## 3. Deterministic first

A rule that can be coded should be. Use a model classifier for judgments, and measure its **false positives** too: blocking good users is a failure.

## 4. Fail how?

Decide per check: block, redact, ask a person, or log only. If the checker is down, decide between open and closed.

## 5. In real work

Start in log-only mode, read what would have been blocked, then enforce. Version the rules and test them like any code.

## 6. Traps

| Trap | Effect |
|---|---|
| A blocklist of words | trivially rephrased, blocks innocents |
| Checking only input | bad output passes |
| Checking a stream after showing it | too late |
| No logs of blocks | cannot tune |

## 7. Interview questions

**Q1. Guardrail against alignment?** External enforcement you control, against trained behaviour.

**Q2. Cost of an extra model check?** Latency and money; run cheap rules first.

## 8. Cheat-sheet

> - Check in and out
> - Code before models
> - Measure both error kinds
> - **#1 trap:** trusting the prompt

## 9. Try it yourself

1. Add an email redactor.
2. Run a rule in log-only mode and count hits.
