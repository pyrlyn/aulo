---
title: aulo-speech
tags:
  - aulo
  - module
---

# aulo-speech

Gradle module `:aulo-speech`, role `CONTRACT`.

The speech engine contract: `SttEngine`, `TtsEngine`, `Vad`, `KeywordSpotter` and `TurnDetector`.

## Entry points

- [aulo/speech](../../aulo-speech/src/commonMain/kotlin/aulo/speech): `Stt.kt`, `Tts.kt`, `Detect.kt`, `Engine.kt`, `Select.kt`, `Audio.kt`, `SpeechException.kt`.

## Depends on

[[aulo-types]]; [[aulo-testkit]] in tests.

## Notes

Engines push then poll, never suspend and never block, and write output into caller buffers. They throw only `SpeechException`, whose `shouldFallBack` lets the registry skip a broken engine. Engine ids, names, voices, language tags, error details and transcripts are untrusted and capped where the types are built.
