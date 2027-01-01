---
status: todo
priority: P1
complexity: 4
readiness: 0%
agent:
---

# T7.9. TTS: sherpa-onnx (Kokoro, Matcha, VITS)

Stage: S7 · Area: speech · Depends on: T7.3, T0.5 · Blocks: 1 task(s)

Default local TTS. Kokoro (Apache-2.0 weights) with voice list; sentence-chunked streaming synthesis so the first sentence plays while the rest is generated.

Done when:

- time-to-first-audio test within the budget
