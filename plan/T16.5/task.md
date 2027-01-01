---
status: todo
priority: P1
complexity: 2
readiness: 0%
agent:
---

# T16.5. Check on Windows that only the owner reaches the local endpoint

Stage: S3 · Area: api · Depends on: none · Blocks: 0 task(s)

The 2026-10-07 audit asked for an owner check on a Windows named pipe. The Kotlin server has no named pipe: on Windows it listens on the same Unix socket path as elsewhere (T3.3), and the code the audit named is gone. That listener is compiled and linked for Windows; the check has not been run there yet.

Done when:

- a test on Windows shows that the local endpoint serves the daemon's user and refuses another account
- spec.md and docs/threat-model.md describe the endpoint Windows uses
