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

## 6. Cheat-sheet

> - One fact, one place
> - PK = unique + not null · FK = checked pointer
> - Many to many → join table
> - **#1 trap:** relying on row order without `ORDER BY`

## 7. Try it yourself

1. Change the delete rule to `CASCADE` and rerun.
2. Add a `tag` table with a many-to-many link to `orders`.
3. Why is a person's name a poor key?
