# L128 · Authorisation: RBAC, ABAC and IDOR

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | core |
| **Code** | [`L128_AuthorisationRBACABACAndIDOR.java`](./L128_AuthorisationRBACABACAndIDOR.java) · `./run.sh 128` |

---

## 1. The problem in plain words

Login answers "who are you". **Authorisation** answers "may you do **this**, to **that**". Forgetting the second part is the most common serious API bug.

## 2. IDOR

```
GET /invoices/1001     mine
GET /invoices/1002     somebody else's, and it works
```

Insecure direct object reference, which OWASP's API list calls **BOLA** and ranks first. The fix is to check ownership every time, best inside the query:

```sql
SELECT * FROM invoice WHERE id = ? AND tenant_id = ?
```

## 3. Models

| Model | Rule | Good for |
|---|---|---|
| RBAC | role → permissions | most applications |
| ABAC | rules over user, resource and context | "managers approve up to 10,000 in their own region" |
| ReBAC | relationships | document sharing |

Roles rarely answer "which records", so pair RBAC with ownership checks.

## 4. Three levels to check

1. **Function:** may you call this endpoint?
2. **Object:** may you touch this record?
3. **Property:** may you read or set this field? Binding the whole request onto an entity lets a caller send `"role": "admin"` (mass assignment).

## 5. In real backend work

Deny by default. Put checks on the server, close to the data (`@PreAuthorize`, repository filters, database row-level security). Take the tenant from the verified token, never from the request. Test with **two users**: A's token, B's ids. That is a cheap, high-value QA case.

## 6. Traps

| Trap | Effect |
|---|---|
| Hiding the button only | the API still accepts the call |
| Random UUIDs as protection | ids leak through logs, links and other endpoints |
| Checked on `GET`, not on `DELETE` | partial protection |

## 7. Interview questions

**Q1. 403 or 404 for another tenant's record?** 404 avoids confirming it exists.

**Q2. Roles in the JWT: any risk?** They stay until the token expires.

## 8. Cheat-sheet

> - Authenticate once, authorise every time
> - Filter by owner in the query
> - Allow-list writable fields
> - **#1 trap:** trusting an id from the client

## 9. Try it yourself

1. Add a `support` role that may read across tenants, with an audit line.
2. Write the two-user test for an update endpoint.
