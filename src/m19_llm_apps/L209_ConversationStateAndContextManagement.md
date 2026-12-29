# L209 · Conversation State and Context Management

| | |
|---|---|
| **Module** | Building With LLMs |
| **Level** | advanced |
| **Code** | [`L209_ConversationStateAndContextManagement.py`](./L209_ConversationStateAndContextManagement.py) · `./run.sh 209` |

---

## 1. The problem in plain words

A chat or an agent keeps growing. Sooner or later it costs too much, gets slow or no longer fits, and old noise buries what matters.

## 2. What fills the window

System prompt, tool definitions, history, **tool results** (often the largest), documents, and the answer to come.

## 3. Techniques

| Technique | Idea |
|---|---|
| Trim | drop the oldest turns |
| **Summarise (compaction)** | replace old turns with a short note |
| Clear old tool results | keep the call, drop the bulk |
| Retrieve | keep material outside and fetch what is needed |
| External memory | write facts to a store and reload them |

The API offers server-side compaction and context editing for some models (beta); check the docs before building your own.

## 4. Keep in any summary

The goal, decisions and their reasons, constraints the user stated, open questions, exact identifiers.

## 5. A constraint with caching

Caching and replayed thinking depend on the earlier messages being **unchanged**. Append; when you compact, start a fresh history from the summary rather than editing the middle.

## 6. Traps

| Trap | Effect |
|---|---|
| Summary drops "never email the customer" | the rule is forgotten |
| Splitting a tool call from its result | API error |
| Compacting every turn | cache never hits |

## 7. Interview questions

**Q1. Where does long-term memory live?** In your storage, injected when relevant.

**Q2. What do you lose by summarising?** Detail; keep the originals retrievable.

## 8. Cheat-sheet

> - Append, then compact in one step
> - Keep constraints and ids
> - Tool output is the usual bloat
> - **#1 trap:** losing the user's rules

## 9. Try it yourself

1. Clear tool results older than two turns.
2. Test that a stated rule survives compaction.

*The snippets use the official `anthropic` SDK (current releases need Python 3.10+) and are not run by this repo. The lesson program imitates the API, so it needs no key and costs nothing.*
