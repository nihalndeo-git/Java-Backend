# L143 · Kafka: Topics, Partitions and Consumer Groups

| | |
|---|---|
| **Module** | Messaging and Async Processing |
| **Level** | core |
| **Code** | [`L143_KafkaTopicsPartitionsAndConsumerGroups.java`](./L143_KafkaTopicsPartitionsAndConsumerGroups.java) · `./run.sh 143` |

---

## 1. The problem in plain words

Kafka is not a queue that forgets. It is a **log**: messages are appended, kept for a set time, and readers remember where they are.

## 2. The parts

| Part | Meaning |
|---|---|
| Topic | a named stream |
| **Partition** | an ordered, append-only log; the unit of parallelism |
| Offset | a message's position in a partition |
| Broker | a server holding partitions |
| Consumer group | consumers that share a topic's partitions |

`partition = hash(key) % partitions`, so one key always lands in one partition.

## 3. The rule to remember

Within a group, each partition goes to **one** consumer. With 6 partitions, a seventh consumer sits idle. Different groups read independently and each sees everything.

## 4. Durability

Each partition has a **leader** and followers. With replication factor 3, `acks=all` and `min.insync.replicas=2`, an acknowledged write survives the loss of one broker. Current Kafka manages its metadata itself (KRaft) and no longer needs ZooKeeper.

## 5. Retention

Delete by age or size, or **compact**: keep the latest value per key. Because data stays, you can rewind and replay.

## 6. In real backend work

Choose the key for the ordering you need (order id, account id). Choose the partition count with room to grow: adding partitions later changes where keys land.

## 7. Traps

| Trap | Effect |
|---|---|
| Key with few values or one huge customer | a hot partition |
| No key when order matters | events arrive out of order |
| More consumers to fix a lag, past the partition count | no change |

## 8. Interview questions

**Q1. Why is Kafka fast?** Sequential disk writes, batching, the page cache and zero-copy transfer.

**Q2. Kafka against a queue?** Messages are not removed on consumption, so many groups and replay are natural.

## 9. Cheat-sheet

> - Order is per partition
> - Group members ≤ useful partitions
> - Key decides placement
> - **#1 trap:** hot keys

## 10. Try it yourself

1. Change 3 partitions to 4 and count the keys that move.
2. Add a second group and read from offset 0.
