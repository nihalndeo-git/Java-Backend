# L064 · TLS and HTTPS

| | |
|---|---|
| **Module** | Networking and HTTP |
| **Level** | core |
| **Asked in interviews** | often |
| **Code** | [`L064_TLSAndHTTPS.java`](./L064_TLSAndHTTPS.java) · `./run.sh 64` |

---

## 1. The problem in plain words

Between you and the server lie strangers' cables and Wi-Fi. TLS gives three things:

1. **Secrecy:** nobody can read along.
2. **Integrity:** nobody can change anything unnoticed.
3. **Identity:** it is really the shop, not someone pretending.

HTTPS = HTTP inside a TLS connection.

---

## 2. Mental model

Two people agree on a secret in the middle of a crowded square, and everyone hears every word, yet nobody else knows the secret. That is Diffie-Hellman. But are you talking to the **right** person? For that they show an identity card: the certificate.

---

## 3. The TLS 1.3 handshake: one round trip

```
client ─► hello, my key part, the ciphers I know
server ─► my key part  │ from here on encrypted: certificate, signature, finished
client ─► finished + the first HTTP request
```

| Tool | Purpose |
|---|---|
| Key exchange (X25519) | a common secret |
| Signature (ECDSA, RSA) | proof: "this key part is from me" |
| Certificate | proof: "this signature key belongs to shop.test" |
| AES-GCM / ChaCha20 | encrypts the data, and notices changes |

Asymmetric methods are slow, so they are only used at the start. The data itself is encrypted symmetrically.

---

## 4. The chain of trust

```
root CA (in the operating system / in Java's cacerts)
   └─ signs ─► intermediate CA
                  └─ signs ─► shop.test
```
The client checks: signatures up to a known root, **name**, period of validity.

---

## 5. Watch it happen

- Without identity, the browser happily agrees on a key with the attacker.
- The signature fits only the real server's key part.
- A real connection: `TLSv1.3` and the chosen cipher.
- The same certificate, but the name `bank.test` expected: refused.
- **Trap in Java:** a bare `SSLSocket` does **not** check the name. You must set `setEndpointIdentificationAlgorithm("HTTPS")`. HTTP clients do that for you.

---

## 6. Traps

| Trap | Effect |
|---|---|
| "Trust all certificates" because of an error in the test environment | encrypted, but possibly with the attacker. Import the CA instead |
| Intermediate certificate missing on the server | browsers often work, Java and curl do not |
| Certificate expires | the most embarrassing outage; automate and set an alarm |
| TLS ends at the load balancer | behind it plain text; decide deliberately |
| 0-RTT for POST | the first request can be replayed |

`PKIX path building failed` in Java means: the chain does not lead to a root in this JVM's trust store.

---

## 7. Interview questions

**Q1. What can someone on the same Wi-Fi still see?**
IP addresses, size and time of the packets, and usually the host name (SNI, and DNS). Not the path, headers or content.

**Q2. What is forward secrecy?**
Every connection uses fresh keys, which are then thrown away. Whoever steals the server key later cannot read old recordings.

**Q3. What is mTLS?**
The client shows a certificate too. Used between services.

**Q4. Does HTTPS make it slow?**
One more round trip at the start; almost nothing afterwards. Keep connections open.

---

## 8. Cheat-sheet

> - Secrecy, integrity, identity
> - Key exchange + signature + certificate, then symmetric
> - Check: chain, name, date
> - **#1 trap:** switching off the certificate check

---

## 9. Try it yourself

1. `openssl s_client -connect example.com:443 -servername example.com`: read the chain.
2. Remove the endpoint identification line. Which check fails? *(The one with bank.test: it connects.)*
3. Search your test code for `ignoreHTTPSErrors` and `-k`. Is each of them justified?
