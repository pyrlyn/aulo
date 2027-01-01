---
status: todo
priority: P1
complexity: 4
readiness: 0%
agent:
---

# T0.6. Spike: echo cancellation

Stage: S0 · Area: spike · Depends on: T0.3 · Blocks: 2 task(s)

Compare macOS Voice Processing I/O with WebRTC AEC3 (or the Kotlin/Native equivalent). Play TTS through speakers while capturing; measure residual echo and false barge-ins. A historical Rust-era report is in `docs/spikes/aec.md`; re-run or re-verify on the Kotlin/Native stack and update the report.

Done when:

- docs/spikes/aec.md with a recommendation per OS
