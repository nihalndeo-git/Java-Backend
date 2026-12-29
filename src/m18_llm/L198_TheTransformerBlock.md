# L198 · The Transformer Block

| | |
|---|---|
| **Module** | How LLMs Work |
| **Level** | advanced |
| **Code** | [`L198_TheTransformerBlock.py`](./L198_TheTransformerBlock.py) · `./run.sh 198` |

---

## 1. The problem in plain words

A transformer is one block repeated many times. Understand the block and you have the architecture.

## 2. The block

```
x = x + attention(norm(x))     # tokens exchange information
x = x + mlp(norm(x))           # each token thinks on its own
```

| Part | Job |
|---|---|
| Attention | move information **between** positions |
| MLP (feed forward) | transform **each** position |
| **Residual** (`x +`) | a direct path, so gradients survive depth |
| Layer norm | keep values in a stable range |

## 3. The whole model

Token ids → embeddings (plus position information) → N blocks → final norm → a score for every vocabulary token.

## 4. Size

Most parameters are in the MLPs and attention matrices. With width `d` and the usual `4d` MLP, a block has about `12 d²` weights.

## 5. Variants

**Decoder only** (the usual chat model), encoder only (classification, embeddings), encoder-decoder (translation).

## 6. Traps

| Trap | Effect |
|---|---|
| Thinking attention stores the knowledge | much of it is in the MLP weights |
| Ignoring the MLP cost | it is often the larger share |

## 7. Interview questions

**Q1. Why residual connections?** Without them deep stacks are very hard to train.

**Q2. What does doubling width do to parameters?** About four times.

## 8. Cheat-sheet

> - Attention mixes, MLP processes
> - Add and normalise
> - Repeat N times
> - **#1 trap:** forgetting the residual

## 9. Try it yourself

1. Count parameters for d=768 and 12 layers.
2. Remove the residual and watch the signal fade.
