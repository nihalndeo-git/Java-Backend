# L141 · Queues and Publish-Subscribe

| | |
|---|---|
| **Module** | Messaging and Async Processing |
| **Level** | core |
| **Code** | [`L141_QueuesAndPublishSubscribe.java`](./L141_QueuesAndPublishSubscribe.java) · `./run.sh 141` |

---

## 1. The problem in plain words

Checkout calls email, then analytics, then the warehouse. If email is slow, checkout is slow. A **message broker** lets checkout say "this happened" and move on.

## 2. Two shapes

| | Queue | Publish-subscribe |
|---|---|---|
| Who gets a message | **one** of the workers | **every** subscriber |
| Use | share out jobs | announce events |

Kafka and most brokers give both: copies go to each group, and members of a group share the work.

## 3. Command or event

**Command:** "send this email", one intended handler. **Event:** "order placed", a fact in the past; the publisher does not know who cares. Events are what decouple teams.

## 4. What you gain and pay

Gain: spikes are buffered, slow consumers do not slow producers, failures are retried later. Pay: results arrive **later**, duplicates happen, debugging spans services.

## 5. In real backend work

Watch **queue depth** and the **age of the oldest message**. Little's law: work in the system = arrival rate × time each takes. If arrivals exceed capacity for long enough, no queue is big enough, so decide what to do: add consumers, slow producers (backpressure) or drop.

## 6. Traps

| Trap | Effect |
|---|---|
| Queue for something the user needs now | polling and complexity |
| Unbounded in-memory queue | out of memory, and lost on restart |
| Huge payloads | slow brokers; send a reference |
| No schema for events | a producer change breaks unknown consumers |

## 7. Interview questions

**Q1. Why is async not the same as faster?** The work still takes as long; the caller just stops waiting.

**Q2. When would you not use a queue?** When the answer is part of the response and must be current.

## 8. Cheat-sheet

> - Queue: share · Pub/sub: broadcast
> - Events are facts, commands are requests
> - Monitor age of oldest message
> - **#1 trap:** unbounded backlog

## 9. Try it yourself

1. Add a second subscriber group with two workers.
2. 100 messages a second arrive and each takes 50 ms. How many workers at minimum? *(5.)*
