# L214 · Approximate Nearest Neighbours: HNSW and IVF

| | |
|---|---|
| **Module** | Retrieval and Agents |
| **Level** | advanced |
| **Code** | [`L214_ApproximateNearestNeighboursHNSWAndIVF.py`](./L214_ApproximateNearestNeighboursHNSWAndIVF.py) · `./run.sh 214` |

---

## 1. The problem in plain words

Comparing a query with ten million vectors is too slow. **Approximate nearest neighbour** indexes look at a small part and accept missing a few.

## 2. IVF (inverted file)

Cluster the vectors. At query time search only the `nprobe` clusters whose centres are nearest. More probes: better recall, slower.

## 3. HNSW

A layered graph: each vector links to near neighbours; sparse upper layers make long jumps, the bottom layer refines. Search walks greedily towards the query, keeping a candidate list of size `ef`.

| | IVF | HNSW |
|---|---|---|
| Memory | lower | higher |
| Recall and speed | good | usually better |
| Build | needs training on data | incremental inserts |

**Product quantisation** compresses vectors to save memory, at some cost in accuracy.

## 4. Measure recall

**Recall@k** = share of the true top k that the index returns. Compute the truth with exact search on a sample, then tune.

## 5. In real work

Deletes and heavy filtering are the awkward cases: a very selective filter can leave a graph search with too few matches. Test with your real filters.

## 6. Traps

| Trap | Effect |
|---|---|
| Default settings, never measured | unknown misses |
| Training IVF on unrepresentative data | unbalanced clusters |
| Index larger than memory | latency collapses |

## 7. Interview questions

**Q1. Why is approximate acceptable?** Embedding similarity is itself approximate, and users see only a few results.

**Q2. Recall is low. What do you turn?** `nprobe` or `ef`, then build parameters.

## 8. Cheat-sheet

> - Trade recall for speed
> - IVF: probe clusters; HNSW: walk a graph
> - Measure against exact
> - **#1 trap:** never measuring

## 9. Try it yourself

1. Use 100 clusters instead of 30.
2. Add a filter matching 1% and see recall.
