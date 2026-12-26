---
title: aulo-speech-helper
tags:
  - aulo
  - module
---

# aulo-speech-helper

Gradle module `:aulo-speech-helper`, role `LIBRARY`.

The pipe protocol between aulod and speech helper processes, and both ends of it.

## Entry points

- `Wire.kt`, `TtsWire.kt`: frames of a type byte, a u32 LE sequence number and a u32 LE length; every payload is capped before it is read.
- `HelperStt.kt`, `HelperTts.kt`: the engines aulod drives over a `HelperLink`. `Serve.kt` (`serveStt`) and `ServeTts.kt` (`serveTts`): the helper's side.
- `ProcessLink.kt`: runs a helper process. `SherpaStt.kt` (`registerSherpa`) and `SystemTts.kt` (`registerMacVoices`) add the helper-backed engines to a registry.

## Depends on

[[aulo-speech]], [[aulo-voice]]; okio; pyrlyn-kit `process`.

## Notes

`registerSherpa` adds `sherpa-parakeet` and `sherpa-moonshine`, each built only when its catalog model is installed; `registerMacVoices` adds `macos-voices`. Helpers write only frames to stdout and never put transcripts on stderr.
