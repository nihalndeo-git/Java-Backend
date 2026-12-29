# L133 · Eviction Policies

| | |
|---|---|
| **Module** | Caching and Redis |
| **Level** | core |
| **Code** | [`L133_EvictionPolicies.java`](./L133_EvictionPolicies.java) · `./run.sh 133` |

---

## 1. The problem in plain words

A cache is small. When it is full, something must go, and choosing badly turns hits into misses.

## 2. Policies

| Policy | Removes | Weak when |
|---|---|---|
| **LRU** | least recently used | one big scan flushes everything |
| **LFU** | least often used | yesterday's favourites linger (needs decay) |
| FIFO | oldest inserted | ignores use |
| Random | anything | surprisingly fine, no guarantees |
| **TTL** | expired entries | it is about freshness, not space |

## 3. LRU in Java

```java
new LinkedHashMap<K, V>(16, 0.75f, true) {          // true = access order
    protected boolean removeEldestEntry(Map.Entry<K, V> e) {
        return size() > capacity;
    }
};
```

O(1) because it is a hash map plus a doubly linked list. It is **not** thread safe.

## 4. In Redis

`maxmemory` sets the limit and `maxmemory-policy` the choice: `noeviction` (writes fail), `allkeys-lru`, `allkeys-lfu`, `volatile-lru`, `volatile-ttl`… The `volatile-` ones only consider keys with a TTL. Redis **approximates** LRU and LFU by sampling, to save memory.

## 5. In real backend work

Use Caffeine for an in-process cache: its admission policy resists scans better than plain LRU. Watch hit rate, evictions and memory together.

## 6. Traps

| Trap | Effect |
|---|---|
| Unbounded `HashMap` as a cache | a memory leak with good intentions |
| `noeviction` on a cache server | errors once full |
| `volatile-lru` with no TTLs set | nothing can be evicted |
| Batch job reading through the cache | hot data thrown out |

## 7. Interview questions

**Q1. Design an O(1) LRU.** Map from key to list node; move to front on access; drop from the tail.

**Q2. TTL against eviction?** TTL removes what is too old; eviction removes what does not fit.

## 8. Cheat-sheet

> - LRU: recency · LFU: frequency
> - Scans break LRU
> - Always bound the size
> - **#1 trap:** the unbounded map

## 9. Try it yourself

1. Write LRU with your own linked list (LeetCode 146).
2. Add decay to the LFU counts.
