# L226 · Monitoring AI Systems

| | |
|---|---|
| **Module** | Evals and AI in Production |
| **Level** | core |
| **Code** | [`L226_MonitoringAISystems.py`](./L226_MonitoringAISystems.py) · `./run.sh 226` |

---

## 1. The problem in plain words

An AI feature can return `200 OK` all day while its answers get worse. Ordinary monitoring will not notice.

## 2. Watch four things

| Area | Signals |
|---|---|
| Health | errors, latency, time to first token, rate limits |
| Cost | tokens in, cached, out; per feature and tenant |
| Behaviour | refusals, cut-offs, format failures, tool errors, turns per task |
| **Quality** | user feedback, sampled grading, escalations, retries |

## 3. Log enough to replay

Request id, model, **prompt version**, retrieved ids, tool calls, output, usage. Redact personal data, restrict access and set retention.

## 4. Drift

Inputs change (new product, new language), the model or a dependency changes, documents go stale. Track the mix of inputs and compare score by week.

## 5. Close the loop

Failures found → labelled → added to the eval set → fixed → verified.

## 6. In real work

Alert on changes against a baseline: a doubled refusal rate is news even with no errors. Roll out prompt and model changes by canary.

## 7. Traps

| Trap | Effect |
|---|---|
| No prompt version in logs | cannot tell what caused it |
| Averages only | one tenant or language broken |
| Thumbs as the only signal | few people click |

## 8. Interview questions

**Q1. Quality dropped and nothing was deployed. Causes?** New input mix, stale data, a changed upstream.

**Q2. What would you page on?** Errors, latency, cost spikes; quality usually opens a ticket.

## 9. Cheat-sheet

> - Status codes are not quality
> - Log version and ids
> - Segment the numbers
> - **#1 trap:** no feedback path

## 10. Try it yourself

1. Add cost per tenant.
2. Alert on a doubled cut-off rate.
