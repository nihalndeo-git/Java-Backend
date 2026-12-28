# L073 · The Relational Model and Keys

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | basic |
| **Asked in interviews** | very often |
| **Code** | [`L073_TheRelationalModelAndKeys.py`](./L073_TheRelationalModelAndKeys.py) · `./run.sh 73` |

---

## 1. The problem in plain words

Keep a customer's address on every order and one day two orders disagree about where they live. The relational model says: **each fact in one place**, and other tables point to it.

## 2. The words

| Word | Meaning |
|---|---|
| Table (relation) | rows with the same columns; **no order** unless you ask for one |
| Primary key | identifies a row: unique and never null |
| Candidate key | any column set that could be the primary key |
| Foreign key | points to a key in another table; the database checks it |
| Surrogate / natural key | a generated id / a real-world value such as an e-mail |

Prefer a surrogate primary key and put `UNIQUE` on the natural one: e-mails change, ids do not.

## 3. Relationships

| Kind | How |
|---|---|
| One to many | foreign key on the "many" side |
| Many to many | a **join table** with two foreign keys, together the primary key |
| One to one | foreign key that is also unique |

## 4. What happens on delete

`RESTRICT` (refuse), `CASCADE` (delete the children), `SET NULL`. Choose on purpose; a careless cascade removes far more than expected.

## 5. Interview answers

- **"Why foreign keys, if the application checks?"** Every writer is covered, including scripts and bugs, and concurrent ones.
- **"Cost?"** A check on write. Index the referencing column, or deletes on the parent scan the child.

## 6. In real backend work

In JPA the same ideas appear as `@Id`, `@GeneratedValue`, `@ManyToOne`, `@ManyToMany` with a join table. For public identifiers many systems use a UUIDv7 or a separate random reference, so that ids do not reveal volume.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Comma-separated ids in one column | cannot join, index or constrain |
| `int` key on a huge table | runs out near 2.1 billion |
| Cascade delete chosen by habit | silent mass deletion |
| Unindexed foreign key | slow deletes and joins |

---

## 8. Interview questions

**Q1. Primary key against unique constraint?**
One primary key per table, never null. Several unique constraints are allowed and may permit nulls.

**Q2. When a composite key?**
Join tables, where the pair is the identity.

**Q3. Soft delete?**
A `deleted_at` column keeps history, but every query and unique index must then exclude deleted rows.

---

## 9. Cheat-sheet

> - One fact, one place
> - PK = unique + not null · FK = checked pointer
> - Many to many → join table
> - **#1 trap:** relying on row order without `ORDER BY`

## 10. Try it yourself

1. Change the delete rule to `CASCADE` and rerun.
2. Add a `tag` table with a many-to-many link to `orders`.
3. Why is a person's name a poor key?
