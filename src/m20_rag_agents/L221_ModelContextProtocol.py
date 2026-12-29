"""L221: the JSON-RPC exchange behind a tool server. Run: ./run.sh 221"""
import json


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    TOOLS = {"add": {"description": "Add two integers", "required": ["a", "b"]}}

    def handle(line):
        try:
            request = json.loads(line)
        except ValueError:
            return {"jsonrpc": "2.0", "id": None, "error": {"code": -32700, "message": "parse error"}}
        reply = {"jsonrpc": "2.0", "id": request.get("id")}
        method, params = request.get("method"), request.get("params", {})
        if method == "tools/list":
            reply["result"] = {"tools": [{"name": n, "description": t["description"]} for n, t in TOOLS.items()]}
        elif method == "tools/call":
            args = params.get("arguments", {})
            missing = [k for k in TOOLS["add"]["required"] if k not in args]
            if params.get("name") not in TOOLS:
                reply["error"] = {"code": -32602, "message": "unknown tool"}
            elif missing:
                reply["result"] = {"isError": True, "content": [{"type": "text", "text": "missing " + ", ".join(missing)}]}
            else:
                reply["result"] = {"content": [{"type": "text", "text": str(args["a"] + args["b"])}]}
        else:
            reply["error"] = {"code": -32601, "message": "method not found"}
        return reply

    def rpc(method, params=None, rid=1):
        return handle(json.dumps({"jsonrpc": "2.0", "id": rid, "method": method, "params": params or {}}))

    check(rpc("tools/list")["result"]["tools"][0]["name"] == "add", "the client discovers the tool")
    call = rpc("tools/call", {"name": "add", "arguments": {"a": 2, "b": 3}}, rid=7)
    check(call["id"] == 7 and call["result"]["content"][0]["text"] == "5", "and calls it; ids match replies")
    check(rpc("tools/call", {"name": "add", "arguments": {"a": 2}})["result"]["isError"], "a tool failure is a result")
    check(rpc("drop/everything")["error"]["code"] == -32601, "a protocol failure is an error")
    check(handle("not json")["error"]["code"] == -32700, "as is bad JSON")
    print("All checks passed.")


if __name__ == "__main__":
    main()
