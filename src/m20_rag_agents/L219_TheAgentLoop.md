# L219 · The Agent Loop

| | |
|---|---|
| **Module** | Retrieval and Agents |
| **Level** | core |
| **Code** | [`L219_TheAgentLoop.py`](./L219_TheAgentLoop.py) · `./run.sh 219` |

---

## 1. The problem in plain words

Some tasks cannot be written as fixed steps: "find out why the nightly job failed". An **agent** is a model that chooses the next action, sees the result, and continues until done.

## 2. The loop

```
goal → model picks a tool → run it → result goes back → repeat → final answer
```

## 3. Workflow or agent

| | Workflow | Agent |
|---|---|---|
| Steps | fixed in code | chosen by the model |
| Predictability, cost | high, low | lower, higher |
| Use when | the path is known | the path depends on what is found |

Prefer the simplest thing that works. Much "agent" work is better as a workflow.

## 4. What makes it safe

Turn and cost **limits**, least-privilege tools, approval for irreversible actions, a way to stop it, and a full **trace** of every step.

## 5. What makes it good

Clear goal and success criterion, tools that return useful errors, a way to **check its own work** (run the tests), and notes it can reread on long tasks.

## 6. Traps

| Trap | Effect |
|---|---|
| No stop condition | loops and bills |
| Same failing call repeated | wasted budget |
| Believing "done" | verify the outcome |
| Errors swallowed by tools | it proceeds on nothing |

## 7. Interview questions

**Q1. Why do errors compound?** Each step builds on the last: 95% right per step is about 60% over ten.

**Q2. How do you test an agent?** On tasks with checkable end states, many runs each.

## 8. Cheat-sheet

> - Model decides, code bounds
> - Verify, do not trust "done"
> - Limit and log
> - **#1 trap:** agent where a script would do

## 9. Try it yourself

1. Add a cost budget.
2. Require approval before the restart tool.
