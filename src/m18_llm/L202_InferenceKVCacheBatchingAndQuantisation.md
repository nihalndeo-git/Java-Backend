# L202 · Inference: KV Cache, Batching and Quantisation

| | |
|---|---|
| **Module** | How LLMs Work |
| **Level** | advanced |
| **Code** | [`L202_InferenceKVCacheBatchingAndQuantisation.py`](./L202_InferenceKVCacheBatchingAndQuantisation.py) · `./run.sh 202` |

---

## 1. The problem in plain words

Training happens once; **inference** happens on every request. Making it fast and cheap is most of the engineering.

## 2. Two phases

**Prefill:** read the whole prompt at once (parallel). **Decode:** produce tokens one at a time. So time to first token depends on the prompt, and the rest on output length.

## 3. KV cache

Each new token needs the keys and values of all earlier ones. Keep them instead of recomputing. It trades **memory** for time, and that memory limits how many requests fit.

## 4. Batching

A GPU is wasted on one request. **Continuous batching** lets requests join and leave the batch at each step, raising throughput.

## 5. Quantisation

Store weights in 8 or 4 bits instead of 16: less memory and faster, with some loss of quality that you must **measure**.

Also: **speculative decoding** (a small model drafts, the big one verifies), prefix caching of shared prompts, distillation.

## 6. In real backend work

Stream tokens to the user. Track time to first token and tokens per second separately. Set `max_tokens`.

## 7. Traps

| Trap | Effect |
|---|---|
| Very large batches | great throughput, bad latency |
| Quantising without evaluating | silent quality loss |
| Changing the start of a shared prompt | prefix cache misses |

## 8. Interview questions

**Q1. Why is output usually priced above input?** Decoding is sequential and harder to batch well.

**Q2. What limits concurrent users on a GPU?** Often KV cache memory.

## 9. Cheat-sheet

> - Prefill, then decode
> - Cache keys and values
> - Batch continuously
> - **#1 trap:** optimising throughput only

## 10. Try it yourself

1. Quantise to 4 bits and compare the error.
2. Estimate memory for a 7 billion parameter model at 16 and 8 bits. *(14 GB, 7 GB.)*
