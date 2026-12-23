# L025 · Thread Dumps and Profiling

| | |
|---|---|
| **Module** | JVM and Performance |
| **Level** | advanced |
| **Asked in interviews** | often |
| **Code** | [`L025_ThreadDumpsAndProfiling.java`](./L025_ThreadDumpsAndProfiling.java) · `./run.sh 25` |

---

## 1. The problem in plain words

The service has stopped answering, or one CPU is at 100%. Logs say nothing. You need to see **what every thread is doing right now**.

---

## 2. Mental model

A photograph of an office: who is typing, who is waiting for a colleague, and two people each waiting for the other to move.

---

## 3. Under the hood

| State | Meaning |
|---|---|
| NEW | not started |
| RUNNABLE | running, or ready, **or blocked in a socket read** |
| BLOCKED | waiting to enter a `synchronized` block |
| WAITING | `wait`, `join`, `park` |
| TIMED_WAITING | the same with a limit, `sleep` |
| TERMINATED | finished |

**Take a dump:** `jstack <pid>`, `jcmd <pid> Thread.print`, or `kill -3 <pid>` (prints to the process output).

---

## 4. Reading a dump

1. Look for `Found one Java-level deadlock`.
2. Group similar stacks. 200 threads waiting on the connection pool is your answer.
3. Take **three dumps** some seconds apart: a thread in the same place each time is stuck.
4. **High CPU:** `top -H -p <pid>`, convert the thread id to hexadecimal, and find that `nid` in the dump.

---

## 5. Profiling

A thread dump is one photograph; a **profiler** takes thousands and shows where time goes.

| Tool | Notes |
|---|---|
| **JFR** (Flight Recorder) | built in, low overhead, suitable for production: `jcmd <pid> JFR.start duration=60s filename=a.jfr` |
| **async-profiler** | accurate CPU, allocation and lock **flame graphs** |

In a flame graph **width** is time spent, height is stack depth. Look for wide plateaus.

---

## 6. Watch it happen

Five threads in different states, a real deadlock found by the JVM, and the CPU time of the busy thread compared with a sleeping one.

---

## 7. Traps

| Trap | Truth |
|---|---|
| RUNNABLE means using CPU | a thread waiting on a socket also shows RUNNABLE |
| One dump is enough | take several |
| Optimising what you guess is slow | profile first |
| Threads named `Thread-42` | name your pools |

---

## 8. Interview questions

**Q1. The app hangs. What do you do?**
Thread dumps before restarting; look for deadlock, pool exhaustion and external calls without timeouts.

**Q2. BLOCKED against WAITING?**
Wanting a monitor, against voluntarily waiting to be signalled.

**Q3. How do you fix this deadlock?**
Lock in one global order everywhere, or use `tryLock` with a timeout.

---

## 9. Cheat-sheet

> - `jcmd <pid> Thread.print`; three dumps
> - `top -H` → hex → `nid`
> - JFR and flame graphs
> - **#1 trap:** restarting before collecting evidence

---

## 10. Try it yourself

1. Fix the deadlock by ordering the locks. Which check now fails?
2. Run a JFR recording on the busy loop and open it.
3. Start 50 threads all locking one object and count the BLOCKED ones.
