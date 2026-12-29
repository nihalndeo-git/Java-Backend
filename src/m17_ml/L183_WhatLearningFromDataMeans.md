# L183 · What Learning From Data Means

| | |
|---|---|
| **Module** | Machine Learning Foundations |
| **Level** | basic |
| **Code** | [`L183_WhatLearningFromDataMeans.py`](./L183_WhatLearningFromDataMeans.py) · `./run.sh 183` |

---

## 1. The problem in plain words

Some rules are easy to write (`amount > 10,000`). "Is this email spam?" is not. **Machine learning** finds the rule from examples.

## 2. The pieces

| Piece | Meaning |
|---|---|
| Features | the inputs |
| Label | the answer you want |
| Model | a function with adjustable numbers |
| Loss | how wrong it is |
| Training | adjusting the numbers to lower the loss |
| Inference | using the trained model |

## 3. Kinds

**Supervised** (labelled examples: classification, regression), **unsupervised** (find structure: clustering), **self-supervised** (the data supplies the label: predict the next word), **reinforcement** (learn from rewards).

## 4. Generalising

The goal is good answers on **new** data. A model that memorises its training set scores 100% there and learns nothing. So data is held back for testing.

## 5. Always beat a baseline

"Predict the most common class" costs nothing. If your model barely beats it, it has not learned much.

## 6. In real work

Most effort goes into the data: collecting, cleaning and checking it matches what production will send. **Drift** means the world changed and the model did not.

## 7. Traps

| Trap | Effect |
|---|---|
| Testing on training data | a fantasy score |
| Labels that leak the answer | great offline, useless live |
| Biased examples | biased decisions |
| ML where a rule would do | cost and mystery for nothing |

## 8. Interview questions

**Q1. Classification against regression?** A category against a number.

**Q2. When would you not use ML?** Clear rules, no data, or every decision must be exactly explainable.

## 9. Cheat-sheet

> - Learn from examples, judge on new ones
> - Baseline first
> - Data quality beats model choice
> - **#1 trap:** memorisation

## 10. Try it yourself

1. Raise the label noise to 30% and predict the best possible score.
2. Name a feature that would leak the answer in a churn model.
