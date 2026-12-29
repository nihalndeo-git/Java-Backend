# L180 · NumPy and Vectorised Thinking

| | |
|---|---|
| **Module** | Python for AI |
| **Level** | core |
| **Code** | [`L180_NumPyAndVectorisedThinking.py`](./L180_NumPyAndVectorisedThinking.py) · `./run.sh 180` |

---

## 1. The problem in plain words

Python loops are slow for millions of numbers. **NumPy** keeps them in one compact block and runs the loop in compiled code.

## 2. Arrays

```python
import numpy as np

a = np.array([[1, 2, 3], [4, 5, 6]])
print(a.shape, a.dtype)
print(a * 10)
print(a.sum(axis=0), a.mean(axis=1))
print(a[a > 2])
```

**Vectorised** means operating on whole arrays. `axis=0` collapses rows, giving one value per column.

## 3. Broadcasting

Shapes are compared from the right; a size of 1 stretches.

```python
import numpy as np

x = np.array([[1.0, 2.0], [3.0, 4.0]])
print(x - x.mean(axis=0))          # (2,2) minus (2,)
print(np.arange(3).reshape(3, 1) + np.arange(4))   # (3,4)
```

## 4. The operation behind AI

```python
import numpy as np

docs = np.array([[1.0, 0.0], [0.6, 0.8], [0.0, 1.0]])
query = np.array([1.0, 0.0])
scores = docs @ query
print(np.argsort(-scores))
```

`@` is matrix multiplication. This is a similarity search.

## 5. Traps

| Trap | Effect |
|---|---|
| `*` expected to be matrix product | it is element by element |
| Slices are **views** | editing one changes the original |
| Integer dtype | silent overflow or truncation |
| `(n,)` against `(n,1)` | broadcasting gives an (n,n) result |

## 6. Interview questions

**Q1. Why is it fast?** Contiguous typed memory and compiled loops, often with SIMD.

**Q2. View against copy?** A slice views; fancy or boolean indexing copies.

## 7. Cheat-sheet

> - Check `.shape` first
> - No Python loops over elements
> - `@` for matrix product
> - **#1 trap:** accidental broadcasting

The program builds these ideas with plain lists, so it runs without NumPy.

## 8. Try it yourself

1. Normalise each row to length 1.
2. What shape is `(3,1) + (3,)`? *((3,3).)*
