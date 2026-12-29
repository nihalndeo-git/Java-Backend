# L159 · Bloom Filters and Sketches

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | advanced |
| **Code** | [`L159_BloomFiltersAndSketches.java`](./L159_BloomFiltersAndSketches.java) · `./run.sh 159` |

---

## 1. The problem in plain words

"Have I seen this URL?" for a billion URLs. Storing them all is expensive. Some questions can accept a **small, known error** for a tiny fraction of the memory.

## 2. Bloom filter

A bit array and `k` hash functions. Add: set `k` bits. Query: all `k` set?

- **"No" is certain.** 
- "Yes" may be a false positive.
- No deletion (a counting version allows it).

About **10 bits per item** gives roughly 1% false positives with 7 hashes.

## 3. Relatives

| Structure | Answers | Error |
|---|---|---|
| Bloom filter | is it in the set? | false positives |
| **Count-Min sketch** | how often? | only over-counts |
| **HyperLogLog** | how many distinct? | about 1% |

## 4. In real backend work

LSM databases (Cassandra, RocksDB) use Bloom filters to skip files. Crawlers use them for seen URLs. Caches use them against lookups for keys that do not exist. Count-Min finds heavy hitters; HyperLogLog counts unique visitors.

## 5. Traps

| Trap | Effect |
|---|---|
| Treating "yes" as certain | wrong answers |
| Adding far beyond the planned size | almost everything says yes |
| Weak or related hashes | much higher error |

## 6. Interview questions

**Q1. Why can it not delete?** A bit may belong to several items.

**Q2. Where is a false positive harmless?** Where it only causes one extra real lookup.

## 7. Cheat-sheet

> - No = definitely no
> - ~10 bits per item for ~1%
> - Plan capacity
> - **#1 trap:** overfilling

## 8. Try it yourself

1. Build a Count-Min sketch.
2. Measure the error at double capacity.
