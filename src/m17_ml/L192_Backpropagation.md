# L192 · Backpropagation

| | |
|---|---|
| **Module** | Machine Learning Foundations |
| **Level** | advanced |
| **Code** | [`L192_Backpropagation.py`](./L192_Backpropagation.py) · `./run.sh 192` |

---

## 1. The problem in plain words

A network has millions of weights. For each you need: "if I nudge this, how does the loss change?" **Backpropagation** gets all of them in one backward sweep.

## 2. The chain rule

```
if  L depends on y, and y on x:   dL/dx = dL/dy × dy/dx
```

## 3. The method

1. Run forward, remembering each operation and its inputs.
2. Set `dL/dL = 1`.
3. Visit operations in reverse; each passes gradient to its inputs using its **local** derivative.
4. If a value is used twice, **add** the two contributions.

Local rules: `+` passes the gradient on; `×` multiplies it by the other input; `tanh` multiplies by `1 − out²`.

## 4. Why it matters

Nudging weights one at a time costs one forward pass **per weight**. Backprop costs about one backward pass for **all** of them.

## 5. Vanishing and exploding

Gradients are products along the path. Factors below 1 shrink to nothing; above 1 blow up. Remedies: ReLU or GELU, careful initialisation, **residual connections**, normalisation, gradient clipping.

## 6. Traps

| Trap | Effect |
|---|---|
| Forgetting to zero gradients | they accumulate across steps |
| `=` instead of `+=` | wrong when a value is reused |
| Trusting a hand-written gradient | check it numerically |

## 7. Interview questions

**Q1. Is backprop the optimiser?** No: it computes gradients; SGD or Adam uses them.

**Q2. Why store activations?** The backward pass needs them: training uses much more memory than inference.

## 8. Cheat-sheet

> - Forward remembers, backward multiplies
> - Sum over paths
> - Check gradients numerically
> - **#1 trap:** `=` for `+=`

## 9. Try it yourself

1. Add ReLU to the class.
2. Train one neuron with it.
