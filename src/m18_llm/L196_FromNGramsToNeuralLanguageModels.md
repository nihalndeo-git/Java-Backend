# L196 · From N-grams to Neural Language Models

| | |
|---|---|
| **Module** | How LLMs Work |
| **Level** | core |
| **Code** | [`L196_FromNGramsToNeuralLanguageModels.py`](./L196_FromNGramsToNeuralLanguageModels.py) · `./run.sh 196` |

---

## 1. The problem in plain words

Predict the next word. The simplest method counts what followed before. Seeing why it fails explains why neural language models exist.

## 2. N-grams

A **bigram** model: `P(next | previous) = count(previous next) / count(previous)`. A trigram uses two words of history.

Problems: a pair never seen gets probability zero; longer history needs exponentially more data; "cat" teaches nothing about "dog".

**Smoothing** adds a small count to everything so nothing is impossible.

## 3. Measuring

**Perplexity** = `exp(average of −log P(actual next word))`. It reads as "the number of choices the model is effectively hesitating between". Lower is better.

## 4. The neural step

Give each word an **embedding**, feed the recent ones through a network, output a score per vocabulary word, apply softmax. Similar words now share what is learned. **Recurrent** networks carried a memory along the text; **transformers** let each word look at all earlier ones at once and train in parallel.

## 5. In real work

N-gram counts still make fast autocomplete and a sanity baseline.

## 6. Traps

| Trap | Effect |
|---|---|
| No smoothing | infinite perplexity from one unseen pair |
| Perplexity across different tokenisers | not comparable |
| Low perplexity read as "truthful" | it measures fluency |

## 7. Interview questions

**Q1. What is the training target of a language model?** The next token; the text itself is the label.

**Q2. Why did transformers replace RNNs?** Long-range links and parallel training.

## 8. Cheat-sheet

> - Count, then predict
> - Sparsity is the wall
> - Embeddings generalise
> - **#1 trap:** zero probabilities

## 9. Try it yourself

1. Add trigrams with fallback to bigrams.
2. Generate ten sentences and judge them.
