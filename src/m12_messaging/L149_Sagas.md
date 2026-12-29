# L149 · Sagas

| | |
|---|---|
| **Module** | Messaging and Async Processing |
| **Level** | advanced |
| **Code** | [`L149_Sagas.java`](./L149_Sagas.java) · `./run.sh 149` |

---

## 1. The problem in plain words

An order touches payment, stock and shipping, each with its own database. No single transaction covers them. A **saga** is a sequence of local transactions, and on failure it runs **compensations** for the ones already done.

## 2. Compensation is not rollback

A refund is a new event; the charge did happen. Some steps cannot be undone (an email was sent), so order the steps: reversible ones first, then the **pivot** (the point of no return), then steps that are retried until they succeed.

## 3. Two styles

| | Orchestration | Choreography |
|---|---|---|
| Who decides | a coordinator calls each step | services react to events |
| Visibility | one place to read and monitor | flow spread across services |
| Coupling | the coordinator knows all | loose, but cycles can hide |

Use orchestration once there are more than a few steps.

## 4. What you lose: isolation

Other requests can see half-finished state. Mark records `PENDING`, and re-check before acting.

## 5. In real backend work

Persist the saga's state so it resumes after a crash; steps and compensations must be idempotent; publish with an outbox. Workflow engines such as Temporal do the bookkeeping.

## 6. Traps

| Trap | Effect |
|---|---|
| Compensation that can fail for good | stuck money; alert a human |
| State only in memory | a restart abandons sagas |
| Compensating in the wrong order | new inconsistencies |

## 7. Interview questions

**Q1. Saga against 2PC?** Saga: available, eventually consistent. 2PC: atomic, but blocks and couples.

**Q2. A compensation fails?** Retry with backoff; then dead-letter and intervene.

## 8. Cheat-sheet

> - Local commits + compensations
> - Undo in reverse
> - No isolation: use pending states
> - **#1 trap:** assuming undo is free

## 9. Try it yourself

1. Add retries after the pivot.
2. Persist the progress and resume halfway.
