---
status: todo
priority: P1
complexity: 1
readiness: 0%
agent:
---

# T16.3. A speech engine keeps its utterance when `begin` refuses the language

Stage: S7 · Area: speech · Depends on: none · Blocks: 0 task(s)

The contract of `SttEngine` and `TtsEngine` in `:aulo-speech` says that `begin` may be called at any point and implies `cancel`. `HelperStt`, `OpenAiStt`, `HelperTts` and `OpenAiTts` check the language or the voice first and throw `SpeechException.Unsupported` before they cancel, so the utterance or reply in progress survives the refused `begin`. The 2026-10-07 audit found the same order in the retired Rust engine.

Cancel first, then check; a refused request still ends what was in progress.

Done when:

- each of the four engines has a test: `begin` with an unsupported language or voice during an utterance or reply throws and leaves the engine idle
