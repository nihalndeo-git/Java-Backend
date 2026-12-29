# L172 · Deployment Strategies

| | |
|---|---|
| **Module** | Testing, DevOps and Observability |
| **Level** | core |
| **Code** | [`L172_DeploymentStrategies.java`](./L172_DeploymentStrategies.java) · `./run.sh 172` |

---

## 1. The problem in plain words

Replacing a running service is the riskiest ordinary thing you do. The strategy decides how many users meet a bad version, and how fast you can go back.

## 2. Strategies

| Strategy | How | Cost | Rollback |
|---|---|---|---|
| Recreate | stop old, start new | downtime | redeploy |
| **Rolling** | replace a few at a time | little extra | roll back gradually |
| **Blue-green** | full second environment, switch traffic | double capacity | instant |
| **Canary** | a small share first, then grow | needs good metrics | fast |
| Shadow | copy traffic, discard replies | double load | nothing to undo |

## 3. Compatibility is the price

In rolling and canary, **old and new run together**. APIs, messages, caches and the database schema must work with both.

## 4. In real backend work

Canary with an automatic gate: compare error rate and latency of the new version with the old, and stop by itself. Send the same user to the same version (hash of user id).

## 5. Traps

| Trap | Effect |
|---|---|
| Canary too small or too short | no signal |
| Destructive migration during rollout | old pods crash; no rollback |
| Watching only errors | wrong results go unnoticed |
| Shadow traffic that writes | real side effects twice |

## 6. Interview questions

**Q1. Blue-green against canary?** All at once with instant return, against gradual exposure.

**Q2. How do you roll back a schema change?** Avoid needing to: expand, deploy, contract later.

## 7. Cheat-sheet

> - Two versions must coexist
> - Automate the gate
> - Schema: expand then contract
> - **#1 trap:** irreversible step early

## 8. Try it yourself

1. Add latency to the gate.
2. How many users see a fault at 1% canary with 100,000 active? *(About 1,000.)*
