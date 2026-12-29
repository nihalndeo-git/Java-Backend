# L199 · Positions and Context Windows

| | |
|---|---|
| **Module** | How LLMs Work |
| **Level** | core |
| **Code** | [`L199_PositionsAndContextWindows.py`](./L199_PositionsAndContextWindows.py) · `./run.sh 199` |

---

## 1. The problem in plain words

Attention by itself does not know **order**: "dog bites man" and "man bites dog" look alike. And a model can only read so much at once.

## 2. Position information

| Method | Idea |
|---|---|
| Sinusoidal | add fixed waves of many frequencies |
| Learned | one vector per position |
| **Rotary (RoPE)** | rotate queries and keys by position, so scores depend on distance |

## 3. The context window

The most tokens one request can involve: **instructions, history, documents, tool results and the answer** together. The model remembers nothing between requests; you send what it should know.

## 4. Long contexts cost

More money and latency, and information can be used less reliably when buried in a huge prompt. Put instructions clearly and send what is relevant.

## 5. Managing it

- Trim or summarise old turns.
- Retrieve only the relevant passages.
- Reserve room for the answer.

## 6. Traps

| Trap | Effect |
|---|---|
| Filling the window with input | the answer is cut off |
| Silently dropping the system instructions when trimming | behaviour changes |
| Assuming the model remembers last week | it does not |

## 7. Interview questions

**Q1. Why can a model not just have infinite context?** Attention and memory costs grow with length.

**Q2. Chatbot memory: where is it?** In your application, re-sent or retrieved.

## 8. Cheat-sheet

> - Order must be added
> - Window = input + output
> - Stateless between calls
> - **#1 trap:** no room left for the reply

## 9. Try it yourself

1. Summarise dropped turns instead of discarding them.
2. Add rotary rotation to two-dimensional vectors.
