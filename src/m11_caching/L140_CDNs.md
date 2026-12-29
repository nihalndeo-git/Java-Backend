# L140 · CDNs

| | |
|---|---|
| **Module** | Caching and Redis |
| **Level** | basic |
| **Code** | [`L140_CDNs.java`](./L140_CDNs.java) · `./run.sh 140` |

---

## 1. The problem in plain words

A user in Sydney and a server in Frankfurt are a long round trip apart, whatever you optimise. A **CDN** keeps copies in many places close to users.

## 2. How it works

The request goes to the nearest **edge**. Hit: answered there. Miss: the edge fetches from your **origin** and may keep the copy.

## 3. `Cache-Control` is your steering wheel

| Directive | Meaning |
|---|---|
| `max-age=60` | fresh for 60 seconds |
| `s-maxage=600` | the same, but for shared caches only |
| `private` | only the user's browser may keep it |
| `no-store` | nobody keeps it |
| `no-cache` | may keep it, must **revalidate** before use |
| `immutable` | will never change |
| `stale-while-revalidate=30` | serve the old copy while fetching a new one |

## 4. In real backend work

- Static files: put a content hash in the name (`app.3f9a.js`) and cache for a year. Deploying changes the name, so no purge is needed.
- HTML and public API reads: short TTL with revalidation.
- Anything personal: `private` or `no-store`.
- `Vary: Accept-Encoding, Accept-Language` makes separate copies; `Vary: Cookie` or `User-Agent` destroys the hit rate.

A CDN also absorbs traffic spikes, terminates TLS near the user and filters attacks.

## 5. Traps

| Trap | Effect |
|---|---|
| `public` on a personal response | users see each other's data |
| Long TTL on an unversioned file | old script with new HTML |
| Relying on purge for correctness | purges take time and browsers ignore them |
| Origin open to the internet | attackers walk around the CDN |

## 6. Interview questions

**Q1. `no-cache` against `no-store`?** Revalidate every time, against never keep.

**Q2. How do you update a cached asset?** Change its URL.

## 7. Cheat-sheet

> - Hashed names + long TTL
> - Personal data: never shared-cached
> - The cache key decides who shares a copy
> - **#1 trap:** caching a logged-in page publicly

## 8. Try it yourself

1. Add `stale-while-revalidate` to the edge.
2. Add language to the cache key and count the copies.
