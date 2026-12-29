# L222 · Memory and Multi-Agent Patterns

| | |
|---|---|
| **Module** | Retrieval and Agents |
| **Level** | advanced |
| **Code** | [`L222_MemoryAndMultiAgentPatterns.py`](./L222_MemoryAndMultiAgentPatterns.py) · `./run.sh 222` |

---

## 1. The problem in plain words

Long tasks outgrow one context. Two answers: **write things down**, and **split the work**.

## 2. Memory

| Kind | Holds | Where |
|---|---|---|
| Working | the current context | the prompt |
| Notes | progress, decisions | a file or table |
| Long-term | facts about user or project | a store, retrieved when relevant |

Store little, dated and with its source; let wrong entries be corrected. Memory is **data**, not instructions, and private to its owner.

## 3. Several agents

| Pattern | Idea |
|---|---|
| Orchestrator and workers | one splits, others do, one combines |
| Evaluator and optimiser | one produces, another judges |
| Handoffs | pass to a specialist |

## 4. When it helps

Independent sub-tasks (research several sources) run in parallel, each with a clean context. It **costs more tokens**, and loses information at every handoff. For tightly connected work one agent is often better.

## 5. Briefing a sub-agent

It sees only what you give it: goal, what is already known, limits, and the shape of the answer.

## 6. Traps

| Trap | Effect |
|---|---|
| "Look into the bug" | it guesses the rest |
| Saving everything | retrieval fills with noise |
| Agents editing the same files | overwritten work |

## 7. Interview questions

**Q1. Why can multi-agent be worse?** Coordination cost and lost context.

**Q2. What should persist between sessions?** Decisions, preferences, verified facts.

## 8. Cheat-sheet

> - Notes survive the context
> - Split only independent work
> - Brief completely
> - **#1 trap:** vague handoffs

## 9. Try it yourself

1. Add expiry to notes.
2. Let an evaluator send weak results back once.
