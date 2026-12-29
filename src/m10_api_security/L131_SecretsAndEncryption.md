# L131 · Secrets and Encryption

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | core |
| **Code** | [`L131_SecretsAndEncryption.java`](./L131_SecretsAndEncryption.java) · `./run.sh 131` |

---

## 1. The problem in plain words

Passwords, API keys and encryption keys are what turn a bug into a disaster. Keep them out of code, encrypt what matters, and be ready to replace them.

## 2. Three things that are not the same

| | Reversible | Needs a key | Purpose |
|---|---|---|---|
| Encoding (Base64) | yes | no | transport, **no secrecy** |
| Hashing | no | no | integrity, passwords (slow ones) |
| Encryption | yes | yes | secrecy |

## 3. Secrets

- Never in git, images or logs.
- Deliver them at runtime from a secret manager (Vault, AWS or GCP secret managers) or the platform.
- Give each service its own, with least privilege.
- **Rotate** them, supporting old and new during the change.
- Leaked? **Revoke first.** Deleting the commit does not un-leak it.

## 4. Encryption

**In transit:** TLS, including between your own services. **At rest:** disk encryption covers a stolen disk; field-level encryption also covers someone who can query the database.

Use an authenticated cipher such as **AES-GCM**: it hides data and detects changes. A GCM **nonce must never repeat** with the same key.

## 5. Envelope encryption

Encrypt data with a **data key**; encrypt that key with a **master key** held in a KMS. Store the wrapped data key beside the data. Rotating the master key means re-wrapping small keys, not re-encrypting everything.

## 6. Traps

| Trap | Effect |
|---|---|
| Key stored next to the data, unwrapped | no protection |
| `Cipher.getInstance("AES")` | in common Java providers this means ECB, which leaks patterns |
| Inventing your own scheme | subtle, total failure |
| Secrets in command-line arguments | visible in the process list |

## 7. Interview questions

**Q1. Are environment variables safe?** Better than code, but they can appear in dumps and child processes.

**Q2. Symmetric against asymmetric?** One shared key, fast; a key pair, used to exchange keys and to sign.

## 8. Cheat-sheet

> - Encoding is not encryption
> - AES-GCM, fresh nonce
> - Rotate; revoke on leak
> - **#1 trap:** a secret in git

## 9. Try it yourself

1. Add additional authenticated data (a record id) and move the ciphertext to another record.
2. Why does that protect against swapping rows?
