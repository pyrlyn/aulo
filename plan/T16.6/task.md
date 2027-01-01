---
status: todo
priority: P2
complexity: 2
readiness: 0%
agent:
---

# T16.6. Drive the unused store surface through aulod

Stage: S4 · Area: store · Depends on: T4.8, T5.3, T5.9 · Blocks: 0 task(s)

aulod opens the database and serves `ChatService` over it, so the finding of the 2026-10-07 audit that it never does is out of date. Still without a caller outside tests in `:aulo-store`: `createBot`, `appendMessage`, `recordToolCall` and `recordUsage`, which the turn loop (T4.8) will call, and the grants and audit methods, which wait for approvals (T5.3) and the audit log (T5.9).

Done when:

- an integration test drives a stored turn and one grant through `aulod`
- a store method that still has no caller then is removed
