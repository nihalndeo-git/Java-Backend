# L157 · Consistent Hashing

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | core |
| **Code** | [`L157_ConsistentHashing.java`](./L157_ConsistentHashing.java) · `./run.sh 157` |

---

## 1. The problem in plain words

Spread keys over servers with `hash % N`, then add one server: **almost every key moves**, and the caches are empty at once.

## 2. The ring

Place servers on a circle by hashing their names. A key belongs to the **first server clockwise** from its hash. Adding a server takes keys only from its neighbour: about `1/N` move.

## 3. Virtual nodes

With one point each, the arcs are very uneven. Give each server **many points**; load evens out, a failed server's keys spread over all the others, and a bigger machine can have more points.

## 4. In Java

```java
TreeMap<Long, String> ring = new TreeMap<>();
var e = ring.ceilingEntry(hash(key));
return (e != null ? e : ring.firstEntry()).getValue();
```

Lookup is O(log points).

## 5. In real backend work

Used by distributed caches, Cassandra and Dynamo-style stores, and sticky load balancing. Replicas are the next few **different** servers on the ring. Alternatives: a fixed number of slots (Redis Cluster), or rendezvous hashing.

## 6. Traps

| Trap | Effect |
|---|---|
| `String.hashCode` for the ring | poor spread for similar names |
| Too few virtual nodes | one server overloaded |
| Forgetting hot keys | hashing cannot split one popular key |

## 7. Interview questions

**Q1. How many keys move when the tenth server is added?** About a tenth.

**Q2. A single key takes half the traffic?** Replicate or split that key, or cache it closer.

## 8. Cheat-sheet

> - `% N` remaps nearly all
> - Ring remaps about 1/N
> - Virtual nodes balance
> - **#1 trap:** hot keys

## 9. Try it yourself

1. Remove a server and count moved keys.
2. Return the next two distinct servers for replication.
