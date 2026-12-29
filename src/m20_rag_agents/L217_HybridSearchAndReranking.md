# L217 · Hybrid Search and Reranking

| | |
|---|---|
| **Module** | Retrieval and Agents |
| **Level** | advanced |
| **Code** | [`L217_HybridSearchAndReranking.py`](./L217_HybridSearchAndReranking.py) · `./run.sh 217` |

---

## 1. The problem in plain words

Vector search understands meaning but fumbles exact strings like `ERR-4012`. Keyword search is the reverse. Use both, then order the results properly.

## 2. BM25

The standard keyword score: a term counts more if it is **rare** across documents, more when repeated (with diminishing returns), and long documents are discounted.

## 3. Combining

Scores from different systems are not comparable. **Reciprocal rank fusion** uses positions only:

```
score(doc) = Σ 1 / (60 + rank in each list)
```

## 4. Reranking

A **cross-encoder** (or a model) reads the query **and** a candidate together: much more accurate, too slow for everything. So retrieve about 50 cheaply, rerank, keep the best 5.

| Stage | Cost per document | Over |
|---|---|---|
| Keyword and vector | tiny | everything |
| Reranker | high | a few dozen |

## 5. In real work

OpenSearch and Elasticsearch do BM25 and vectors; PostgreSQL has full text search beside `pgvector`.

## 6. Traps

| Trap | Effect |
|---|---|
| Adding raw cosine and BM25 scores | one dominates |
| Reranking too few candidates | the right one was never seen |
| Never checking latency | the reranker doubles it |

## 7. Interview questions

**Q1. When does keyword win?** Names, codes, rare jargon.

**Q2. Why two stages?** Cheap recall first, expensive precision second.

## 8. Cheat-sheet

> - Hybrid = meaning + exact words
> - Fuse by rank
> - Rerank a short list
> - **#1 trap:** mixing score scales

## 9. Try it yourself

1. Change the constant 60 and see the effect.
2. Add a third ranker by date.
