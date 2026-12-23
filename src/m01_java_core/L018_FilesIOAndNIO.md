# L018 · Files, IO and NIO

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | core |
| **Code** | [`L018_FilesIOAndNIO.java`](./L018_FilesIOAndNIO.java) · `./run.sh 18` |

---

## 1. The problem in plain words

Files and network connections are slow compared with memory, can be bigger than memory, and can fail halfway.

---

## 2. Mental model

Moving water with a bucket (**buffer**) instead of a spoon. And you never need the whole lake in your kitchen: **stream** it.

---

## 3. Under the hood

Each unbuffered `write` can be a **system call**, a switch into the operating system. A buffer collects many bytes and makes one call.

| API | Style |
|---|---|
| `java.io` | streams of bytes or characters, blocking |
| `java.nio.file` | `Path` and `Files`: the modern file API |
| `java.nio` channels and buffers | block transfers, memory mapping, non-blocking sockets with selectors |

`InputStream`/`OutputStream` move **bytes**; `Reader`/`Writer` move **characters**, through a charset.

A `ByteBuffer` has `position`, `limit` and `capacity`; `flip()` turns a written buffer into a readable one.

---

## 4. The journey

**Naive:** `Files.readAllBytes(upload)`. Ten concurrent 500 MB uploads and the process dies.

**Better:** read in chunks or lines.

**Production:** stream from source to destination (`InputStream.transferTo`, `FileChannel.transferTo`), set size limits, write to a temporary file and **rename** it into place, and validate every path.

---

## 5. Watch it happen

The program writes 200,000 bytes one at a time, with and without a buffer. It then tries `../../etc/passwd` against `safeResolve`.

---

## 6. Traps

| Trap | Fix |
|---|---|
| Not closing streams | try-with-resources; `Files.lines` and `Files.walk` too |
| Default charset | state UTF-8 |
| Using a client's filename as a path | generate your own name; keep theirs as data |
| "`close` means it is on disk" | the OS may still cache it; `FileChannel.force` for durability |
| Atomic move across file systems | not supported; make the temp file in the same folder |
| Check `exists`, then create | another process can get in between; use `CREATE_NEW` |

`safeResolve` guards against `..` and absolute paths. It does not follow **symbolic links**; if attackers can create them, also compare `toRealPath()`.

---

## 7. In a real backend

Uploads and downloads go to object storage, streamed. Logs go to standard output and are collected. Local disk in a container disappears on restart.

---

## 8. Interview questions

**Q1. IO against NIO?**
Stream-oriented and blocking, against buffer and channel oriented with non-blocking and selector support.

**Q2. Why buffer?**
Fewer system calls.

**Q3. How do you process a 10 GB file with 512 MB of memory?**
Stream it, keep only the aggregate; for sorting, sort chunks and merge them.

---

## 9. Cheat-sheet

> - `Path` + `Files`
> - Stream, buffer, close
> - UTF-8 explicit
> - Temp file then atomic move
> - **#1 trap:** reading whole files into memory

---

## 10. Try it yourself

1. Print the 3 most frequent words in a file, reading it line by line.
2. Copy a file with a 1-byte, then an 8 KB, buffer and time both.
3. Add a symbolic link inside the folder that points outside. Does `safeResolve` catch it? *(No.)*
