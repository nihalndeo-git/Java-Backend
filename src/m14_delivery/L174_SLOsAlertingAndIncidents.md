# L174 · SLOs, Alerting and Incidents

| | |
|---|---|
| **Module** | Testing, DevOps and Observability |
| **Level** | core |
| **Code** | [`L174_SLOsAlertingAndIncidents.java`](./L174_SLOsAlertingAndIncidents.java) · `./run.sh 174` |

---

## 1. The problem in plain words

"Is it reliable enough?" needs a number, or the answer is an argument. And if every blip pages someone, people stop listening.

## 2. Three terms

| Term | Meaning |
|---|---|
| SLI | what you measure: share of good requests |
| **SLO** | your target: 99.9% over 30 days |
| SLA | a contract with penalties, looser than the SLO |

**Error budget** = 100% − SLO. At 99.9% that is about **43 minutes** a month. Budget left: ship features. Budget spent: stabilise.

## 3. Alerting

Page on **symptoms users feel**, not on causes like high CPU. Alert on **burn rate**: how fast the budget is being used. A fast burn pages; a slow burn opens a ticket. Every page needs an action and a runbook.

## 4. Incidents

1. Declare, and name one person in charge.
2. **Mitigate first** (roll back, disable the flag), diagnose later.
3. Communicate on a schedule.
4. Write a **blameless** review with actions that have owners.

## 5. Traps

| Trap | Effect |
|---|---|
| 100% target | no change is ever allowed |
| Measuring only server-side success | users may still fail |
| Alert with no action | ignored, then the real one is too |
| Reviews that blame a person | people hide information |

## 6. Interview questions

**Q1. How many nines do you need?** As many as users notice and you can pay for.

**Q2. MTTD and MTTR?** Time to detect and to restore.

## 7. Cheat-sheet

> - SLO gives a budget
> - Page on symptoms
> - Mitigate, then diagnose
> - **#1 trap:** alert fatigue

## 8. Try it yourself

1. Budget for 99.99% over 30 days? *(About 4.3 minutes.)*
2. Add a long and a short window to the alert.
