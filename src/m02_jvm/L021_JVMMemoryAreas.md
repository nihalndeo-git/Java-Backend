# L021 · JVM Memory Areas

| | |
|---|---|
| **Module** | JVM and Performance |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L021_JVMMemoryAreas.java`](./L021_JVMMemoryAreas.java) · `./run.sh 21` |

---

## 1. The problem in plain words

The container has a 1 GB limit, you set a 1 GB heap, and it is killed. The heap is only **part** of the memory a Java process uses.

---

## 2. Mental model

A house: the living room (heap) is the big, obvious space, but the walls, cupboards and pipes take room too.

---

## 3. Under the hood

```
JVM process
├── Heap                     objects and arrays
│    ├── young (eden + survivor)
│    └── old
├── Metaspace                class metadata
├── Code cache               machine code from the JIT
├── Thread stacks            one per thread
├── Direct buffers           off-heap IO
└── GC and JVM internals
```

| Area | Shared? | Error when full |
|---|---|---|
| Heap | yes | `OutOfMemoryError: Java heap space` |
| Metaspace | yes | `OutOfMemoryError: Metaspace` |
| Stack | per thread | `StackOverflowError` |
| Direct | yes | `OutOfMemoryError: Direct buffer memory` |
| whole process over the container limit | | killed by the system (exit 137), **no Java stack trace** |

The string pool and static fields are on the heap.

**Flags:** `-Xms` and `-Xmx` (heap), `-Xss` (stack), `-XX:MaxMetaspaceSize`, `-XX:MaxDirectMemorySize`, `-XX:MaxRAMPercentage`.

---

## 4. Watch it happen

The program lists the real pools of your JVM, then grows the heap, then allocates 32 MB that the heap does not show, then measures how deep recursion goes with two stack sizes.

---

## 5. Sizing in containers

Modern JVMs read the container limit and by default give the heap a **quarter** of it. A common production setting is `-XX:MaxRAMPercentage=60` to `75`, leaving the rest for everything else. Then **measure**.

---

## 6. Traps

| Trap | Truth |
|---|---|
| `-Xmx` equal to the container limit | no room for stacks, metaspace, buffers |
| "Memory use is high, so there is a leak" | the JVM keeps heap it has obtained; look at usage **after** collection |
| Raising `-Xss` to fix recursion | costs memory on every thread; fix the recursion |
| Thousands of platform threads | each reserves a stack |

---

## 7. Interview questions

**Q1. Stack against heap?** Lesson 2: frames and locals per thread, against shared objects.

**Q2. What replaced PermGen?**
Metaspace (Java 8), which uses native memory and grows as needed.

**Q3. Your pod is OOM-killed but heap graphs look fine. Where do you look?**
Direct buffers, thread count, metaspace and native libraries; native memory tracking (`-XX:NativeMemoryTracking=summary` with `jcmd <pid> VM.native_memory`).

---

## 8. Cheat-sheet

> - Process = heap + metaspace + code + stacks + direct + internals
> - Leave headroom in containers
> - Exit 137 = the system killed it
> - **#1 trap:** thinking `-Xmx` caps the process

---

## 9. Try it yourself

1. Run with a smaller heap: `java -Xmx32m` on this file. Which step fails, with what error?
2. Start 1,000 sleeping platform threads and watch process memory with `top`.
3. Explain each pool name your JVM printed.
