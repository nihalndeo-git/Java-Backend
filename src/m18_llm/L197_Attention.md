# L197 · Attention

| | |
|---|---|
| **Module** | How LLMs Work |
| **Level** | advanced |
| **Code** | [`L197_Attention.py`](./L197_Attention.py) · `./run.sh 197` |

---

## 1. The problem in plain words

In "the trophy did not fit in the case because **it** was too big", what is "it"? To answer, a word must look at other words. **Attention** is how.

## 2. Query, key, value

Each token makes three vectors:

| Vector | Role |
|---|---|
| Query | what I am looking for |
| Key | what I contain |
| Value | what I pass on if chosen |

```
weights = softmax(Q · Kᵀ / √d)
output  = weights · V
```

A soft dictionary lookup: every value is mixed in, weighted by how well its key matches.

The division by √d stops large dot products making softmax nearly one-hot.

## 3. Causal mask

When predicting text, a token may look only at itself and earlier ones. Future scores are set to −∞ before softmax.

## 4. Multi-head

Several attentions in parallel, each free to track a different relation, then combined.

## 5. Cost

Every token with every token: **O(n²)** in sequence length. That is why long context is expensive and why so much work goes into efficient attention.

## 6. Traps

| Trap | Effect |
|---|---|
| Mask missing in training | the model peeks at the answer |
| Reading attention weights as an explanation | suggestive, not proof |

## 7. Interview questions

**Q1. Self against cross attention?** Keys and values from the same sequence, or from another.

**Q2. Where is the learning?** In the matrices that make Q, K and V.

## 8. Cheat-sheet

> - Match query to keys, mix values
> - Scale by √d
> - Mask the future
> - **#1 trap:** forgetting the quadratic cost

## 9. Try it yourself

1. Add a second head.
2. Count operations for 1,000 and 2,000 tokens.
