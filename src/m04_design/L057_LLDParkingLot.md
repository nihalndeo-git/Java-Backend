# L057 · LLD: Parking Lot

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | core |
| **Asked in interviews** | the classic low-level design question |
| **Code** | [`L057_LLDParkingLot.java`](./L057_LLDParkingLot.java) · `./run.sh 57` |

> **Stop.** Take 35 minutes: classes, relations, `enter` and `leave`.

---

## 1. How such an interview runs (45 minutes)

| Minutes | What |
|---|---|
| 5 | clarify requirements, name what is left out |
| 5 | list the entities |
| 10 | classes, relations, interfaces at the points that change |
| 15 | code for the 2 or 3 most important methods |
| 10 | concurrency, extensions, tests |

What is judged is not the number of classes. It is: do you ask, do you separate what changes, does the core work?

---

## 2. Requirements

**In:** several floors; small, medium, large spots; motorbike, car, truck; ticket at the entrance; price by time; several gates at once.
**Out (say it):** reservation, payment provider, display boards, electric charging.

**Good questions:** may a small vehicle use a large spot? Free minutes? A maximum per day? What if the ticket is lost?

---

## 3. Entities

```
ParkingLot ──has──► Spot (floor, number, size)
     │ ──gives──► Ticket (id, vehicle, spot, enteredAt)
     │ ──uses──► SpotPolicy  (interface)  ◄── NearestFirst
     │ ──uses──► Pricing     (interface)  ◄── HourlyPricing
Vehicle (plate, type)       VehicleType ──needs──► Size
```

**Why no classes `Car`, `Truck`, `Motorbike`?** They would have no behaviour of their own, only a different value. An enum with a field is enough. Inheritance is for different **behaviour**. Many candidates lose time here.

---

## 4. What may change?

- Choice of spot: nearest, evenly over floors, near the lift → `SpotPolicy`
- Price: per hour, flat, weekend → `Pricing`
- Time → `Clock`, so that tests need no waiting

Everything else stays simple and concrete.

---

## 5. The core

**`enter`**
1. Is the plate already inside? → error.
2. From the needed size upwards: take the first free spot (`pollFirst`).
3. None → undo step 1, `LotFull`.
4. Create and store the ticket.

**`leave`**
1. `active.remove(id)`: also makes sure each ticket works only once.
2. Compute the price. If that fails, put the ticket back.
3. Free the spot, return the receipt.

A sorted set per size makes finding and freeing O(log n), instead of searching all spots.

---

## 6. Concurrency: the last spot

```
Gate 1: is spot 7 free? yes
Gate 2: is spot 7 free? yes
Gate 1: take 7
Gate 2: take 7      ← two cars, one spot
```
"Look" and "take" must be **one** step. In memory: `pollFirst()` on a `ConcurrentSkipListSet`. In the database: `UPDATE spot SET taken = true WHERE id = ? AND taken = false`, or `FOR UPDATE SKIP LOCKED`.

The program shows both: the version with a gap parks 2 cars on 1 spot; the atomic one gives 50 spots to exactly 50 of 500 cars.

---

## 7. Traps

| Trap | Effect |
|---|---|
| One class per vehicle type | much code, no benefit |
| `ParkingLot` as a singleton | hard to test; the operator buys a second one |
| Price as `double` | rounding errors; calculate in whole cents |
| Not undoing on "full" | the car is regarded as inside forever |
| Freeing the spot before the price is computed | if the computation fails, the ticket is gone and nothing was paid |
| Small vehicles take large spots first | trucks find nothing, although small ones are free |

---

## 8. Extensions they like to ask for

- **Electric charging:** a set of features on the spot (`CHARGER`), and the vehicle states what it needs. Not a new subclass.
- **Lost ticket:** look up by plate; the day maximum as a flat price.
- **Reservation:** a spot has a state (FREE, RESERVED, TAKEN) → state machine (lesson 55), and a reservation with an expiry time.
- **Several sites:** `ParkingLot` gets an id, and a search service sits above them.
- **Display "42 free":** an event on `enter`/`leave` (observer, lesson 50).

---

## 9. Interview questions

**Q1. Which patterns do you use, and why?**
Strategy for price and choice of spot, because these change for business reasons. No factory and no singleton, because nothing here needs them. (Naming a pattern you **left out** makes a good impression.)

**Q2. How do you test the price?**
With a clock you can set, at the borders: 10, 11, 60, 61 minutes, 24 hours.

**Q3. The server restarts. What happens?**
Everything in memory is gone. Tickets and spots belong in a database; the classes stay the same behind a repository interface.

---

## 10. Cheat-sheet

> - Ask, entities, what changes, core, concurrency
> - Enum with data instead of subclasses
> - Take a spot atomically; a ticket works only once
> - **#1 trap:** check first, then take

---

## 11. Try it yourself

1. Write `EvenFloors`, which prefers the emptiest floor. Is a `Comparator` still enough? *(No: the order depends on the current state. The interface has to change to `Optional<Spot> choose(...)`.)*
2. Add a price for the weekend without touching `ParkingLot`.
3. Design a cinema seat booking the same way. What is the same, what is different? *(You choose a **particular** seat, and it is held for 10 minutes while paying.)*
