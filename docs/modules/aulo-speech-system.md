---
title: aulo-speech-system
tags:
  - aulo
  - module
---

# aulo-speech-system

Gradle module `:aulo-speech-system`, role `SURFACE`.

The `aulo-speech-system tts` helper executable, which speaks with the operating system's voices. macOS only for now.

## Entry points

- [aulo/speech/system](../../aulo-speech-system/src): `AppleSynth.kt`, `Main.kt`, `Rate.kt`.

## Depends on

[[aulo-speech-helper]]; kotlinx-coroutines.

## Notes

AVSpeechSynthesizer delivers audio only on the main run loop, so the main thread runs `CFRunLoopRun` and the protocol runs on an I/O thread.
