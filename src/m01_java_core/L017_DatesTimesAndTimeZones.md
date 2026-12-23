# L017 · Dates, Times and Time Zones

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | core |
| **Code** | [`L017_DatesTimesAndTimeZones.java`](./L017_DatesTimesAndTimeZones.java) · `./run.sh 17` |

---

## 1. The problem in plain words

"The offer ends at midnight." Whose midnight? Time bugs hide for months and appear at month ends, in other countries and twice a year.

---

## 2. Mental model

An **instant** is a point on one universal timeline. A **wall-clock time** is what a clock shows somewhere. A **time zone** is the rulebook for converting between them, and governments change the rules.

---

## 3. The types

| Type | Means | Use for |
|---|---|---|
| `Instant` | a point in time (UTC) | created at, logs, expiry |
| `LocalDate` | a date, no zone | birthday, invoice date |
| `LocalDateTime` | date and time, **no zone** | rarely a stored fact on its own |
| `ZonedDateTime` | with a zone and its rules | scheduling for people |
| `OffsetDateTime` | with a fixed offset | exchanging with APIs and databases |
| `Duration` | exact seconds | timeouts |
| `Period` | years, months, days | billing cycles |

All are immutable and replace the old `Date` and `Calendar`.

---

## 4. The journey

**Naive:** `LocalDateTime.now()` saved to the database. It depends on the server's zone; move the server and history shifts.

**Better:** store `Instant` (UTC) for things that **happened**; convert only when displaying.

**Production:** for **future** events tied to a place ("9:00 in New York every Monday"), store the local time **and the zone id**, because the offset on that date may change. Inject a `Clock` so tests control "now".

---

## 5. Watch it happen

Predict before running:

| Expression | Result |
|---|---|
| 02:30 on 8 March 2026 in New York | 03:30 |
| noon 7 March `plusDays(1)` | noon, 23 hours later |
| noon 7 March `plus(Duration.ofDays(1))` | 13:00 |
| 31 January `+1 month` `+1 month` | 28 March |

---

## 6. Traps

| Trap | Fix |
|---|---|
| `ofPattern("YYYY-MM-dd")` | `Y` is the week-based year, wrong around New Year; use `yyyy` |
| `mm` for month | `MM` month, `mm` minutes |
| Offsets (`+05:30`) used as zones | use region ids (`Asia/Kolkata`) |
| Zone abbreviations such as `IST` | ambiguous |
| Measuring elapsed time with `currentTimeMillis` | the clock can jump; use `System.nanoTime` |
| Chaining month additions | compute from the start date |
| "A day is 24 hours" | not on daylight-saving days |

---

## 7. In a real backend

Keep servers and databases in UTC; send ISO-8601 with an offset in APIs; decide which zone a "daily report" means and write it down; use half-open ranges, `>= start AND < nextStart`, never `<= 23:59:59`.

---

## 8. Interview questions

**Q1. `Instant` against `LocalDateTime`?**
A fixed moment against a wall-clock reading that could be many moments.

**Q2. How would you store a user's alarm at 7:00?**
Local time plus zone id, computing the next instant when scheduling.

**Q3. Why inject a `Clock`?**
To test expiry, boundaries and daylight saving deterministically.

---

## 9. Cheat-sheet

> - Past: `Instant`. Future local: time + zone id
> - UTC inside, convert at the edge
> - Half-open ranges
> - `yyyy-MM-dd HH:mm`
> - **#1 trap:** `LocalDateTime` as a timestamp

---

## 10. Try it yourself

1. Find the number of hours in 1 November 2026 in New York. *(25.)*
2. Print the next five monthly billing dates for a customer who joined on 31 August.
3. Write `isSameBusinessDay(Instant a, Instant b, ZoneId zone)`.
