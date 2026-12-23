# L060 · LLD: Elevator

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | advanced |
| **Asked in interviews** | often; the hardest of the classic LLD questions |
| **Code** | [`L060_LLDElevator.java`](./L060_LLDElevator.java) · `./run.sh 60` |

> **Stop.** 45 minutes. First only **one** lift. Then several.

---

## 1. The problem in plain words

People press buttons on the floors (up/down) and inside the lift (target floor). In which order does the lift stop? And with several lifts: which one comes?

---

## 2. Requirements

**In:** n floors, m lifts, calls with a direction, targets inside, sensible order, nobody waits forever.
**Out:** weight, fire service, door sensors.
**Ask:** what should be optimised: waiting time, travelling time, energy? Is there a rush hour (in the morning everyone goes up)?

**Two kinds of button** is the most important insight:

| | Hall call | Car call |
|---|---|---|
| Where | on the floor | in the lift |
| Contains | floor + **direction** | floor |
| Who serves it | any lift | only this one |

---

## 3. The algorithms

| Algorithm | Idea | Problem |
|---|---|---|
| First come, first served | one after the other | goes back and forth |
| Nearest first | always the nearest | **starvation** of distant floors |
| **LOOK** | go on in one direction while something is there, then turn | nearly fair, simple |

LOOK is how a hard disk with a moving head sorts its accesses too. (SCAN always goes to the very end; LOOK turns at the last request.)

---

## 4. The classes

```
Building ──► Dispatcher (interface)  choose(lifts, floor, direction)
         ──► Elevator   floor, direction (UP | DOWN | IDLE)
                        stops, upCalls, downCalls : TreeSet
                        step()   ← one unit of time
```
`TreeSet`, because the questions are "is there something above me?" and "what is the farthest?": `higher`, `lower`, `last` in O(log n).

`step()` instead of a thread with `sleep`: the simulation runs in milliseconds, and each test is repeatable.

---

## 5. The core: `step()`

1. No work → `IDLE`.
2. Was idle → direction towards the nearest request.
3. Nothing beyond in this direction **and** no call here in this direction → turn round.
4. Target here, or a call here **in my direction** → open the doors.
5. Otherwise move one floor.

Dry run: lift at 6 going up, target 8, calls 7↑, 7↓, 2↑:

| Stop | Why |
|---|---|
| 7 UP | on the way; 7↓ is **not** served yet |
| 8 DOWN | target; nothing above, so turn round |
| 7 DOWN | now the direction fits |
| 2 UP | last request; turn round there |

---

## 6. Which lift comes?

Estimated travel to the call:
- idle → simple distance
- on the way **and** the same direction → distance
- wants the opposite direction → to the turning point and back
- already passed → a whole round

Take the smallest. It is a **strategy**: in the morning one could keep all idle lifts on the ground floor instead.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Hall calls without a direction | people who want to go down travel up first |
| A queue of requests as the central structure | first come first served in disguise |
| `stops.remove(f) \|\| calls.remove(f)` | the second is skipped if the first is true: the doors open twice. Use `\|` |
| One thread per lift from the start | hard to test; first the logic, then threads |
| Choosing the lift once and for all | the situation changes; good systems decide again until shortly before |

---

## 8. Interview questions

**Q1. Which pattern is in here?**
State (UP, DOWN, IDLE), strategy (dispatcher), possibly observer for the displays.

**Q2. How do you make it thread-safe?**
Buttons only put messages into a queue. **One** thread per building empties it and calls `step()`. Then there is nothing to lock.

**Q3. A lift fails. What now?**
Its hall calls go back to the dispatcher. That is why the building has to know which call was given to which lift.

**Q4. What is "destination dispatch"?**
You enter your target already on the floor. The system then puts people with the same target into the same lift: fewer stops.

---

## 9. Cheat-sheet

> - Hall call has a direction, car call does not
> - LOOK: one direction to the end, then turn
> - `step()` with a simulated time, `TreeSet`
> - **#1 trap:** nearest first lets someone starve

---

## 10. Try it yourself

1. Give the lift a capacity of 8. What happens to people who do not fit? *(They must press again: put the call back.)*
2. Let 100 people start on the ground floor in the morning. Where should idle lifts wait?
3. Extend the simulation to three lifts with `NEAREST_USEFUL`, and compare the average time with one lift.
