# L003 · equals and hashCode

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | basic |
| **Asked in interviews** | very often; a favourite way to find out whether you really know collections |
| **Code** | [`L003_EqualsAndHashCode.java`](./L003_EqualsAndHashCode.java) · `./run.sh 3` |

---

## 1. The problem in plain words

Two objects both represent product "A1". Are they equal? By default Java says **no**: `Object.equals` is `==`. For things identified by their **value** (an id, money, a date range) you must say what equality means, and if you use them in a `HashMap` or `HashSet` you must say it in **two** places.

---

## 2. Mental model

A `HashMap` is a wall of pigeon holes.

1. `hashCode` picks **which hole** to look in.
2. `equals` picks **which item inside that hole** is yours.

If two equal objects give different hash codes, you look in the wrong hole and never even call `equals`.

```
 key.hashCode() ──▶ bucket index ──▶ [ entry ] ─▶ [ entry ] ─▶ ...
                                       equals?      equals?
```

---

## 3. The contract

### equals must be
| Property | Meaning |
|---|---|
| reflexive | `x.equals(x)` |
| symmetric | `x.equals(y)` ⇔ `y.equals(x)` |
| transitive | x=y and y=z ⇒ x=z |
| consistent | same answer while nothing relevant changes |
| non-null | `x.equals(null)` is false |

### hashCode must
1. Return the same value while the fields used by `equals` are unchanged (within one run of the program).
2. Return the **same** value for objects that are `equals`.

It does **not** have to differ for unequal objects. That only affects speed.

| | hashes same | hashes differ |
|---|---|---|
| **equals true** | required | **contract broken** |
| **equals false** | allowed (collision) | ideal |

---

## 4. The journey: naive → correct → robust

### Stage 1: override nothing
Two `new NaiveSku("A1")` are different. A set holds both; a lookup with a fresh key fails.

### Stage 2: override equals only
Looks right in a unit test that calls `equals` directly. In a `HashSet` it still fails, because the inherited `hashCode` is based on identity. **This is the most common form of the bug.**

### Stage 3: override both, on a mutable field
```java
set.add(key);      // stored in the bucket for "A1"
key.code = "B2";   // the entry does not move
set.contains(key); // looks in the bucket for "B2" → false
```
The object is in the set and unreachable by lookup or removal.

### Stage 4: immutable value
```java
record Sku(String code) { }
```
A record generates `equals`, `hashCode` and `toString` from all its components, and the fields are final. It is the default choice for value types.

Before records, you would write:
```java
@Override public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Sku other)) return false;
    return code.equals(other.code);
}
@Override public int hashCode() {
    return Objects.hash(code);
}
```

> A record with an array component compares the **reference** of the array, not its contents. A record with a mutable list can still change its hash. Records are only as immutable as what you put in them.

---

## 5. Watch it happen

Run `./run.sh 3`. Predict the set sizes in parts 1, 2 and 4.

**Part 5** gives every object the hash `42`. Everything lands in one bucket, so each insert must be told apart from the others already there: about **500,000** `equals` calls for 1,000 items, the signature of O(n²) work. Java 8 and later turn a very full bucket into a balanced tree, which softens the worst case, especially when keys are `Comparable`, but it remains far slower than good spreading (lesson 12).

**Part 6** is a real production trap with money:

| Set type | Uses | `2.0` and `2.00` are |
|---|---|---|
| `HashSet` | `hashCode` + `equals` | different |
| `TreeSet` | `compareTo` | the same |

---

## 6. Traps

| Trap | Consequence |
|---|---|
| `public boolean equals(Sku o)` | **Overload**, not override. Collections ignore it. `@Override` catches this |
| equals without hashCode | duplicates and failed lookups |
| Mutable fields in the hash | entries lost inside the map |
| `getClass()` against `instanceof` | `instanceof` with subclasses can break symmetry; `getClass()` stops a subclass ever being equal to its parent |
| Subclass adds a field to equality | no way to keep the full contract: prefer composition |
| Lombok `@EqualsAndHashCode` on a JPA entity | hashes change when the id is assigned; may trigger lazy loading |

### The symmetry break, concretely
`Point.equals` compares x and y. `ColorPoint extends Point` also compares colour. Then `point.equals(red)` is true while `red.equals(point)` is false.

---

## 7. In a real backend

- **De-duplication** of events or requests in a set silently does nothing.
- **Cache keys**: a key class without these methods gives a 0% hit rate and a growing map.
- **JPA entities**: compare by a stable business key, or by id with a constant `hashCode` (module 9).

---

## 8. Interview questions

**Q1. Why override both?**
Hash collections find the bucket with `hashCode` and the entry with `equals`. Equal objects must reach the same bucket.

**Q2. Can two unequal objects share a hash code?**
Yes. That is a collision; `equals` separates them.

**Q3. What if `hashCode` returns a constant?**
Correct but slow: everything shares one bucket.

**Q4. Why is `String` a good map key?**
Immutable, with a well-defined `equals`, and it caches its hash.

**Q5. You mutate a key that is already in a map. What happens?**
It stays in the old bucket. Lookups with it fail, and you cannot remove it by key. Iteration still finds it.

**Q6. Why does `31` appear in hand-written hash functions?**
It is an odd prime that mixes well enough, and `31 * i` can be computed as `(i << 5) - i`. Nothing magic.

---

## 9. Cheat-sheet

> - Override **both or neither**, always with `@Override`
> - Equal objects ⇒ equal hashes (not the reverse)
> - Use only **immutable** fields
> - Prefer a **record**
> - `BigDecimal`: compare money with `compareTo`
> - **#1 trap:** a mutable key

---

## 10. Try it yourself

1. Add `hashCode` to `HalfSku`. Which check fails now? *("The set still keeps both.")*
2. Write `Point` and `ColorPoint` and demonstrate the symmetry break.
3. In part 5, make `hashCode` return `id`. How many `equals` calls now, and why? *(Close to none: `HashMap` compares the stored hash before it calls `equals`, so keys with different hashes never reach it.)*
4. Write a `Money(BigDecimal amount, String currency)` record where `2.0` equals `2.00`. *(Normalise in the compact constructor, for example `amount = amount.stripTrailingZeros();`.)*
