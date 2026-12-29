# L126 · Authentication with Sessions and JWT

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | core |
| **Code** | [`L126_AuthenticationWithSessionsAndJWT.java`](./L126_AuthenticationWithSessionsAndJWT.java) · `./run.sh 126` |

---

## 1. The problem in plain words

HTTP forgets you after every request. After login, something must say "this is still Asha": either a **session id** or a **signed token**.

## 2. Server session

The server stores the data and gives the browser a random, meaningless id in a cookie.

```
Set-Cookie: sid=Qm9…; HttpOnly; Secure; SameSite=Lax; Path=/
```

`HttpOnly`: scripts cannot read it. `Secure`: HTTPS only. `SameSite`: limits cross-site sending. Issue a **new id at login**, or an attacker can plant one beforehand (session fixation). With many servers, keep sessions in Redis.

## 3. JWT

`base64url(header).base64url(payload).signature`

It is **signed, not encrypted**: anyone can read the payload. Verifying means:

1. Use the algorithm **you** expect, never the one the token names (`alg: none`).
2. Check the signature.
3. Check `exp`, `iss` and `aud`.

## 4. Choosing

| | Session | JWT |
|---|---|---|
| Lookup per request | yes | no |
| Revoke now | delete it | hard until expiry |
| Many services | they need the store | they need only the public key (RS256 / ES256) |

The usual JWT design: a short access token (minutes) plus a **refresh token** that is stored, rotated on each use and revocable.

## 5. Traps

| Trap | Effect |
|---|---|
| Secrets or personal data in the payload | readable by anyone holding the token |
| Weak HMAC secret | it can be guessed offline and tokens forged |
| Long-lived access tokens | a stolen one works for weeks |
| Token in `localStorage` | any XSS can read it |

## 6. Interview questions

**Q1. How do you log a user out with JWTs?** Revoke the refresh token; for instant effect keep a deny list of token ids until they expire.

**Q2. HS256 against RS256?** HS shares one secret, so every verifier could also sign. RS keeps signing private.

**Q3. Is a JWT safer than a session?** Not by itself; it trades revocation for statelessness.

## 7. Cheat-sheet

> - Readable, tamper-evident, not secret
> - Pin the algorithm; check `exp`
> - Cookies: HttpOnly, Secure, SameSite
> - **#1 trap:** no way to revoke

## 8. Try it yourself

1. Add an `aud` claim and reject the wrong one.
2. Implement refresh rotation: reusing an old refresh token revokes the family.
