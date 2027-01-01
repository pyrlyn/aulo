---
status: todo
priority: P0
complexity: 4
readiness: 0%
agent:
---

# T12.5. aulo-chat: streamed markdown and tool-call cards

Stage: S12 · Area: apps · Depends on: T12.4, T4.8 · Blocks: 3 task(s)

The chat view shows answers as markdown while they stream, tool calls as collapsible cards with their output, inline screenshots, and a copy action. Streamed text and stop exist since T12.22. Everything from the model or a tool stays untrusted: raw HTML is not rendered, remote images are not loaded, and the caps per message stay.

Spec §12.1 says that model output is drawn as plain text; the same pull request changes it. Tool-call cards have no design in `aulo-chat/design/` yet: the creator agrees one before the UI is written.

Done when:

- UI tests on recorded event logs cover markdown cut in the middle of a block, a failed tool call and a capped output
