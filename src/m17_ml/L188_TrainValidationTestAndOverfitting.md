# L188 · Train, Validation, Test and Overfitting

| | |
|---|---|
| **Module** | Machine Learning Foundations |
| **Level** | core |
| **Code** | [`L188_TrainValidationTestAndOverfitting.py`](./L188_TrainValidationTestAndOverfitting.py) · `./run.sh 188` |

---

## 1. The problem in plain words

A score on data the model has seen tells you nothing about tomorrow. Split the data, and know which part you are allowed to look at.

## 2. Three sets

| Set | Used for | Looked at |
|---|---|---|
| Train | fitting the weights | constantly |
| **Validation** | choosing settings | often |
| **Test** | the final honest score | **once** |

With little data, use **k-fold cross-validation**.

## 3. Under and over

| | Training error | New data |
|---|---|---|
| Underfit: too simple | high | high |
| Good | low | low |
| **Overfit**: too flexible | very low | high |

## 4. Remedies for overfitting

More data, a simpler model, **regularisation** (penalise large weights), dropout, early stopping.

## 5. Leakage

Information from the future or from the test set reaching training: scaling with statistics of all data, the same customer in both sets, a column filled in after the outcome. Split by **time** for anything that predicts the future.

## 6. Traps

| Trap | Effect |
|---|---|
| Tuning on the test set | it becomes a validation set |
| Random split of time series | peeking ahead |
| Duplicates across sets | inflated score |

## 7. Interview questions

**Q1. Bias against variance?** Error from too simple an assumption against sensitivity to the particular sample.

**Q2. 99% offline, 60% live. Why?** Suspect leakage, or production data differs.

## 8. Cheat-sheet

> - Train, tune, test once
> - Gap between train and validation = overfitting
> - Split by time or group when needed
> - **#1 trap:** leakage

## 9. Try it yourself

1. Implement 5-fold cross-validation.
2. Double the training data and watch k=1.
