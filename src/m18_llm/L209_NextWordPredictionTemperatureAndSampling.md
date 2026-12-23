# L209 · Next-Word Prediction, Temperature and Sampling

| | |
|---|---|
| **Module** | How LLMs Work |
| **Level** | basic |
| **Asked in interviews** | often, for any role that touches AI |
| **Code** | [`L209_NextWordPredictionTemperatureAndSampling.py`](./L209_NextWordPredictionTemperatureAndSampling.py) · `./run.sh 209` |

*You can read this one out of order. It needs no earlier AI lesson.*

---

## 1. The problem in plain words

A language model does one thing: given the text so far, it gives a **score to every possible next token** (a token is a word or piece of a word). It does not write a sentence. Something else must pick one token, add it to the text, and ask again.

```
"The build failed because the"
        │ model
        ▼
  test 4.0   server 3.0   network 2.0   database 1.0   banana -3.0     (logits)
        │ selection   ← this lesson
        ▼
"The build failed because the test"  → ask the model again → ...
```

The same model can be dull and predictable or varied and strange depending only on how you pick.

---

## 2. Mental model

A raffle. Each word gets tickets according to its score. **Temperature** changes how unevenly the tickets are shared out; **top-k** and **top-p** throw some people out of the draw before it happens.

---

## 3. Under the hood

### 3.1 Logits to probabilities: softmax
Logits are any real numbers. Softmax turns them into probabilities:

```
p(i) = exp(z_i) / Σ exp(z_j)
```

`exp` makes everything positive and turns **differences** into **ratios**: a score 1 point higher means about 2.7 times the probability.

Worked example with `test=4, server=3, network=2, database=1, banana=-3`:

| word | z | exp(z) | probability |
|---|---|---|---|
| test | 4 | 54.60 | 64.4% |
| server | 3 | 20.09 | 23.7% |
| network | 2 | 7.39 | 8.7% |
| database | 1 | 2.72 | 3.2% |
| banana | -3 | 0.05 | 0.06% |
| **total** | | 84.84 | 100% |

### 3.2 Temperature
Divide every logit by T **before** softmax: `p(i) = exp(z_i / T) / Σ exp(z_j / T)`.

| T | Effect on the gaps | Result |
|---|---|---|
| → 0 | enormous | the top word takes everything |
| 0.5 | doubled | sharper |
| 1 | unchanged | the model's own distribution |
| 2 | halved | flatter, rarer words appear |
| → ∞ | vanish | every word equally likely |

The **order** of words never changes. T = 0 cannot be computed by the formula (division by zero), so implementations treat it as "always take the top" (**greedy**).

### 3.3 Cutting the tail
A real model has on the order of a hundred thousand tokens. Each unlikely one is rare, but **together** they can hold real probability, and one bad pick derails the text.

- **top-k:** keep the k most likely. Simple, but k = 40 is too many when the model is sure and maybe too few when it is not.
- **top-p (nucleus):** keep the smallest group of top words that reaches probability p. It adapts to how sure the model is.

---

## 4. The journey: from formula to something usable

| Step | Code | Problem it solves | What is still wrong |
|---|---|---|---|
| Naive | `naive_softmax` | turns scores into probabilities | `exp(1000)` overflows |
| Stable | `softmax` | subtract the max first | one fixed behaviour |
| Temperature | `softmax(z, T)` | control variety | nonsense still possible |
| top-k / top-p | filters | removes the tail | still says nothing about truth |

Why subtracting the max is allowed:

```
exp(z_i - m) / Σ exp(z_j - m) = [exp(z_i)·exp(-m)] / [exp(-m)·Σ exp(z_j)] = original
```

---

## 5. Watch it happen

Run `./run.sh 209`. Predict first:

1. At T = 2, is "banana" more or less likely than at T = 1?
2. Does temperature ever make "server" the top word?
3. How many words does top-p 0.9 keep when the model is very sure?

The end of the program trains a **bigram model**: it only counts which word follows which in four sentences. Real models replace that counting table with a neural network that looks at thousands of tokens of context, but the loop (score, pick, append, repeat) is the same.

---

## 6. Traps and myths

| Myth | Truth |
|---|---|
| "Temperature 0 makes the model correct" | It makes it pick the most likely token, which can be confidently wrong |
| "Temperature 0 is fully deterministic" | Hosted models can still differ between calls, because of batching and floating-point order |
| "Higher temperature means more intelligent or creative" | Only more varied |
| "The model picks the word" | The model scores; the **sampler** picks |
| "Set temperature and top-p both high and tune" | They interact; change one at a time and measure |

**Current APIs:** many hosted APIs expose `temperature` and `top_p`, but some have removed them. Anthropic's newest Claude models reject these settings, and you steer them with the prompt instead. Check the documentation of the model you call.

---

## 7. In a real backend

- Extraction, classification, code: low variety.
- Brainstorming, several alternative drafts: more variety.
- **Tests of LLM features must not expect an exact string.** Check properties instead: valid JSON, the required fields, the right category (module 21).

---

## 8. Interview questions

**Q1. What does an LLM output?**
A score (logit) for every token in its vocabulary, for the next position.

**Q2. What does temperature do?**
Divides the logits before softmax. Below 1 sharpens the distribution, above 1 flattens it; the ranking is unchanged.

**Q3. top-k against top-p?**
top-k keeps a fixed number of candidates; top-p keeps however many are needed to cover probability p.

**Q4. Why subtract the maximum in softmax?**
To avoid overflow. It does not change the result.

**Q5. Why can the same prompt give different answers?**
Sampling is random, and serving systems add small numerical differences even with greedy choice.

**Q6. Does greedy decoding give the most probable sentence?**
No. Each step is locally best; a sentence starting with a less likely word can be more probable overall. Beam search keeps several candidates for this reason.

---

## 9. Cheat-sheet

> - Model → logits → (÷T) → softmax → filter (top-k/top-p) → sample → append → repeat
> - Low T: predictable. High T: varied
> - top-p adapts, top-k does not
> - Subtract the max before `exp`
> - **#1 trap:** thinking low temperature means true

---

## 10. Try it yourself

1. By hand, softmax of `[2, 1, 0]`. *(About 66.5%, 24.5%, 9.0%.)*
2. Set the temperature to 0.01 and to 100 and print both. Explain what you see.
3. Add a "repetition penalty": lower the logit of words already used. Which failure does it address?
4. Build a **trigram** model (two words of context). Why does the text become more sensible, and also more likely to copy the corpus? *(More context constrains the choice; with little data most two-word contexts have only one follower.)*
