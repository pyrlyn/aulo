---
title: aulo-voice
tags:
  - aulo
  - module
---

# aulo-voice

Gradle module `:aulo-voice`, role `LIBRARY`.

Picks the speech engine and prepares text for speaking.

## Entry points

- `Registry.kt` (`SttRegistry`, `TtsRegistry`), `Candidates.kt`, `Active.kt` (`ActiveStt`, `ActiveTts`), `AudioRing.kt` in [aulo/voice](../../aulo-voice/src/commonMain/kotlin/aulo/voice).
- [aulo/voice/speak](../../aulo-voice/src/commonMain/kotlin/aulo/voice/speak): `speakable`, `SpeakableStream`, `SentenceSplitter`.

## Depends on

[[aulo-speech]]; `org.jetbrains:markdown`; kotlinx-coroutines.

## Notes

`candidates` resolves chat over bot over the `[voice.stt]` and `[voice.tts]` sections into an ordered list; the active engine is built lazily, falls back past failing engines with a warning and applies a switch at the next begin. `speakable` turns a Markdown reply into what text-to-speech says. Golden outputs are in `aulo-voice/tests/snapshots`.
