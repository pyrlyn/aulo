---
status: todo
priority: P2
complexity: 2
readiness: 0%
agent:
---

# T12.20. aulo-chat: multiple servers

Stage: S12 · Area: apps · Depends on: T12.1 · Blocks: 0 task(s)

`:shared` keeps a list of connections (local daemon, remote servers), each with its own pin, token and cached chats, and switches between them.

Done when:

- a test switches servers and shows that no chat, token or cache entry of one reaches the other
