# L189 · Precision, Recall and Other Metrics

| | |
|---|---|
| **Module** | Machine Learning Foundations |
| **Level** | core |
| **Code** | [`L189_PrecisionRecallAndOtherMetrics.py`](./L189_PrecisionRecallAndOtherMetrics.py) · `./run.sh 189` |

---

## 1. The problem in plain words

Fraud is 1% of payments. A model that always says "not fraud" is **99% accurate** and completely useless.

## 2. The confusion matrix

| | Predicted yes | Predicted no |
|---|---|---|
| **Actually yes** | true positive | false negative (missed) |
| **Actually no** | false positive (false alarm) | true negative |

## 3. The metrics

| Metric | Question |
|---|---|
| **Precision** = TP / (TP + FP) | when it says yes, is it right? |
| **Recall** = TP / (TP + FN) | how many real cases did it find? |
| F1 | the harmonic mean of the two |
| ROC AUC | how well are positives ranked above negatives? |
| PR AUC | better for rare positives |

## 4. The threshold

Raise it: fewer alarms, more misses. Lower it: the opposite. Choose from **costs**. Missing a cancer and annoying a shopper are not the same.

Regression uses MAE (average miss) or RMSE (punishes large misses).

## 5. In real work

Report per group (region, device, language): a good average can hide one group failing badly. Tie the metric to a business outcome.

## 6. Traps

| Trap | Effect |
|---|---|
| Accuracy on imbalanced data | looks excellent, finds nothing |
| F1 when costs are very unequal | wrong optimum |
| Comparing models on different test sets | meaningless |

## 7. Interview questions

**Q1. Spam filter: precision or recall?** Precision: losing real mail is worse.

**Q2. AUC 0.5?** No better than chance.

## 8. Cheat-sheet

> - Precision: trust in a yes
> - Recall: coverage of the real ones
> - Threshold = cost trade-off
> - **#1 trap:** accuracy

## 9. Try it yourself

1. Find the cheapest threshold if a miss costs 100 and an alarm 1.
2. Compute F1 for the program's middle threshold.
