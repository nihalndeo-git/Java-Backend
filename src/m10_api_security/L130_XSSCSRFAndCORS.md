# L130 · XSS, CSRF and CORS

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | core |
| **Code** | [`L130_XSSCSRFAndCORS.java`](./L130_XSSCSRFAndCORS.java) · `./run.sh 130` |

---

## 1. The problem in plain words

Three browser problems that are often confused:

- **XSS:** an attacker's script runs **inside your page**.
- **CSRF:** another site makes your browser send a request **with your cookies**.
- **CORS:** the rule for whether another origin's script may **read** your responses.

## 2. XSS

Stored (saved, shown to others), reflected (echoed from the request) or DOM-based (the front end writes input with `innerHTML`). Defences: **encode on output** for the context (templates and React do this by default), sanitise any HTML you must allow, add a `Content-Security-Policy`, and mark session cookies `HttpOnly`.

## 3. CSRF

Browsers attach cookies automatically. Defences:

1. `SameSite=Lax` or `Strict` cookies.
2. A **CSRF token** the other site cannot read.
3. Check the `Origin` header.
4. Never change state on `GET`.

An API authenticated by an `Authorization` header is not exposed to CSRF, because the browser does not add it by itself.

## 4. CORS

An **origin** is scheme + host + port. By default a script cannot read another origin's response. CORS headers **relax** that. A non-simple request first sends a preflight `OPTIONS`.

CORS is **not** access control: curl ignores it, and a simple form post is still sent.

## 5. Traps

| Trap | Effect |
|---|---|
| Echoing any `Origin` with credentials allowed | every site can read your users' data |
| `origin.endsWith("example.com")` | `evilexample.com` passes |
| Filtering `<script>` only | `onerror=` and many others remain |
| Disabling CSRF protection in a cookie-based app | forged requests work |

## 6. Interview questions

**Q1. Does CORS stop CSRF?** No. It controls reading, not sending.

**Q2. Does `HttpOnly` stop XSS?** No, it stops the script reading the cookie; the script can still act as the user.

**Q3. Why can XSS defeat CSRF tokens?** The script runs on your origin and can read them.

## 7. Cheat-sheet

> - XSS: encode on output
> - CSRF: SameSite + token
> - CORS: exact allow-list
> - **#1 trap:** treating CORS as security

## 8. Try it yourself

1. Encode for an HTML attribute that uses single quotes.
2. Which of the three can a `SameSite` cookie help with?
