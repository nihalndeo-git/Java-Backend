# L127 · OAuth 2.0 and OpenID Connect

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | advanced |
| **Code** | [`L127_OAuth20AndOpenIDConnect.java`](./L127_OAuth20AndOpenIDConnect.java) · `./run.sh 127` |

---

## 1. The problem in plain words

An app wants to read your calendar. Giving it your password would give it everything, for ever. **OAuth** gives it a limited, revocable token instead. **OpenID Connect** adds "and here is who logged in".

## 2. The four roles

**Resource owner** (you) · **client** (the app) · **authorisation server** (where you log in) · **resource server** (the calendar API).

## 3. Authorisation code flow with PKCE

1. The client invents a random `code_verifier` and sends its hash, the `code_challenge`.
2. You log in **at the authorisation server** and consent.
3. It redirects back with a one-time `code`.
4. The client exchanges `code` **+ verifier** for tokens.

A thief who grabs the code cannot use it without the verifier.

## 4. Other grants

| Grant | Use |
|---|---|
| Client credentials | service to service, no user |
| Device code | TVs and command-line tools |
| Implicit, password | **do not use** |

## 5. The tokens

| Token | For | Read by |
|---|---|---|
| Access | calling the API | the resource server |
| Refresh | getting new access tokens | the authorisation server |
| **ID** (OIDC) | telling the client who logged in | the client |

**Scopes** say what was granted; the API must still check what **this user** may do.

## 6. Traps

| Trap | Effect |
|---|---|
| Wildcard redirect URIs | codes sent to an attacker |
| No `state` check | login CSRF |
| ID token used to call an API | wrong audience |
| "OAuth for login" with an access token | proves access, not identity |

## 7. Interview questions

**Q1. OAuth against OIDC?** Delegated authorisation against authentication built on top.

**Q2. Why a code first and not the token?** The redirect goes through the browser; the token exchange is a direct call.

**Q3. Who validates the access token?** The resource server: signature or introspection, `aud`, `exp`, scope.

## 8. Cheat-sheet

> - Code + PKCE for users
> - Client credentials for machines
> - Exact redirect URIs
> - **#1 trap:** treating scope as permission

## 9. Try it yourself

1. Add `state` and reject a mismatch.
2. Give codes a 60-second lifetime.
