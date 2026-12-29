# L187 · Logistic Regression and Classification

| | |
|---|---|
| **Module** | Machine Learning Foundations |
| **Level** | core |
| **Code** | [`L187_LogisticRegressionAndClassification.py`](./L187_LogisticRegressionAndClassification.py) · `./run.sh 187` |

---

## 1. The problem in plain words

Pass or fail, spam or not: you want a **probability** of a class. A straight line can give any number; squash it into 0 to 1.

## 2. The model

```
z = w·x + b
p = sigmoid(z) = 1 / (1 + e^−z)
```

`z` is called the **logit**. Predict "yes" when `p` is above a **threshold** that you choose.

## 3. The loss

**Log loss:** `−[y log p + (1 − y) log(1 − p)]`. Being confidently wrong costs enormously. Its gradient is simply `(p − y) × x`.

## 4. Many classes

**Softmax** turns a list of logits into probabilities summing to 1. A language model ends this way, over its whole vocabulary.

## 5. The boundary

It is a straight line (a plane in more dimensions). Curved patterns need extra features or another model.

## 6. In real work

Fast, small, explainable, often well calibrated: still a common production choice for scoring.

## 7. Traps

| Trap | Effect |
|---|---|
| Keeping the threshold at 0.5 by habit | wrong trade-off |
| Huge weights on separable data | overconfidence; regularise |
| Rare positives | the model can ignore them |

## 8. Interview questions

**Q1. Why is it called regression?** It regresses the log-odds; the use is classification.

**Q2. Why not squared error here?** Poor gradients when confidently wrong.

## 9. Cheat-sheet

> - Sigmoid for two classes, softmax for many
> - Log loss
> - Threshold is a business choice
> - **#1 trap:** assuming 0.5

## 10. Try it yourself

1. Add L2 regularisation.
2. Find the threshold with no false positives.
