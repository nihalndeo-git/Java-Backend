# L125 · Password Storage

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | core |
| **Code** | [`L125_PasswordStorage.java`](./L125_PasswordStorage.java) · `./run.sh 125` |

---

## 1. The problem in plain words

Assume your user table will leak one day. Password storage is about how little the thief learns when it does.

## 2. Mental model

Never store what can be turned back into the password. Store a **slow, salted, one-way** hash, and check a login by hashing the attempt the same way.

| Choice | Verdict |
|---|---|
| Plaintext, or encryption | one leak or one key exposes everyone |
| SHA-256, MD5 | far too fast: billions of guesses a second on a GPU |
| Salted fast hash | stops lookup tables, not guessing |
| **Argon2id, scrypt, bcrypt, PBKDF2** | slow by design |

## 3. The parts

- **Salt:** random per user, stored beside the hash. Equal passwords get different hashes.
- **Work factor:** tunable slowness. OWASP suggests PBKDF2-HMAC-SHA256 at 600,000 iterations; Argon2id is its first choice.
- **Pepper:** an extra secret kept **outside** the database.
- bcrypt only reads the first 72 bytes.

## 4. In real backend work

Use the library, do not write your own. Spring Security's `DelegatingPasswordEncoder` stores `{bcrypt}$2a$10$…`, so the algorithm can change later: **re-hash at the next successful login**.

## 5. Around the hash

Rate-limit attempts, check new passwords against breached lists, offer multi-factor, and give the **same message** for "no such user" and "wrong password". Reset links must be random, single use and short-lived.

## 6. Traps

| Trap | Effect |
|---|---|
| One salt for all users | cracking is shared across the table |
| `equals` on secrets | response time can leak how much matched |
| Passwords in request logs | hashing was pointless |
| Forced monthly changes | weaker, patterned passwords |

## 7. Interview questions

**Q1. Why is slow good?** A login pays it once; an attacker pays it for every guess.

**Q2. Is the salt secret?** No. Its job is uniqueness.

**Q3. Hashing against encryption?** Encryption is reversible with a key; hashing is not.

## 8. Cheat-sheet

> - Slow + salted + one-way
> - Constant-time compare
> - Upgrade on login
> - **#1 trap:** a fast hash

## 9. Try it yourself

1. Add a pepper with `Mac`.
2. Store `iterations:salt:hash` as one string and parse it.
