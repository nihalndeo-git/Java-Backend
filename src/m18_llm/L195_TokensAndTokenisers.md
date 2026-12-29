# L195 · Tokens and Tokenisers

| | |
|---|---|
| **Module** | How LLMs Work |
| **Level** | basic |
| **Code** | [`L195_TokensAndTokenisers.py`](./L195_TokensAndTokenisers.py) · `./run.sh 195` |

---

## 1. The problem in plain words

A model reads numbers, not text. A **tokeniser** cuts text into pieces and maps each to an id. You pay, and hit limits, **per token**.

## 2. Why not words or letters

Words: the vocabulary never ends and new words break it. Letters: sequences get very long. **Subwords** sit between: common words are one token, rare ones split.

## 3. Byte pair encoding (BPE)

Training: start with single characters (or bytes); repeatedly **merge the most frequent adjacent pair** into a new token. Encoding applies the learned merges in order.

## 4. Consequences you will meet

- English averages very roughly 4 characters per token; many other languages and code use more.
- A leading space is often part of the token.
- Counting letters in a word is hard for a model that sees chunks.
- Digits may be split oddly.
- Each model family has its **own** tokeniser: count with the provider's tool.

## 5. In real backend work

Estimate cost and check that a request fits **before** sending. Truncate on token counts, not characters. Never split a multi-byte character when chunking.

## 6. Traps

| Trap | Effect |
|---|---|
| Counting words or characters | wrong budgets |
| Using another model's tokeniser | wrong counts |
| Forgetting that output is billed too | surprise bills |

## 7. Interview questions

**Q1. Why subwords?** A bounded vocabulary that can still spell anything.

**Q2. Why are some languages more expensive?** Fewer of their sequences were merged, so more tokens per sentence.

## 8. Cheat-sheet

> - Token ≠ word
> - BPE: merge frequent pairs
> - Count with the right tokeniser
> - **#1 trap:** character-based limits

## 9. Try it yourself

1. Train with 50 merges and watch the token count fall.
2. Encode a word never seen in training.
