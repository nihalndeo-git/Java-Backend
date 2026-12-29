# L184 · Vectors, Matrices and Dot Products

| | |
|---|---|
| **Module** | Machine Learning Foundations |
| **Level** | basic |
| **Code** | [`L184_VectorsMatricesAndDotProducts.py`](./L184_VectorsMatricesAndDotProducts.py) · `./run.sh 184` |

---

## 1. The problem in plain words

To a model everything is a list of numbers. A little linear algebra describes nearly all it does with them.

## 2. The words

| Object | Example |
|---|---|
| Vector | `[0.2, 0.9, 0.1]`: one thing as features |
| Matrix | rows of vectors: many things, or a transformation |
| Shape | rows × columns |

## 3. Dot product

```
a · b = a1*b1 + a2*b2 + …
```

One number saying how much two vectors point the same way. **Cosine similarity** divides by the lengths, so only direction counts: 1 same, 0 unrelated, −1 opposite.

## 4. Matrix multiplication

`(m × n) @ (n × p) = (m × p)`: the inner sizes must match. Each output cell is one row dot one column.

A neural network layer is `output = activation(W @ x + b)`.

## 5. Why GPUs

The cells are independent, so thousands can be computed at once.

## 6. In real work

Recommendation and search are dot products between a query vector and item vectors. If vectors are already unit length, dot product and cosine are the same thing.

## 7. Traps

| Trap | Effect |
|---|---|
| `A @ B` assumed to equal `B @ A` | usually false |
| Comparing lengths-sensitive dot products | long vectors win |
| Shape mismatch | the most common error |

## 8. Interview questions

**Q1. What does a zero dot product mean?** Orthogonal: no shared direction.

**Q2. Cost of multiplying two n × n matrices the usual way?** O(n³).

## 9. Cheat-sheet

> - Dot = similarity
> - Inner dimensions match
> - Layer = matrix + shift + bend
> - **#1 trap:** ignoring shapes

## 10. Try it yourself

1. Write a transpose.
2. Show that two linear layers equal one. *(That is why activations are needed.)*
