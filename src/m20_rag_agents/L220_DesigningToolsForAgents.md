# L220 · Designing Tools for Agents

| | |
|---|---|
| **Module** | Retrieval and Agents |
| **Level** | core |
| **Code** | [`L220_DesigningToolsForAgents.py`](./L220_DesigningToolsForAgents.py) · `./run.sh 220` |

---

## 1. The problem in plain words

An agent is only as good as its tools. A tool is an interface for a reader that has nothing but the **name, description, parameters and result**.

## 2. Good practice

| Do | Instead of |
|---|---|
| `search_orders(customer_email)` | `query(sql)` |
| Say when to use it, and when not | a one-line description |
| Return the needed fields, readable | a raw 500-row dump |
| Errors that say how to fix it | `Error 3` |
| Paginate and truncate, and say so | silently cutting |

A few well-chosen tools beat many overlapping ones. Match a tool to a **task**, not to each endpoint.

## 3. Parameters

Use enums and clear names (`user_id`, not `id`). Do not make the model supply what code knows, such as the signed-in user.

## 4. Safety

Separate read from write. Make writes **idempotent** and offer a dry run. Check permissions in the tool.

## 5. In real work

Read transcripts: where the agent guesses or retries, the tool design is usually the cause. Then measure the change on the same tasks.

## 6. Traps

| Trap | Effect |
|---|---|
| Wrapping every REST endpoint | dozens of confusing tools |
| Huge results | context filled with noise |
| Two tools that sound alike | wrong choice |

## 7. Interview questions

**Q1. The model picks the wrong tool. Fix?** Names and descriptions first; merge or remove overlap.

**Q2. Why helpful errors?** They are the model's only way to recover.

## 8. Cheat-sheet

> - Design for the reader of the schema
> - Small, relevant results
> - Actionable errors
> - **#1 trap:** endpoint-per-tool

## 9. Try it yourself

1. Add a status filter as an enum.
2. Add a dry run to a delete tool.
