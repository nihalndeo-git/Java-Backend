# L168 · Linux for Backend Engineers

| | |
|---|---|
| **Module** | Testing, DevOps and Observability |
| **Level** | basic |
| **Code** | [`L168_LinuxForBackendEngineers.java`](./L168_LinuxForBackendEngineers.java) · `./run.sh 168` |

---

## 1. The problem in plain words

Your service runs on Linux. When it misbehaves at night, the shell is how you find out why.

## 2. The first five minutes

| Question | Command |
|---|---|
| Load, CPU, memory | `top`, `free -h`, `uptime` |
| Disk full? | `df -h`, `du -sh *` |
| Is it running? | `ps aux`, `systemctl status app` |
| What is listening? | `ss -ltnp` |
| Logs | `journalctl -u app -f`, `tail -f` |
| Open files and connections | `lsof -p <pid>` |
| Java threads and heap | `jstack`, `jcmd <pid> GC.heap_info` |

## 3. Pipes

```bash
awk '$9 >= 500 {print $7}' access.log | sort | uniq -c | sort -rn | head
```

Failing paths, most frequent first. Small tools joined by `|`.

## 4. Processes and signals

`SIGTERM` (15) asks to stop: finish requests, close connections. `SIGKILL` (9) cannot be caught. A process killed by the kernel for memory shows exit code **137** (128 + 9).

## 5. In real backend work

Handle `SIGTERM` for graceful shutdown (`server.shutdown=graceful` in Spring Boot). Run as a non-root user. Know the file descriptor limit (`ulimit -n`): each connection uses one.

## 6. Traps

| Trap | Effect |
|---|---|
| `kill -9` first | no clean shutdown |
| Deleting a large open log | space is not freed until the process closes it |
| `chmod 777` | anyone can change it |

## 7. Interview questions

**Q1. Disk full but `du` finds little?** A deleted file still held open: `lsof | grep deleted`.

**Q2. What is in `chmod 640`?** Owner read and write, group read, others nothing.

## 8. Cheat-sheet

> - `top`, `df`, `ss`, `journalctl`
> - 137 means killed, often memory
> - TERM before KILL
> - **#1 trap:** reaching for `-9`

## 9. Try it yourself

1. Run the pipeline on a log of your own.
2. Convert `rwxr-x---` to a number. *(750.)*
