# L068 · Build an HTTP Server From Sockets

| | |
|---|---|
| **Module** | Networking and HTTP |
| **Level** | core |
| **Asked in interviews** | sometimes |
| **Code** | [`L068_BuildAnHTTPServerFromSockets.java`](./L068_BuildAnHTTPServerFromSockets.java) · `./run.sh 68` |

---

## 1. The problem in plain words

Spring hides what a web server does. Underneath it is small: wait for a connection, read text, write text. Build it once and framework errors stop being mysterious.

---

## 2. The four calls

```
ServerSocket(port)   claim a port
accept()             wait for a client (blocks)
read the request     bytes from the stream
write the response   bytes back, then close or keep alive
```

---

## 3. The message format

```
GET /hello HTTP/1.1\r\n          request line
Host: localhost\r\n              headers
\r\n                             empty line = headers end
                                 body, length given by Content-Length
```

TCP delivers a **stream of bytes, not messages** (lesson 62). The empty line and `Content-Length` are how the receiver knows where a message ends.

---

## 4. One thread per connection

If `accept` and handling share one thread, one slow client blocks everybody. Hand each connection to another thread. Platform threads are expensive in the thousands; **virtual threads** (Java 21) make thread-per-connection cheap again.

---

## 5. What a real server adds

| Missing here | Why it matters |
|---|---|
| Read timeout | a silent client holds the connection for ever |
| Size limits on line, headers, body | otherwise memory is the attacker's |
| Keep-alive | a new connection per request is slow |
| Limit on concurrent connections | overload needs a refusal, not a crash |
| TLS, chunked bodies, parsing edge cases | use Tomcat, Netty or Jetty in production |

## 6. Interview answers

- **"What is the backlog?"** Connections the kernel has completed but `accept` has not taken yet. When full, new ones are dropped or refused.
- **"How many connections can one port take?"** A connection is identified by both addresses and ports, so one listening port serves very many; the limits are memory and file descriptors.

## 7. Cheat-sheet

> - listen → accept → read → write
> - Headers end at an empty line; body by `Content-Length`
> - Virtual thread per connection
> - **#1 trap:** assuming one `read` returns the whole request

## 8. Try it yourself

1. Add `/time`.
2. Handle connections on the accepting thread and see the slow-client check fail.
3. Add a read timeout with `socket.setSoTimeout`.
