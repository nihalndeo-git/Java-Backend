# L112 · Relationships

| | |
|---|---|
| **Module** | JPA and Hibernate |
| **Level** | core |
| **Code** | [`L112_Relationships.java`](./L112_Relationships.java) · `./run.sh 112` |

---

## 1. The problem in plain words

Objects point at each other; tables use foreign keys. You tell JPA which field owns the key.

## 2. The mappings

```java
@Entity class Order {
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Item> items = new ArrayList<>();

    void add(Item i) { items.add(i); i.setOrder(this); }     // keep both sides true
}

@Entity class Item {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;                                      // the OWNING side
}
```

## 3. Owning side

The side with the foreign key (`@ManyToOne`) decides what is written. `mappedBy` marks the **inverse** side: adding to that list alone changes nothing in the database.

## 4. Cascade and orphan removal

`cascade` passes operations (persist, remove) to children. `orphanRemoval` deletes a child taken out of the collection. Use them only where the child belongs entirely to the parent. Never cascade remove from the "many" side towards a shared parent.

## 5. Many to many

Prefer an explicit join **entity** as soon as the link has data (date, quantity). With `@ManyToMany` use a `Set`.

## 6. Traps

| Trap | Effect |
|---|---|
| Setting only the inverse side | foreign key stays null |
| `@ManyToOne` left at its default | eager loading everywhere |
| `toString` / `equals` following both directions | stack overflow or surprise queries |
| Returning entities as JSON | endless recursion |

## 7. Interview questions

**Q1. What does `mappedBy` mean?**
The relationship is owned by that field on the other side.

**Q2. `cascade = REMOVE` against `orphanRemoval`?**
The first acts when the parent is deleted; the second also when a child is merely removed from the collection.

**Q3. Is a bidirectional relation always needed?**
No. Add the inverse side only if you navigate it.

## 8. Cheat-sheet

> - Foreign key side owns
> - Helper method sets both
> - Cascade only for true parts
> - **#1 trap:** updating the inverse side only

## 9. Try it yourself

1. Add `remove(item)` with orphan removal.
2. Model enrolment between students and courses with a date.
3. Why not cascade from `Item` to `Order`?
