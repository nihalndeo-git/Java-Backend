# L186 · Linear Regression and Gradient Descent

| | |
|---|---|
| **Module** | Machine Learning Foundations |
| **Level** | core |
| **Code** | [`L186_LinearRegressionAndGradientDescent.py`](./L186_LinearRegressionAndGradientDescent.py) · `./run.sh 186` |

---

## 1. The problem in plain words

Predict a number, such as price from size. Fit the best straight line, and learn the method that trains almost every model: **gradient descent**.

## 2. The model and the loss

```
prediction = w * x + b
loss = average of (prediction − actual)²
```

## 3. Gradient descent

The gradient says which way the loss rises. Step the other way:

```
w = w − learning_rate × dL/dw
b = b − learning_rate × dL/db
```

For this loss: `dL/dw = average(2 × error × x)` and `dL/db = average(2 × error)`.

## 4. The learning rate

Too small: very slow. Too large: it overshoots and **diverges**. **Scaling features** to similar ranges makes a good rate much easier to find.

**Batch** uses all data per step; **stochastic** one example; **mini-batch**, the usual choice, a few dozen or more.

## 5. In real work

Linear regression has an exact formula, but it is a strong, explainable baseline. Deep learning is this same loop with far more weights.

## 6. Traps

| Trap | Effect |
|---|---|
| Unscaled features | zigzagging, slow training |
| Outliers with squared error | they pull the line |
| Extrapolating far outside the data | nonsense |

## 7. Interview questions

**Q1. Why square the error?** Signs cannot cancel, big misses cost more, and it is smooth.

**Q2. What does `w` mean?** Change in prediction per unit of `x`, other things equal.

## 8. Cheat-sheet

> - Predict, measure, step downhill
> - Scale inputs
> - Watch the loss curve
> - **#1 trap:** learning rate too high

## 9. Try it yourself

1. Use mini-batches of 10.
2. Add an outlier and compare squared with absolute error.
