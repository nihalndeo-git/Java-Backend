# L223 · Evals: Measuring LLM Systems

| | |
|---|---|
| **Module** | Evals and AI in Production |
| **Level** | core |
| **Code** | [`L223_EvalsMeasuringLLMSystems.py`](./L223_EvalsMeasuringLLMSystems.py) · `./run.sh 223` |

---

## 1. The problem in plain words

Model output varies, and "better" is a matter of degree. An **eval** is a test suite that gives a number you can compare.

## 2. The parts

**Cases** (input plus what good looks like) → **run** → **grade** → **score**.

| Grader | For |
|---|---|
| Code (exact, regex, schema, unit tests) | checkable outputs; cheap, stable |
| Model judge | open text (next lesson) |
| Person | the reference, and audits |

Use code wherever you can.

## 3. Good cases

Real inputs, edge cases, past failures, and both directions: when it **should** act and when it **should not**.

## 4. Randomness

Run each case several times and report a rate. With 20 cases, a few points of difference is noise; look at the individual cases.

## 5. In real work

Evals are your regression tests for prompts, models and tools. Run in CI, track over time with cost and latency. Keep a held-out set so you do not tune to the test.

## 6. Traps

| Trap | Effect |
|---|---|
| Only happy cases | 100% and broken in production |
| A grader never checked | you optimise its mistakes |
| One run per case | chasing noise |

## 7. Interview questions

**Q1. How do you choose between two prompts?** Same cases, several runs, per-case comparison.

**Q2. For a QA engineer, what is familiar?** Cases, assertions, regression; what is new is scoring rates instead of pass or fail.

## 8. Cheat-sheet

> - Build from real failures
> - Code graders first
> - Rates, not single runs
> - **#1 trap:** unchecked graders

## 9. Try it yourself

1. Add a case that should be refused.
2. Compute a confidence interval.
