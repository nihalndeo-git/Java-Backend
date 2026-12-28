# L088 · NoSQL: Key-Value, Document, Column and Graph

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | core |
| **Code** | [`L088_NoSQLKeyValueDocumentColumnAndGraph.py`](./L088_NoSQLKeyValueDocumentColumnAndGraph.py) · `./run.sh 88` |

---

## 1. The problem in plain words

"NoSQL" is several different things. Each gives up something a relational database does in order to be better at one access pattern.

## 2. The families

| Family | Examples | Great at | Weak at |
|---|---|---|---|
| Key-value | Redis, DynamoDB | get and put by key | querying by value |
| Document | MongoDB | one nested object read and written together | many-to-many |
| Wide column | Cassandra, HBase | huge write rates, queries planned in advance | ad-hoc queries, joins |
| Graph | Neo4j | many hops of relationships | bulk aggregation |

## 3. How modelling changes

Relational: model the **data**, then query it. Wide column: list the **queries**, then make a table for each, duplicating data.

## 4. Choosing

Start relational unless you can name the pattern it cannot serve: write rate beyond one primary, key access at very large scale, or relationships many hops deep. PostgreSQL also stores and indexes JSON (`jsonb`).

## 5. Interview answers

- **"Does NoSQL mean no transactions?"** No. Many offer them, often with a narrower scope.
- **"Schema-less?"** The schema moves into your code; old documents still exist.

## 6. In real backend work

Common mix: PostgreSQL as source of truth, Redis for cache and counters, a search engine for text. Each extra store needs a way to stay in step (outbox or change data capture) and someone to operate it.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Unbounded arrays inside a document | documents outgrow limits and slow down |
| Wide-column table without the query in mind | full cluster scans |
| Treating Redis as durable without configuring it | data lost on restart |
| Two stores written directly by the app | they drift apart |

---

## 8. Interview questions

**Q1. CAP in one line?**
During a network partition, choose between refusing some requests and answering with possibly stale data.

**Q2. When would you embed?**
Read together, bounded in size, owned by the parent.

**Q3. Why is DynamoDB design hard to change?**
The keys are chosen for known queries; a new query may need a new index or table.

---

## 9. Cheat-sheet

> - Pick by access pattern
> - Embed what is read together, reference what changes independently
> - **#1 trap:** choosing for "scale" with a thousand users

## 10. Try it yourself

1. Model a blog post with comments both ways.
2. Which family for "friends of friends who like jazz"?
3. What must the application do when an embedded author name changes?
