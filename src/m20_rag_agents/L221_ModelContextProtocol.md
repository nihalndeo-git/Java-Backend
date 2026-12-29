# L221 · Model Context Protocol

| | |
|---|---|
| **Module** | Retrieval and Agents |
| **Level** | core |
| **Code** | [`L221_ModelContextProtocol.py`](./L221_ModelContextProtocol.py) · `./run.sh 221` |

---

## 1. The problem in plain words

Every AI app wrote its own glue for every system. The **Model Context Protocol** is a common plug: write a server once, use it from any compatible client.

## 2. Parts

**Host** (the AI application) contains **clients**, each connected to a **server** that exposes:

| Primitive | What | Controlled by |
|---|---|---|
| **Tools** | actions to call | the model |
| Resources | data to read | the application |
| Prompts | reusable templates | the user |

## 3. The wire

JSON-RPC 2.0, over **stdio** for local servers or **streamable HTTP** for remote ones. Start: `initialize` and capability negotiation; then `tools/list` and `tools/call`.

```json
{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"get_weather","arguments":{"city":"Pune"}}}
```

Official SDKs exist for several languages; check the specification for current details.

## 4. Security

A server is **code you are trusting**, and its tool descriptions and results reach the model. Install only from sources you trust, grant narrow credentials, require approval for changes, and watch for injected instructions in results.

## 5. Traps

| Trap | Effect |
|---|---|
| Connecting every server | context full of tool definitions |
| Logging to stdout on a stdio server | breaks the protocol |
| Broad tokens | one injection reaches everything |

## 6. Interview questions

**Q1. MCP against function calling?** Function calling is how a model asks; MCP is how tools are packaged and discovered.

**Q2. Local against remote?** A child process over stdio, against an HTTP service with authentication.

## 7. Cheat-sheet

> - Write once, plug into many
> - Tools, resources, prompts
> - JSON-RPC
> - **#1 trap:** trusting any server

## 8. Try it yourself

1. Add `resources/list`.
2. Reject calls before `initialize`.
