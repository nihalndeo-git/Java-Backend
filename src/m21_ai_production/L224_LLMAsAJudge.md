# L224 · LLM as a Judge

| | |
|---|---|
| **Module** | Evals and AI in Production |
| **Level** | advanced |
| **Code** | [`L224_LLMAsAJudge.py`](./L224_LLMAsAJudge.py) · `./run.sh 224` |

---

## 1. The problem in plain words

No regular expression can say whether an explanation is clear. A second model can **judge** it, if you treat the judge as something that itself needs testing.

## 2. A good judge prompt

- A **specific rubric**, one criterion at a time.
- The material needed to judge (question, sources, answer).
- A small set of verdicts (pass / fail, or 1 to 3).
- Reason first, then the verdict; structured output.

## 3. Known biases

| Bias | Counter |
|---|---|
| Position (prefers the first) | swap the order and require agreement |
| Length (prefers longer) | rubric ignores length |
| Own style | judge with care across models |
| Leniency | include clear failures |

## 4. Validate the judge

Have people label a sample. Measure agreement, especially **how many bad answers it passes**. Re-check when you change the judge's model or prompt.

## 5. In real work

A judge costs money and time: run code checks first and the judge on what remains. The thing being judged can contain text aimed at the judge; delimit it.

## 6. Traps

| Trap | Effect |
|---|---|
| "Rate quality 1 to 10" | noisy, meaningless numbers |
| Never compared with people | confident and wrong |
| Agreement measured only overall | missed failures hide |

## 7. Interview questions

**Q1. How can you trust a judge?** Only as far as it agrees with human labels on your data.

**Q2. Why reason before the verdict?** The verdict follows the analysis rather than justifying a guess.

## 8. Cheat-sheet

> - Narrow rubric
> - Swap positions
> - Calibrate on human labels
> - **#1 trap:** unvalidated judge

## 9. Try it yourself

1. Write a rubric for faithfulness.
2. Label twenty answers and measure agreement.
