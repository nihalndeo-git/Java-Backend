# L201 · Fine-Tuning and LoRA

| | |
|---|---|
| **Module** | How LLMs Work |
| **Level** | advanced |
| **Code** | [`L201_FineTuningAndLoRA.py`](./L201_FineTuningAndLoRA.py) · `./run.sh 201` |

---

## 1. The problem in plain words

You want the model to behave differently, but retraining billions of weights is costly. **LoRA** trains a small add-on.

## 2. Should you fine-tune at all?

| Need | Try |
|---|---|
| New or changing **facts** | retrieval (RAG) |
| Better instructions, format | prompting |
| Consistent style or narrow task at high volume | **fine-tuning** |

Fine-tuning needs good examples and an evaluation set, and must be redone when you change base model.

## 3. LoRA

Freeze the big matrix `W` (d × d). Learn two thin ones and add their product:

```
W' = W + B @ A        B: d × r,  A: r × d,  r small
```

Trainable weights drop from `d²` to `2 d r`. Adapters are small files you can swap. **QLoRA** also keeps the frozen base in 4-bit form to save memory.

## 4. In real work

Split the examples, compare against the prompted base model on the same test set, and check you did not make other behaviour worse.

## 5. Traps

| Trap | Effect |
|---|---|
| Fine-tuning to add knowledge | it still guesses, more confidently |
| Low-quality examples | faithfully learned |
| No baseline comparison | you cannot say it helped |

## 6. Interview questions

**Q1. Why does low rank work?** The change needed is often much simpler than the whole matrix.

**Q2. LoRA parameters for d=4096, r=8?** 65,536 against 16.8 million.

## 7. Cheat-sheet

> - Prompt, then retrieve, then tune
> - LoRA: `B @ A`, frozen base
> - Evaluate both
> - **#1 trap:** tuning for facts

## 8. Try it yourself

1. Try rank 2 on a rank-2 change.
2. List the evaluation cases you would need first.
