---
status: todo
priority: P0
complexity: 3
readiness: 0%
agent:
---

# T12.7. aulo-chat: approvals and takeover

Stage: S12 · Area: apps · Depends on: T12.5, T5.3 · Blocks: 0 task(s)

Inline approval cards (action, risk, why; once, always or never), a takeover banner, and a system notification while the app is in the background, on every platform. An answer is always a click or a key; the client never forwards a spoken yes for a call that needs a click.

`aulo-chat/design/` has no screen for this yet: the creator agrees a design before the UI is written, and its file joins that folder.

Done when:

- UI tests cover each answer and an approval another client already decided
- a fake notifier shows when a notification is raised, and that its text carries no command output
