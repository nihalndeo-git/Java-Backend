# L120 · Versioning and Compatibility

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | core |
| **Code** | [`L120_VersioningAndCompatibility.java`](./L120_VersioningAndCompatibility.java) · `./run.sh 120` |

---

## 1. The problem in plain words

You can redeploy your server this afternoon. You cannot redeploy the app on someone's phone. Old clients keep calling, so the API must change without breaking them.

## 2. Safe against breaking

| Safe (additive) | Breaking |
|---|---|
| New endpoint | Removing or renaming a field |
| New **optional** request field | New **required** request field |
| New response field | Changing a type (`"5"` to `5`) |
| | Changing meaning, units or defaults |
| | A new enum value that old clients cannot handle |

## 3. Tolerant reader

A client should read what it needs and ignore the rest. One that fails on unknown fields turns every safe change into a breaking one.

## 4. Ways to version

| Style | Example | Trade-off |
|---|---|---|
| Path | `/v2/orders` | obvious and easy to route; copies whole surfaces |
| Header | `Api-Version: 2` | clean URLs; easy to forget, harder to test |
| Date pinned per client | `2026-03-01` | fine-grained; needs transformation layers |

## 5. Expand, migrate, contract

To rename `name` to `fullName`:
1. **Expand:** send and accept both.
2. **Migrate:** move clients, and watch usage of the old field.
3. **Contract:** remove the old one when usage is zero.

The same three steps work for database columns during a rolling deploy.

## 6. In real backend work

Keep one current internal model and convert at the edge for old versions. Announce removal with the `Deprecation` and `Sunset` response headers, and log which clients still use what: without that you never know when removal is safe.

## 7. Traps

| Trap | Effect |
|---|---|
| `/v2` for every small change | many versions to patch and test |
| Tightening validation | requests that worked yesterday now fail |
| Changing error codes | client retry logic silently changes |
| Removing on a date without usage data | an outage for someone |

## 8. Interview questions

**Q1. Is adding a field breaking?** Not for tolerant readers; yes for strict schema validation on the client.

**Q2. How do you retire v1?** Measure use, announce, set headers, contact owners, brown-out briefly, remove.

**Q3. Why is a new enum value risky?** Old code has no branch for it.

## 9. Cheat-sheet

> - Add, do not change
> - Expand, migrate, contract
> - Ignore unknown fields
> - **#1 trap:** stricter validation is breaking

## 10. Try it yourself

1. Add a `status` enum and give the old reader an `UNKNOWN` fallback.
2. Is widening a field from `int` to `long` safe? *(Not for every client language.)*
