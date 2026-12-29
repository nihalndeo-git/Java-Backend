# L191 · A Neural Network From Scratch

| | |
|---|---|
| **Module** | Machine Learning Foundations |
| **Level** | advanced |
| **Code** | [`L191_ANeuralNetworkFromScratch.py`](./L191_ANeuralNetworkFromScratch.py) · `./run.sh 191` |

---

## 1. The problem in plain words

One line cannot separate XOR. Stack simple units with a **bend** between them and the network can draw almost any boundary.

## 2. A layer

```
h = tanh(W1 @ x + b1)        hidden layer
p = sigmoid(W2 · h + b2)     output
```

Without the non-linear **activation**, any number of layers collapses into one linear function.

| Activation | Note |
|---|---|
| sigmoid, tanh | flat at the ends, gradients vanish |
| **ReLU** `max(0, x)` | the common default |
| GELU | smooth relative, common in transformers |

## 3. Training

Forward pass → loss → **backward pass** (gradients, next lesson) → update. One pass over the data is an **epoch**.

Weights start **random**: identical weights would learn identical things for ever.

## 4. In real work

PyTorch writes the backward pass for you. Practical tools: mini-batches, the Adam optimiser, normalisation, dropout, and a GPU.

## 5. Traps

| Trap | Effect |
|---|---|
| All weights zero | hidden units never differ |
| Unscaled inputs | saturated activations |
| A large network for small tabular data | overfits, loses to boosting |

## 6. Interview questions

**Q1. Why non-linearity?** Composed linear maps are linear.

**Q2. What is a parameter?** A weight or bias learned from data. A hyperparameter (layers, rate) you choose.

## 7. Cheat-sheet

> - Linear, bend, repeat
> - Random start
> - Forward, loss, backward, step
> - **#1 trap:** no activation

## 8. Try it yourself

1. Use 2 hidden units and try several seeds.
2. Swap tanh for ReLU.
