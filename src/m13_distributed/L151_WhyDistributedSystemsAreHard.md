# L151 · Why Distributed Systems Are Hard

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | core |
| **Code** | [`L151_WhyDistributedSystemsAreHard.java`](./L151_WhyDistributedSystemsAreHard.java) · `./run.sh 151` |

---

## 1. The problem in plain words

On one machine, a call either works or the program dies. Across machines, **part** of the system fails while the rest carries on, and you often cannot tell which part.

## 2. The timeout is ambiguous

No reply can mean: the request was lost, the server is slow, it crashed before doing the work, it crashed **after**, or the reply was lost. You have to design for "I do not know".

## 3. Three things you cannot trust

- **The network:** delays, loses, duplicates, reorders.
- **Clocks:** they drift and jump.
- **Processes:** they pause (garbage collection, a paused VM) and resume believing no time passed.

## 4. The classic fallacies

The network is reliable, latency is zero, bandwidth is infinite, the network is secure, topology never changes, there is one administrator, transport costs nothing, the network is uniform. All false.

## 5. In real backend work

Every remote call needs a **timeout**, a decision on **retry**, and **idempotency** if retried. Availability multiplies: a request needing five services each at 99.9% succeeds about 99.5% of the time.

Tail latency adds up too: if one request calls 100 servers and each is slow 1% of the time, most requests hit a slow one.

## 6. Traps

| Trap | Effect |
|---|---|
| No timeout | threads pile up until the service dies |
| "It timed out, so it failed" | duplicate or lost work |
| Treating a remote call like a method call | chatty, fragile code |

## 7. Interview questions

**Q1. How do you choose a timeout?** From the measured latency distribution, above a high percentile, within the caller's own deadline.

**Q2. Can you detect a dead node for certain?** No. You can only suspect it, and trade speed against false alarms.

## 8. Cheat-sheet

> - Partial failure is the norm
> - Timeout = unknown
> - Availabilities multiply
> - **#1 trap:** missing timeouts

## 9. Try it yourself

1. Availability of ten services at 99.9%? *(About 99%.)*
2. Add hedged requests: send a second copy after the 95th percentile.
