# L059 · LLD: Splitwise

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | advanced |
| **Asked in interviews** | often, in machine-coding rounds |
| **Code** | [`L059_LLDSplitwise.java`](./L059_LLDSplitwise.java) · `./run.sh 59` |

> **Stop.** 45 minutes: add expenses, show balances, settle with few payments.

---

## 1. The problem in plain words

Friends travel together. Ana pays the hotel, Ben the fuel, Cy the dinner for two. At the end: who gives how much to whom, with **as few transfers** as possible?

---

## 2. Requirements

**In:** expense with payer and participants; split equally, by exact amounts, by percentages; balances; settling.
**Out:** currencies, real payments, friend requests.
**Ask:** may the payer not take part? Who gets the odd cent? May expenses be edited later?

---

## 3. Entities

```
Group ──has──► Expense (title, paidBy, cents, split)
                          └──► Split (sealed): Equal | Exact | Percent
Group ──computes──► balances: person → cents   (+ gets, − owes)
settle(balances) ──► List<Payment(from, to, cents)>
```
**Decision:** store the **expenses**, compute the balances. Whoever stores only balances can neither explain nor correct them. If it gets slow, store balances additionally, in the same transaction, and be able to recompute them.

---

## 4. Splitting without losing a cent

100.00 / 3 = 33.33 each: 99.99. One cent is missing.

**Largest remainder method:**
1. Everyone gets their share **rounded down**, in cents.
2. The missing cents (always fewer than the number of people) go one by one to those with the largest remainder.

Rule for the whole program: **the sum of the shares is exactly the amount**. Only then do the balances add up to 0.

---

## 5. Settling

1. For each expense: payer + amount, each participant − share.
2. Two heaps: creditors and debtors, largest first.
3. The largest debtor pays the largest creditor, `min` of the two. Put the rest back.

Each payment brings at least one person to 0, and the last one brings two. So **at most n − 1 payments**.

| Balance | Payment |
|---|---|
| Ana +160, Ben −90, Cy −70 | Ben → Ana 90 |
| Ana +70, Cy −70 | Cy → Ana 70 |

---

## 6. Is that the minimum? No.

If a subgroup adds up to 0, it can settle among itself and saves one payment. The true minimum is `n − (largest number of such subgroups)`. Finding them is **NP-hard** (related to subset sum).

The program computes both and counts how often greedy needs one payment more. This is the answer that stands out: "Greedy gives at most n − 1. For up to about 20 people I can compute the exact minimum with a bitmask DP (LeetCode 465), but for a holiday group greedy is enough."

---

## 7. Traps

| Trap | Effect |
|---|---|
| `double` for money | cents appear and disappear |
| Percentages not checked | 90 % distributed, 10 % vanish |
| Payer automatically a participant | wrong if Cy only invites the others |
| Storing debts per pair (n²) | circles such as A→B→C→A are never dissolved |
| Editing an expense changes only the total | the balances no longer fit; recompute |

---

## 8. Interview questions

**Q1. Why a sealed interface for `Split`?**
The kinds are a closed list, and each one carries different data. A new kind is a new record, with no change in `Group`.

**Q2. Two people add an expense at the same time. A problem?**
Not with "insert an expense": both are kept. It would be one with "read balance, add, write back".

**Q3. How do you store a repayment?**
As an expense like any other: Ben pays 90, participant is only Ana. Then the balances need no special case.

**Q4. Simplifying debts means Ana suddenly owes Cy, whom she hardly knows. Good?**
A product question. Splitwise lets the group switch it on or off.

---

## 9. Cheat-sheet

> - Cents, rounding down, hand out the rest
> - Store expenses, compute balances, sum = 0
> - Two heaps: at most n − 1 payments
> - **#1 trap:** rounding each share separately

---

## 10. Try it yourself

1. Add `Shares`: Ana 2 parts, Ben 1 part (a couple counts double). How many lines? *(Few: `byWeight` can already do it.)*
2. Always giving the odd cent to the first in the list is unfair over 1000 expenses. How would you spread it? *(Rotate the start, for example by the expense id.)*
3. Several currencies: why not simply convert everything at once? *(The rate at the time of the expense counts, so store it with the expense.)*
