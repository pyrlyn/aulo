---
status: todo
priority: P0
complexity: 3
readiness: 0%
agent:
---

# T12.6. aulo-chat: attachments, model picker and push-to-talk

Stage: S12 · Area: apps · Depends on: T12.5 · Blocks: 1 task(s)

Finish the composer: the model list (`aulo-chat/design/model-settings.md`), a real file and image picker per platform in place of the sample files (`aulo-chat/design/attachments.md`), and a push-to-talk button. Images and voice notes can be sent only after `UserTurn` carries attachments, which is open in spec §17.

Done when:

- UI tests cover the model list, staging and removing a picked file, and the three states of the push-to-talk button
