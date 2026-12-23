# L026 · Benchmarking Without Fooling Yourself

| | |
|---|---|
| **Module** | JVM and Performance |
| **Level** | advanced |
| **Code** | [`L026_BenchmarkingWithoutFoolingYourself.java`](./L026_BenchmarkingWithoutFoolingYourself.java) · `./run.sh 26` |

---

## 1. The problem in plain words

You time two versions, one is "three times faster", you ship it, nothing changes. A JVM adapts while it runs, so naive timing measures the wrong thing.

---

## 2. Mental model

Timing a runner who is still tying their shoes, on a track that shortens itself when nobody is looking.

---

## 3. What distorts a measurement

| Effect | What happens |
|---|---|
| warm-up | code starts interpreted, then is compiled (lesson 1) |
| dead code elimination | unused results are not computed at all |
| constant folding | work on fixed inputs is done once |
| garbage collection | pauses land in some samples |
| profile pollution | the order of benchmarks changes compilation |
| other load, CPU frequency | noise |

---

## 4. The journey

**Naive:** `currentTimeMillis` around one call.

**Better:** warm up, repeat, take a median, use the result. That is what the program does, and it is still not enough for small operations.

**Production:** **JMH**, the Java Microbenchmark Harness. It forks fresh JVMs, warms up, prevents elimination and reports error margins.

```java
@Benchmark
public long squares(State s) {
    return sumSquares(s.n);      // returned values are consumed
}
```
`n` comes from a `@State` object so it cannot be folded.

And ask first whether the code matters: a profiler (lesson 25) shows that a database call of 20 ms dwarfs anything a loop saves.

---

## 5. Watch it happen

The first round is several times slower than the best one. The "result ignored" timing is printed, not asserted: whether the compiler removes the loop depends on the JVM and timing. That unpredictability is the point.

---

## 6. Traps

| Trap | Fix |
|---|---|
| Comparing single runs | many samples, several JVM forks |
| Average only | show spread |
| Benchmarking with a tiny, unrealistic input | use production-like data sizes |
| Measuring on a laptop on battery | a quiet, stable machine |
| Microbenchmark used to judge a service | load test the service |

---

## 7. Interview questions

**Q1. Why warm up?**
To measure compiled code, which is what a long-running service executes.

**Q2. What is dead code elimination?**
Removal of computation with no observable effect.

**Q3. Which number do you report?**
A median or mean with error, plus percentiles for latency.

---

## 8. Cheat-sheet

> - Warm up, repeat, use results
> - JMH for micro, load test for systems
> - Profile before optimising
> - **#1 trap:** timing code the JIT deleted

---

## 9. Try it yourself

1. Run with `-Xint` (no compiler). How do the numbers change?
2. Replace `100_000` with a `final` constant of 10 and watch the times.
3. Set up JMH in a Maven project and benchmark string joining two ways.
