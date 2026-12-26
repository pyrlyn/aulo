---
title: aulo-speech-openai
tags:
  - aulo
  - module
---

# aulo-speech-openai

Gradle module `:aulo-speech-openai`, role `LIBRARY`.

Speech engines over OpenAI-compatible HTTP endpoints: `OpenAiStt` over `/audio/transcriptions` and `OpenAiTts` over `/audio/speech`.

## Entry points

- [aulo/speech/openai](../../aulo-speech-openai/src/nativeMain/kotlin/aulo/speech/openai): `OpenAiStt.kt`, `Endpoint.kt` (`registerOpenAi` for speech-to-text), `OpenAiTts.kt`, `TtsEndpoint.kt` (`registerOpenAi` for text-to-speech), `Request.kt`, `Answer.kt`, `Http.kt`.

## Depends on

[[aulo-voice]], [[aulo-secrets]]; pyrlyn-kit `http`; kotlinx-serialization JSON.

## Notes

The API key is a `SecretStore` name read per request into the header only. A base URL takes no credentials or query, and a key goes over plain HTTP only to this machine. Tests use the in-process `FakeTranscriber`.
