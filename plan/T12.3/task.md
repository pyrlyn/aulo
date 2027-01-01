---
status: todo
priority: P0
complexity: 3
readiness: 0%
agent:
---

# T12.3. aulo-chat: desktop shell

Stage: S12 · Area: apps · Depends on: T12.1 · Blocks: 3 task(s)

What the desktop app needs around the chat on macOS, Windows and Linux: a tray or menu-bar icon with the connection state, closing the window to the tray, one running instance, and an opt-in start of aulod at login. Shared code in `composeApp`'s `jvmMain`; one small adapter per system for the login entry.

Done when:

- the app starts on all three systems and connects to a test daemon
- tests cover the window and tray state, and the login entry each system gets
