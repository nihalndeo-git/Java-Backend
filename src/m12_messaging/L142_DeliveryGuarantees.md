# L142 · Delivery Guarantees

| | |
|---|---|
| **Module** | Messaging and Async Processing |
| **Level** | core |
| **Code** | [`L142_DeliveryGuarantees.java`](./L142_DeliveryGuarantees.java) · `./run.sh 142` |

---

## 1. The problem in plain words

The network can lose a message, or lose only the **reply**. The sender cannot tell these apart. That forces a choice.

## 2. Three guarantees

| Guarantee | How | Failure looks like |
|---|---|---|
| **At most once** | do not retry; commit before processing | lost messages |
| **At least once** | retry; commit after processing | duplicates |
| **Exactly once** | at least once **plus** deduplication or a shared transaction | none, within its boundary |

## 3. Where the gap is

A consumer processes, then acknowledges. It can crash between the two, so the broker delivers again. Swap the order and the crash loses the message instead.

## 4. Both ends matter

- **Producer:** wait for the broker's acknowledgement (Kafka `acks=all`), retry, and let the idempotent producer drop repeats.
- **Consumer:** acknowledge **after** the work, and make the work idempotent.

Kafka's exactly-once covers reading from Kafka, writing to Kafka and committing offsets in one transaction. It does **not** cover your database or an email.

## 5. In real backend work

Choose at-least-once and design handlers that are safe to repeat. At-most-once suits data where a gap is harmless, such as some metrics.

## 6. Traps

| Trap | Effect |
|---|---|
| Auto-commit on a timer with async processing | offsets move past unfinished work |
| "The broker does exactly once" | duplicates charge customers |
| Retrying a non-idempotent call | repeated side effects |

## 7. Interview questions

**Q1. Why is exactly-once delivery impossible over a lossy link?** The sender cannot know whether a lost reply meant the message arrived.

**Q2. What do people mean by it then?** Exactly-once **effect**.

## 8. Cheat-sheet

> - Ack after work: duplicates · Ack before: loss
> - At least once + idempotent
> - Guarantees stop at system boundaries
> - **#1 trap:** trusting the label

## 9. Try it yourself

1. Crash at a different message in the program and predict the counts.
2. What does a two-phase commit add, and cost?
