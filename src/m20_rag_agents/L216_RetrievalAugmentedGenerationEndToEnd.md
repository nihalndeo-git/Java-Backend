# L216 · Retrieval Augmented Generation End to End

| | |
|---|---|
| **Module** | Retrieval and Agents |
| **Level** | core |
| **Code** | [`L216_RetrievalAugmentedGenerationEndToEnd.py`](./L216_RetrievalAugmentedGenerationEndToEnd.py) · `./run.sh 216` |

---

## 1. The problem in plain words

The model does not know your documents. **Retrieval augmented generation** looks up the relevant passages and puts them in the prompt.

## 2. The steps

```
question → retrieve top chunks → build prompt with sources → generate → answer with citations
```

```python
def build(question, chunks):
    sources = "\n".join(f'<source id="{c["id"]}">{c["text"]}</source>' for c in chunks)
    return (f"{sources}\n\nAnswer only from these sources and cite their ids. "
            f"If they do not contain the answer, say so.\n\nQuestion: {question}")

print(build("What is the fee?", [{"id": "d1", "text": "The fee is 5%."}]))
```

## 3. Two places to fail

**Retrieval** did not find the passage, or **generation** ignored or distorted it. Log both and debug them separately.

## 4. Details that matter

- Follow-up questions ("and for Europe?") need rewriting into a full query first.
- Say nothing was found instead of guessing.
- Check cited ids exist.
- Apply the user's permissions at retrieval.
- Retrieved text is **untrusted**: it can carry injected instructions.

## 5. RAG or not

If all the material fits comfortably in the context, send it (with caching). RAG earns its complexity when it does not.

## 6. Traps

| Trap | Effect |
|---|---|
| Stale index | confident old answers |
| Too many chunks | cost and distraction |
| No "not found" path | invention |

## 7. Interview questions

**Q1. RAG against fine-tuning?** Facts that change and need citations: RAG. Behaviour and style: tuning.

**Q2. Answers are wrong. First step?** Look at what was retrieved.

## 8. Cheat-sheet

> - Retrieve, cite, allow "I don't know"
> - Debug the two halves apart
> - Permissions at retrieval
> - **#1 trap:** blaming the model for bad retrieval

## 9. Try it yourself

1. Add query rewriting from chat history.
2. Refuse to answer below a score.
