---
status: todo
priority: P2
complexity: 2
readiness: 0%
agent:
---

# T5.13. Threat model

Stage: S5 · Area: safety · Depends on: T5.1 · Blocks: 0 task(s)

docs/threat-model.md: trust boundaries (model, tools, MCP servers, plugins, web content, remote clients), STRIDE per boundary, and the guard that covers each threat.

The document exists, but it was written for the Rust workspace: every `test:` guard names a file under `modules/`, which the reset removed, and the local-endpoint section describes a Windows named pipe where aulod now opens a Unix socket. Map each guard to the Kotlin test that covers it today, or to the task that will.

Done when:

- every guard in the doc points to a test or task that exists
- the local-endpoint section describes the listener aulod has
