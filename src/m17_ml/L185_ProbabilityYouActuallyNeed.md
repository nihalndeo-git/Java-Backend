# L185 · Probability You Actually Need

| | |
|---|---|
| **Module** | Machine Learning Foundations |
| **Level** | core |
| **Code** | [`L185_ProbabilityYouActuallyNeed.py`](./L185_ProbabilityYouActuallyNeed.py) · `./run.sh 185` |

---

## 1. The problem in plain words

Models do not say "yes"; they say "87% likely". Reading that correctly takes a little probability.

## 2. The essentials

| Idea | Meaning |
|---|---|
| P(A) | how often A happens |
| P(A \| B) | how often A happens **given** B |
| Independent | B tells nothing about A |
| Expectation | the long-run average |
| Distribution | probabilities over all outcomes, summing to 1 |

## 3. Bayes and the base rate

```
P(sick | positive) = P(positive | sick) × P(sick) / P(positive)
```

A disease affects 1%. The test catches 99% and wrongly flags 5%. A positive result means sick only about **17%** of the time: the healthy are so many that their false alarms swamp the true ones.

The same applies to fraud and anomaly alerts.

## 4. Logs

Multiplying many small probabilities underflows to zero. Add their **logarithms** instead. That is why losses are written with `log`.

## 5. In real work

A **calibrated** model is right 70% of the time when it says 70%. Check that before using the number to make decisions.

## 6. Traps

| Trap | Effect |
|---|---|
| Confusing P(A\|B) with P(B\|A) | badly wrong conclusions |
| Ignoring the base rate | alert floods |
| Assuming independence | overconfidence |
| Judging from a few samples | noise read as signal |

## 7. Interview questions

**Q1. Why the log in cross-entropy?** It turns products into sums and punishes confident mistakes hard.

**Q2. Expected value of a die?** 3.5.

## 8. Cheat-sheet

> - Condition carefully
> - Base rates dominate rare events
> - Sum logs
> - **#1 trap:** swapping the condition

## 9. Try it yourself

1. Redo the disease case with 10% prevalence.
2. Simulate two positive tests in a row, and say what you assumed.
