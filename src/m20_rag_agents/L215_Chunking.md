# L215 · Chunking

| | |
|---|---|
| **Module** | Retrieval and Agents |
| **Level** | core |
| **Code** | [`L215_Chunking.py`](./L215_Chunking.py) · `./run.sh 215` |

---

## 1. The problem in plain words

A 50-page manual does not fit usefully in one vector. Cut it into **chunks**. How you cut decides what can be found.

## 2. Methods

| Method | Note |
|---|---|
| Fixed size with **overlap** | simple; may cut mid-thought |
| By structure (headings, paragraphs, functions) | keeps meaning together; usually best |
| Sentence window | match small, return the surroundings |
| Parent and child | search small chunks, send the parent section |

## 3. Size

Too small: lacks context ("it costs 5%": what does?). Too large: the vector blurs several topics and wastes prompt space. A few hundred tokens is a common starting point; **measure**.

## 4. Keep context with each chunk

Prepend the document title and heading path. Store source, page and date for citations and filtering.

## 5. The hard formats

PDFs with columns, tables and scans need proper extraction. Check what the text actually looks like before blaming the model.

## 6. Traps

| Trap | Effect |
|---|---|
| Splitting a table from its header | numbers without meaning |
| No overlap with fixed sizes | answers cut in two |
| Indexing navigation and footers | noise wins |
| Never reading your chunks | silent garbage |

## 7. Interview questions

**Q1. Why overlap?** So a sentence at a boundary is whole in at least one chunk.

**Q2. Retrieval is poor. First check?** Read the chunks.

## 8. Cheat-sheet

> - Follow the structure
> - Carry titles with chunks
> - Tune size by evaluation
> - **#1 trap:** bad extraction

## 9. Try it yourself

1. Chunk one of your own documents and read the result.
2. Add parent retrieval.
