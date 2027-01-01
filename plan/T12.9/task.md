---
status: todo
priority: P1
complexity: 3
readiness: 0%
agent:
---

# T12.9. aulo-chat: settings, providers and models

Stage: S12 · Area: apps · Depends on: T12.1, T4.4 · Blocks: 3 task(s)

The settings screen that the other settings cards add their sections to, and its first section: add providers, store keys (sent to the daemon, which keeps them; the client never stores or shows one again), default models per tier.

`aulo-chat/design/` has no screen for this yet: the creator agrees a design before the UI is written, and its file joins that folder.

Done when:

- UI tests over a fake `ConfigService`
- a test shows that a key is not in the client's cache, state or logs after it is sent
