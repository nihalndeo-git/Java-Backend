# L163 · Two-Phase Commit and Why to Avoid It

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | advanced |
| **Code** | [`L163_TwoPhaseCommitAndWhyToAvoidIt.java`](./L163_TwoPhaseCommitAndWhyToAvoidIt.java) · `./run.sh 163` |

---

## 1. The problem in plain words

One transaction across two databases: both commit or neither. **Two-phase commit** does it, at a price that usually is not worth paying.

## 2. The protocol

1. **Prepare:** the coordinator asks everyone "can you commit?". A yes is a promise: the data is saved durably and **locks are held**.
2. **Commit or abort:** all yes → commit; any no → abort.

## 3. Why it hurts

If the coordinator dies after participants voted yes, they are **in doubt**: they may not commit or abort on their own, and the locks stay until it returns. It is **blocking**.

Also: latency of two round trips plus disk writes, availability of every participant multiplied, and many brokers and APIs cannot take part.

## 4. Alternatives

| Need | Use |
|---|---|
| Database change + message | outbox |
| Multi-service business process | saga |
| It truly must be atomic | keep the data in one database |

## 5. In real backend work

XA/JTA exists in Java. Distributed databases run 2PC **over consensus groups**, so a coordinator is itself replicated and does not block the same way.

## 6. Traps

| Trap | Effect |
|---|---|
| "We will just use a distributed transaction" | stuck locks in an outage |
| Treating in-doubt as aborted | the two sides disagree |
| Confusing it with two-phase **locking** | unrelated concepts |

## 7. Interview questions

**Q1. 2PC against Raft?** 2PC: everyone must agree, for atomicity. Raft: a majority agrees, for replication.

**Q2. When is 2PC acceptable?** Few, reliable participants, short transactions, and an operator who can resolve in-doubt cases.

## 8. Cheat-sheet

> - Yes vote = promise + locks
> - Coordinator failure blocks
> - Prefer outbox or saga
> - **#1 trap:** ignoring the in-doubt state

## 9. Try it yourself

1. Add a coordinator log and recovery.
2. What does three-phase commit try to fix, and assume?
