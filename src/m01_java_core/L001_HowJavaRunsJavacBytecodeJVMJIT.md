# L001 · How Java Runs: javac, Bytecode, JVM, JIT

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | basic |
| **Asked in interviews** | very often, as an opener |
| **Code** | [`L001_HowJavaRunsJavacBytecodeJVMJIT.java`](./L001_HowJavaRunsJavacBytecodeJVMJIT.java) · `./run.sh 1` |

---

## 1. The problem in plain words

A processor only understands its own machine instructions, and those differ between chips (x86, ARM) and the programs around them differ between operating systems. If you compile straight to machine code, you build one program per target.

Java's answer: compile once to instructions for an **imaginary machine**, then put a real implementation of that machine on every platform.

```
Payment.java ──javac──▶ Payment.class ──JVM──▶ machine instructions
 (you write)            (bytecode,              (x86, ARM, ...)
                         same everywhere)
```

The `.class` file is portable. The JVM is not: there is a different build for each platform.

---

## 2. Mental model

Think of bytecode as sheet music and the JVM as the musician. The sheet is the same in every country; each musician plays it on their own instrument. A musician who has played one passage a thousand times stops reading it and plays from muscle memory. That last part is the **JIT compiler**.

Three names that get mixed up:

| Name | Contains | You need it to |
|---|---|---|
| **JVM** | the engine that runs bytecode | (it is inside the others) |
| **JRE** | JVM + standard library | run programs |
| **JDK** | JRE + `javac`, `javap`, `jcmd`, debugger, ... | build programs |

Since Java 11, Oracle and most vendors ship the JDK and no separate JRE as a standard download, though many Docker images still offer a `-jre` variant.

---

## 3. Under the hood

### 3.1 javac: source to bytecode
`javac` checks types and writes a class file. It does **little optimisation**; that is left to the JVM, which knows the real machine and the real behaviour of your program.

A class file begins with the bytes `CA FE BA BE`, then a version number. Java 21 writes version 65; Java 17 writes 61 (version = Java release + 44). Run a newer class on an older JVM and you get:

```
UnsupportedClassVersionError: ... class file version 65.0, this version
of the Java Runtime only recognizes class file versions up to 55.0
```

You will meet this error at work. It means: **built with a newer JDK than the one running it.**

### 3.2 Looking at bytecode
```java
static int add(int a, int b) { return a + b; }
```
`javap -c` shows:
```
iload_0      // push the first int argument onto the operand stack
iload_1      // push the second
iadd         // pop both, push the sum
ireturn      // return the top of the stack
```
The JVM is a **stack machine**: instructions push and pop an operand stack instead of naming registers.

### 3.3 Class loading, linking, initialising
The JVM does not load your whole program at start. It loads classes **as they are needed**, in three steps:

1. **Loading**: find the bytes and create a `Class` object.
2. **Linking**: *verify* the bytecode is safe, *prepare* static fields with default values, *resolve* references.
3. **Initialising**: run static initialisers and static field assignments, once, thread-safely.

A subtlety the code demonstrates: a `static final` **compile-time constant** (a primitive or `String` with a constant value) is copied into the classes that use it. Reading `Payment.CURRENCY` never touches `Payment`.

The consequence in real projects: change a constant in one jar, rebuild only that jar, and code in other jars **still has the old value** until it is recompiled.

### 3.4 The JIT: why Java gets faster while it runs
At first the JVM **interprets** bytecode, one instruction at a time. It counts how often methods are called and loops repeat. Hot code is compiled to real machine code, in tiers:

| Tier | What it does | Trade-off |
|---|---|---|
| Interpreter | runs bytecode directly | starts instantly, runs slowly |
| C1 compiler | quick compile, light optimisation, gathers profile data | fast to produce |
| C2 compiler | slow compile, aggressive optimisation using that profile | fastest code |

C2 can bet on what it has seen, for example "this interface has only ever had one implementation, so inline it". If the bet later fails, the JVM **deoptimises**: throws the compiled code away and falls back to the interpreter. This is why a JVM can optimise things a static compiler cannot.

---

## 4. The journey: from "it runs" to "it runs well in production"

**Naive:** "I compile and run; speed is whatever it is." Then the service is slow for the first minute after each deployment, and a benchmark says one thing on your laptop and another in production.

**Better:** you know about warm-up. The first requests run interpreted, so you do not judge speed from a single timing.

**Production:**
- Send warm-up traffic, or a health check that exercises real paths, before a new instance takes users.
- Measure with JMH, which handles warm-up and stops the compiler deleting code whose result you ignore.
- Where startup time matters most (serverless, command-line tools), look at class data sharing, ahead-of-time caches, or a GraalVM native image, and accept their limits.

---

## 5. Watch it happen

Run `./run.sh 1`. Predict first:

1. Does declaring the nested class `Payment` print anything?
2. Does reading `Payment.CURRENCY` initialise it?
3. Which warm-up round is slowest?

| Step | `events` after it |
|---|---|
| program starts | `[]` |
| read `Payment.CURRENCY` | `[]` (the constant was inlined) |
| read `Payment.STARTED` | `[Payment initialised]` |

In the timings, the first rounds are usually much slower than the later ones. The exact numbers are noisy, so the program prints them without asserting anything about them.

---

## 6. Traps

| Trap | Truth |
|---|---|
| "Java is interpreted" | Both: interpreted first, hot code compiled to machine code |
| "Java is slow" | Long-running JVM services are often very fast; **startup** and **memory** are the real costs |
| "javac optimises my code" | Barely; the JIT does the heavy work |
| Timing one call with `nanoTime` | Measures the interpreter, class loading and noise |
| Heavy work in a static initialiser | Failure gives `ExceptionInInitializerError`, and later uses give `NoClassDefFoundError`, which hides the cause |

---

## 7. In a real backend

- **Slow first requests after deploy:** warm-up. 
- **`UnsupportedClassVersionError` in CI:** build JDK newer than runtime image. Pin both.
- **`NoClassDefFoundError` for a class that is clearly in the jar:** look further up the log for the first `ExceptionInInitializerError`.
- **`ClassNotFoundException` against `NoSuchMethodError`:** a missing dependency against two versions of one library on the classpath.

---

## 8. Interview questions

**Q1. Is Java compiled or interpreted?**
Both. `javac` compiles source to bytecode. The JVM interprets it and JIT-compiles the hot parts to machine code.

**Q2. Why is Java "platform independent" when the JVM is not?**
The class file is the same everywhere; each platform has its own JVM that understands it.

**Q3. JDK, JRE, JVM?**
The JVM runs bytecode. The JRE is the JVM plus libraries. The JDK adds development tools.

**Q4. When is a class initialised?**
On first real use: creating an instance, calling a static method, or reading or writing a static field that is not a compile-time constant. Initialising a subclass initialises its parent first.

**Q5. What is deoptimisation?**
Discarding compiled code when an assumption it relied on stops being true, for instance a second implementation of an interface is loaded.

**Q6. Why can a JIT beat ahead-of-time compilation?**
It sees the actual hardware and the actual runtime behaviour, so it can inline and specialise based on evidence. It pays with warm-up time and memory.

---

## 9. Cheat-sheet

> - `.java` → **javac** → `.class` (bytecode) → **JVM** → machine code
> - Load → Link (verify, prepare, resolve) → Initialise, all lazily
> - Interpreter → C1 → C2; deoptimise when a bet fails
> - Class version = Java release + 44 (Java 21 = 65)
> - `static final` constants are copied into the classes that use them
> - **#1 trap:** judging performance from a cold JVM

---

## 10. Try it yourself

1. Save the `add` method in a file, run `javac` then `javap -c`. Predict the output first. *(You should see `iload_0, iload_1, iadd, ireturn` for a static method.)*
2. Run lesson 1 with the JIT off: `java -Xint L001_HowJavaRunsJavacBytecodeJVMJIT.java`. How do the warm-up rounds change? *(They stay slow: nothing gets compiled.)*
3. Make `CURRENCY` non-`final`. Which check fails, and why? *(The "constant does not touch Payment" check: it is now a real field read, which initialises the class.)*
4. Explain to someone, without notes, what happens between typing `java App` and `main` running.
