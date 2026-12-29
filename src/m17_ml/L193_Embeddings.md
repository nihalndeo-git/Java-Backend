# L193 · Embeddings

| | |
|---|---|
| **Module** | Machine Learning Foundations |
| **Level** | core |
| **Code** | [`L193_Embeddings.py`](./L193_Embeddings.py) · `./run.sh 193` |

---

## 1. The problem in plain words

To a computer "cat" and "dog" are as different as "cat" and "tax". An **embedding** gives each item a list of numbers placed so that **similar things are close**.

## 2. Where the numbers come from

"You shall know a word by the company it keeps." Words used in similar contexts get similar vectors. Counting neighbours gives a crude version; neural networks learn compact, dense ones.

## 3. Comparing

Cosine similarity. For unit-length vectors it equals the dot product.

## 4. What gets embedded

Words and tokens (inside every language model), whole sentences and documents, images, products, users.

## 5. In real work

Semantic search, retrieval for RAG, recommendations, clustering, duplicate detection. Store vectors with their source and the **model name and version**.

## 6. Limits

Similar is not the same as **true** or **relevant**: "the door is open" and "the door is not open" can score very close. Exact codes and names are often better found by keyword search.

## 7. Traps

| Trap | Effect |
|---|---|
| Mixing two embedding models | the numbers are not comparable |
| Changing model without re-embedding | search silently degrades |
| A fixed similarity cut-off copied from elsewhere | wrong for your model |

## 8. Interview questions

**Q1. Sparse against dense?** One slot per word, mostly zeros, against a few hundred learned numbers.

**Q2. Why can embeddings match "car" with "automobile"?** Similar contexts, even with no shared letters.

## 9. Cheat-sheet

> - Meaning as position
> - Cosine to compare
> - One model per index
> - **#1 trap:** treating similarity as truth

## 10. Try it yourself

1. Find the nearest neighbour of every word.
2. Add a sentence with "not" and watch similarity barely move.
