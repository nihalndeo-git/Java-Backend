# L095 · B-Trees vs LSM Trees

| | |
|---|---|
| **Module** | Transactions and Storage |
| **Level** | advanced |
| **Code** | [`L095_BTreesVsLSMTrees.java`](./L095_BTreesVsLSMTrees.java) · `./run.sh 95` |

---

## 1. The problem in plain words

Two ways to keep data sorted on disk. One updates in place, one only appends and tidies up later.

## 2. Compare

| | B-tree | LSM tree |
|---|---|---|
| Write | find the page, change it | append to log and memory, flush sorted files |
| Read | one path down | memory, then several files (Bloom filters skip most) |
| Background work | little | **compaction** merges files |
| Write amplification | whole page for a small change | rewritten at each compaction level |
| Used by | PostgreSQL, MySQL InnoDB | Cassandra, RocksDB, LevelDB, HBase |

Rule of thumb: LSM for heavy write rates, B-tree for read-heavy and mixed transactional work. Measure.

## 3. Deletes in an LSM

A **tombstone** is written; the space is freed at compaction.

## 4. Cheat-sheet

> - B-tree: in place, predictable reads
> - LSM: sequential writes, compaction later
> - **#1 trap:** forgetting that compaction competes for disk

## 5. Try it yourself

1. Never compact: how does read cost grow?
2. Add a Bloom filter per file.
3. Why does a range query touch every file?
