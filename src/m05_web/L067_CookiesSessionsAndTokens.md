# L067 · Cookies, Sessions and Tokens

| | |
|---|---|
| **Module** | Networking and HTTP |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L067_CookiesSessionsAndTokens.java`](./L067_CookiesSessionsAndTokens.java) · `./run.sh 67` |

---

## 1. The problem in plain words

HTTP forgets you after every request. To stay logged in, the client must send something each time that tells the server who it is. The only questions are **what** it sends and **where** the truth lives.

---

## 2. Cookies: the carrier

The server sends `Set-Cookie`; the browser stores it and sends it back **automatically**.

| Attribute | Protects against |
|---|---|
| `HttpOnly` | scripts reading the cookie (limits XSS damage) |
| `Secure` | being sent over plain HTTP |
| `SameSite=Lax` / `Strict` | being sent with requests started by another site (CSRF) |
| `Max-Age` | living for ever |

"Automatically" is both the convenience and the danger: another site can make your browser send it. That is **CSRF**.

---

## 3. Session or token?

| | Server session | Signed token (JWT) |
|---|---|---|
| Client holds | a random id | the data plus a signature |
| Server looks up | yes, in a shared store | no, it only verifies |
| Log out / ban now | delete the row | **hard**: valid until it expires |
| Size | tiny | grows with the claims |
| Fits | web applications | service to service, several services |

A JWT is **signed, not encrypted**: anyone can read it. Never put secrets in it.

---

## 4. Verifying a token

1. Check the signature with **your** expected algorithm. Never take the algorithm from the token.
2. Check expiry, issuer and audience.
3. Only then read the claims.

The usual compromise: **short access token** (minutes) plus a **refresh token** kept server-side, which can be revoked.

---

## 5. Where does a browser app keep a token?

`localStorage` is readable by any script on the page. An `HttpOnly` cookie is not, but then you need CSRF protection. There is no free option; for a browser app the cookie is the common recommendation.

---

## 6. Interview answers

- **"Sessions with many servers?"** Shared store (Redis) or stateless tokens. Sticky routing alone loses sessions when a server dies.
- **"How do you log out with JWT?"** You cannot recall it: short lifetime, plus a deny list for urgent cases, which brings state back.

## 7. Cheat-sheet

> - Cookie = carrier · session = state on the server · token = state in the client
> - `HttpOnly; Secure; SameSite`
> - Signed ≠ secret
> - **#1 trap:** decoding a JWT and trusting it without verifying

## 8. Try it yourself

1. Change one letter of the payload and verify. Which line rejects it?
2. Why compare signatures with `MessageDigest.isEqual`?
3. Design "log out everywhere" for tokens. *(Keep a per-user version number in the token and on the server.)*
