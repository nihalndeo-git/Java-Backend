# L200 · How Models Are Trained: Pretraining to Preference Tuning

| | |
|---|---|
| **Module** | How LLMs Work |
| **Level** | core |
| **Code** | [`L200_HowModelsAreTrainedPretrainingToPreferenceTuning.py`](./L200_HowModelsAreTrainedPretrainingToPreferenceTuning.py) · `./run.sh 200` |

---

## 1. The problem in plain words

A model trained only to continue text will answer a question with more questions. Turning it into an assistant takes further stages.

## 2. The stages

| Stage | Data | Result |
|---|---|---|
| **Pretraining** | huge amounts of text, predict the next token | knowledge and language; the expensive part |
| **Supervised fine-tuning** | example conversations | follows instructions, has a format |
| **Preference tuning** | pairs of answers, one judged better | more helpful and safer behaviour |

Preference methods include RLHF (train a reward model, then reinforcement learning) and DPO (learn from pairs directly). Some training uses feedback from AI guided by written principles, and reasoning models are also rewarded for reaching verifiably correct results.

## 3. Consequences

- A **knowledge cutoff**: nothing after the data was collected.
- Preference training can favour agreeable or confident-sounding answers.
- Behaviour comes from training; your prompt steers it, within limits.

## 4. In real work

You use these stages' results. When the model lacks a fact, **give** it the fact. When behaviour is wrong, improve the prompt before thinking about training.

## 5. Traps

| Trap | Effect |
|---|---|
| Expecting recent events | invented or outdated answers |
| Treating a base model like a chat model | it just continues the text |

## 6. Interview questions

**Q1. Why is pretraining self-supervised?** The next token is its own label.

**Q2. What does a reward model learn?** To score answers the way raters ranked them.

## 7. Cheat-sheet

> - Pretrain, instruct, align
> - Cutoff means missing recent facts
> - Preferences shape behaviour
> - **#1 trap:** expecting the model to know your data

## 8. Try it yourself

1. Give raters who prefer long answers, and see what the scores learn.
2. What would you put in ten instruction examples?
