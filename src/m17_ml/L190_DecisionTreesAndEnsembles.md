# L190 · Decision Trees and Ensembles

| | |
|---|---|
| **Module** | Machine Learning Foundations |
| **Level** | core |
| **Code** | [`L190_DecisionTreesAndEnsembles.py`](./L190_DecisionTreesAndEnsembles.py) · `./run.sh 190` |

---

## 1. The problem in plain words

A **decision tree** asks yes/no questions until it can answer. Easy to read, easy to overfit. Many trees together are one of the strongest tools for table data.

## 2. Growing a tree

At each node choose the question that leaves the two sides **purest**. Gini impurity: `2 p (1 − p)` for two classes, 0 when a side is all one class. Repeat on each side until pure or too deep.

## 3. Ensembles

| | Random forest (bagging) | Gradient boosting |
|---|---|---|
| Trees built | independently, on random samples | one after another, each fixing errors |
| Reduces | variance | bias |
| Tuning | forgiving | more sensitive |

XGBoost and LightGBM are the common boosting libraries.

## 4. Why use them

No feature scaling, mixed types, non-linear effects and interactions found automatically. On tabular data they often beat neural networks.

## 5. Traps

| Trap | Effect |
|---|---|
| Unlimited depth | memorises noise |
| Trusting built-in feature importance | biased towards many-valued features |
| Predicting outside the training range | trees cannot extrapolate |

## 6. Interview questions

**Q1. Why does averaging help?** Independent mistakes partly cancel.

**Q2. Why can one split not solve XOR?** It needs two questions in combination.

## 7. Cheat-sheet

> - Split for purity
> - Forest: parallel; boosting: sequential
> - Limit depth
> - **#1 trap:** one deep tree

## 8. Try it yourself

1. Limit the single tree to depth 3.
2. Add random feature choice to the forest.
