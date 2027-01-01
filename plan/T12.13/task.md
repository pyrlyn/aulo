---
status: todo
priority: P1
complexity: 3
readiness: 0%
agent:
---

# T12.13. aulo-chat: quick-talk window

Stage: S12 · Area: apps · Depends on: T12.3, T12.8 · Blocks: 0 task(s)

Desktop only: a global hotkey opens a small floating window for one voice or text request.

`aulo-chat/design/` has no screen for this yet: the creator agrees a design before the UI is written, and its file joins that folder.

Done when:

- UI test for the window state
- the hotkey works on macOS, Windows and Linux, or the app says why it cannot (Wayland has no global hotkey without a portal)
