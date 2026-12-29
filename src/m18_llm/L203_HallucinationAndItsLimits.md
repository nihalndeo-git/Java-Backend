# L203 · Hallucination and Its Limits

| | |
|---|---|
| **Module** | How LLMs Work |
| **Level** | core |
| **Code** | [`L203_HallucinationAndItsLimits.py`](./L203_HallucinationAndItsLimits.py) · `./run.sh 203` |

---

## 1. The problem in plain words

A model can state something false, fluently and with no sign of doubt. It was trained to produce **likely** text, and likely is not the same as true.

## 2. When it is worse

Obscure or recent facts, exact numbers, quotes, citations, names of functions or packages, and questions that assume something false.

## 3. What reduces it

| Technique | Why it helps |
|---|---|
| **Grounding** with retrieved sources | the answer is in the context |
| "Say you do not know" | permission to decline |
| Ask for quotes or citations, then **check them** | verifiable claims |
| Tools for arithmetic, data, search | no guessing |
| Verify output in code | schema, lookups, tests |

None of these removes it. Design so that a wrong answer is caught or cheap.

## 4. In real backend work

Never let unchecked model output move money, delete data or give medical or legal certainty. Check that cited ids exist. Keep a person in the loop where errors are costly. Measure the rate on your own questions.

## 5. Traps

| Trap | Effect |
|---|---|
| Trusting a citation because it looks right | invented references |
| Installing a suggested package unchecked | it may not exist, or be a trap |
| Temperature 0 as a cure | consistent, still wrong |

## 6. Interview questions

**Q1. Can it be eliminated?** Not by prompting alone; reduce and verify.

**Q2. How do you measure it for a RAG bot?** Check whether each claim is supported by the retrieved text.

## 7. Cheat-sheet

> - Fluent ≠ true
> - Ground, allow "I don't know", verify
> - Check every reference
> - **#1 trap:** confidence read as accuracy

## 8. Try it yourself

1. Add a minimum count before the program answers.
2. List three checks for a model that writes SQL.
