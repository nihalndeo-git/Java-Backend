# L156 · Clocks and Ordering

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | advanced |
| **Code** | [`L156_ClocksAndOrdering.java`](./L156_ClocksAndOrdering.java) · `./run.sh 156` |

---

## 1. The problem in plain words

Which happened first, on two different machines? Their clocks disagree, so timestamps can lie.

## 2. Two clocks on one machine

| | Java | Use |
|---|---|---|
| Wall clock (can jump) | `Instant.now()` | showing dates |
| **Monotonic** | `System.nanoTime()` | measuring durations |

NTP keeps clocks close, not equal, and can step them backwards.

## 3. Logical clocks

**Lamport:** keep a counter; increment on every event; on receiving, take `max(mine, theirs) + 1`. If A caused B then `L(A) < L(B)`. The reverse does **not** hold.

**Vector clock:** one counter per node. Comparing them tells apart "before", "after" and **concurrent**.

## 4. Last write wins

Keeping the value with the newest timestamp is simple and **silently drops data**, sometimes dropping the newer write because its machine's clock is slow.

## 5. In real backend work

Order with a single source when you can: a database sequence, a Kafka partition offset, a version number. Store timestamps in UTC. Inject a `Clock` so tests control time.

## 6. Traps

| Trap | Effect |
|---|---|
| Durations from wall-clock time | negative or huge values |
| Ordering events across servers by timestamp | wrong history |
| Local time in the database | ambiguous around daylight saving |

## 7. Interview questions

**Q1. What can Lamport clocks not tell you?** Whether two events were concurrent.

**Q2. How does Spanner manage global order?** Clocks with a known error bound, and it waits out the uncertainty.

## 8. Cheat-sheet

> - Durations: monotonic
> - Causality: logical clocks
> - LWW loses writes
> - **#1 trap:** trusting timestamps to order

## 9. Try it yourself

1. Implement Lamport's receive rule.
2. Merge two vector clocks.
