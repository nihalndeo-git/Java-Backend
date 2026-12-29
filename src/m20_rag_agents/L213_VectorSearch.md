# L213 · Vector Search

| | |
|---|---|
| **Module** | Retrieval and Agents |
| **Level** | core |
| **Code** | [`L213_VectorSearch.py`](./L213_VectorSearch.py) · `./run.sh 213` |

---

## 1. The problem in plain words

"How do I get my money back?" should find a page titled "Refund policy", which shares none of those words. **Vector search** finds by meaning.

## 2. The pipeline

Offline: documents → chunks → **embedding model** → vectors stored with the text and metadata.
Online: query → same model → vector → **nearest** stored vectors.

## 3. Distance

Cosine similarity, dot product or Euclidean. For unit-length vectors all three rank the same way. Use what the embedding model recommends.

## 4. Exact search

Compare with every vector: O(n × d). Perfectly accurate and fine up to perhaps hundreds of thousands. Beyond that use an index (next lesson).

## 5. In real backend work

Often you already have the database: PostgreSQL with `pgvector`:

```sql
SELECT id, body FROM chunk
WHERE tenant_id = 7
ORDER BY embedding <=> :query_vector
LIMIT 5;
```

**Filter by permission in the query**, never after: otherwise private text can leak or results come back empty.

## 6. Traps

| Trap | Effect |
|---|---|
| Different models for documents and queries | meaningless scores |
| Filtering after taking the top k | fewer than k, or none |
| Expecting exact codes to match | use keyword search as well |
| Forgetting to delete vectors with their documents | deleted content still answers |

## 7. Interview questions

**Q1. Do you need a vector database?** Not necessarily; decide by scale, filtering and operations.

**Q2. You change embedding model. What now?** Re-embed everything, build the new index beside the old, then switch.

## 8. Cheat-sheet

> - Same model both sides
> - Filter first
> - Exact until it is too slow
> - **#1 trap:** post-filtering

## 9. Try it yourself

1. Add a minimum score.
2. Time the search at 10 times the size.
