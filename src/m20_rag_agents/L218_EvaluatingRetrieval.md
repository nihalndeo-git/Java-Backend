# L218 · Evaluating Retrieval

| | |
|---|---|
| **Module** | Retrieval and Agents |
| **Level** | core |
| **Code** | [`L218_EvaluatingRetrieval.py`](./L218_EvaluatingRetrieval.py) · `./run.sh 218` |

---

## 1. The problem in plain words

"It seems to work" is not a measurement. Change the chunk size and did it improve? You need a test set and numbers.

## 2. The test set

Real questions, each with the chunks that **should** be found. Fifty good ones beat none; include hard and unanswerable ones. Add every production failure.

## 3. Metrics

| Metric | Question |
|---|---|
| **Recall@k** | how much of what was needed is in the top k |
| Precision@k | how much of the top k is useful |
| **MRR** | how high is the first right result (1 / rank) |
| nDCG | ranking quality with graded relevance |

For RAG, recall matters first: the model cannot use what it never saw.

## 4. Then the answers

**Faithfulness** (is each claim supported by the sources?), answer relevance, correctness. Judged by people or by a model you have checked against people.

## 5. In real work

Run it in CI for every change to chunking, model, prompt or index. Compare **per question**, not only the average: see what got worse.

## 6. Traps

| Trap | Effect |
|---|---|
| Test questions copied from document wording | flattering scores |
| Only the average | a whole category can break |
| Changing three things at once | unknown cause |

## 7. Interview questions

**Q1. Recall is high, answers poor?** Look at ranking, prompt and generation.

**Q2. How do you get labels?** People, from logs; model suggestions, checked by people.

## 8. Cheat-sheet

> - Build the set first
> - Recall, then precision and faithfulness
> - One change at a time
> - **#1 trap:** judging by demo

## 9. Try it yourself

1. Add nDCG.
2. Label ten questions for a document set you know.
