---
title: aulo-speech-sherpa
tags:
  - aulo
  - module
---

# aulo-speech-sherpa

Gradle module `:aulo-speech-sherpa`, role `SURFACE`.

The `aulo-speech-sherpa stt <parakeet|moonshine> <model dir> <threads>` helper executable. It is the one module that links sherpa-onnx.

## Entry points

- [Main.kt and Recognizer.kt](../../aulo-speech-sherpa/src/nativeMain/kotlin/aulo/speech/sherpa), [sherpa.def](../../aulo-speech-sherpa/src/nativeInterop/cinterop/sherpa.def).

## Depends on

[[aulo-speech-helper]]; sherpa-onnx through Conan; pyrlyn-kit `fs`.

## Notes

`WerTest` checks word error rate on FLEURS dev when `AULO_SHERPA_MODELS` and `AULO_FLEURS` are set. Background is in the spike report [[sherpa-onnx]].
