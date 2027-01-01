---
title: aulo-voice
tags:
  - aulo
  - module
---

# aulo-voice

Gradle module `:aulo-voice`, role `LIBRARY`.

Picks the speech engine, prepares text for speaking and decides whose turn it is.

## Entry points

- `Registry.kt` (`SttRegistry`, `TtsRegistry`), `Candidates.kt`, `Active.kt` (`ActiveStt`, `ActiveTts`), `AudioRing.kt` in [aulo/voice](../../aulo-voice/src/commonMain/kotlin/aulo/voice).
- [aulo/voice/speak](../../aulo-voice/src/commonMain/kotlin/aulo/voice/speak): `speakable`, `SpeakableStream`, `SentenceSplitter`.
- [aulo/voice/talk](../../aulo-voice/src/commonMain/kotlin/aulo/voice/talk): `Conversation`.

## Depends on

[[aulo-speech]]; `org.jetbrains:markdown`; kotlinx-coroutines.

## Notes

`candidates` resolves chat over bot over the `[voice.stt]` and `[voice.tts]` sections into an ordered list; the active engine is built lazily, falls back past failing engines with a warning and applies a switch at the next begin. `speakable` turns a Markdown reply into what text-to-speech says. Golden outputs are in `aulo-voice/tests/snapshots`.

## Turn-taking

`Conversation` is one voice conversation as a state machine: events go in, the commands the speech worker must run come out. It touches no audio, clock, engine or coroutine. Nothing in the daemon feeds it yet.

| State | The conversation is | Ends when |
| --- | --- | --- |
| Idle | waiting | push-to-talk or a wake word opens the microphone |
| Listening | hearing the user | push-to-talk is released; or, when nobody holds the microphone open, the turn detector hears the end |
| Thinking | waiting for the final transcript, then for the agent | the first sentence is ready; an empty transcript or a reply with nothing to say goes back to Idle |
| Speaking | playing the reply | the reply is over and its last sample was played, or the user takes the floor |

- Speech while Speaking is a barge-in: playback stops first, then the agent is interrupted or, with `voice.barge_in = "continue"`, works on unheard. The new utterance starts where the speech started, so the audio before the detection is not lost.
- Push-to-talk takes the floor in any state, by the same rule. Pressed before the last transcript arrived, it drops that utterance.
- Every event of a turn carries its id. Late results of a turn that is no longer current are ignored.
- When no engine can hear the user, the turn ends; when none can speak, the rest of the reply is only shown.
