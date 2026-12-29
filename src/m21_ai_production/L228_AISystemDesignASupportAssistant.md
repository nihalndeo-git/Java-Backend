# L228 · AI System Design: A Support Assistant

| | |
|---|---|
| **Module** | Evals and AI in Production |
| **Level** | advanced |
| **Code** | [`L228_AISystemDesignASupportAssistant.py`](./L228_AISystemDesignASupportAssistant.py) · `./run.sh 228` |

---

## 1. The question

"Design an assistant that answers customer questions about orders and policies."

## 2. Requirements first

Who uses it, what it may **do** (answer, or also cancel and refund?), volume, languages, latency, and the cost of a wrong answer. Assume: 100,000 questions a day, answers from policies and the user's orders, refunds need approval.

## 3. Numbers

About 1.2 a second on average, perhaps 10 at peak; 5 s each gives 50 in flight. At 3,000 input and 300 output tokens on Claude Opus 5.6 list prices, a question costs about $0.018, so about $1,800 a day before caching. That number drives the design.

## 4. Shape

```
client → API (auth, rate limit)
          → guard input → route
          → retrieve policies (permission filtered) + tools: order lookup
          → model (streamed) → guard output → client
          → log and sample for evals
      refund request → approval queue → person
```

## 5. The hard parts

- **Authorisation:** tools use the signed-in user's id, never one from the model.
- **Grounding:** cite policy; say when unsure; hand over to a person.
- **Injection:** order notes and reviews are untrusted.
- **Actions:** idempotent, approved, audited.

## 6. What breaks first

| Failure | Response |
|---|---|
| Model API limited or down | queue, simpler answer, human handover |
| Stale policy index | re-index on publish; show dates |
| Cost spike | caps per user, caching, alerts |
| Quality drift | sampled grading, eval set in CI |

## 7. Rollout

Eval set first → suggestions to human agents → small share of users → wider, watching resolution rate and escalations.

## 8. Interview questions

**Q1. How do you know it works?** Offline evals plus resolution and correction rates.

**Q2. Cut cost by half?** Cache the stable prefix, send less context, lower effort, then test a smaller model for easy questions.

## 9. Cheat-sheet

> - Ask what it may do
> - Permissions in code
> - Human path for risk
> - **#1 trap:** designing before measuring quality

## 10. Try it yourself

1. Add voice.
2. Redo the numbers for ten times the traffic.
