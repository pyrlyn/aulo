---
title: Modules
tags:
  - aulo
  - module
---

# Modules

The root Gradle build has seventeen modules, listed in
[settings.gradle.kts](../settings.gradle.kts). Each applies the `aulo.kmp` convention plugin
and declares a role; see [[Architecture#Module roles]].

| Module | Role | Purpose |
| --- | --- | --- |
| [[aulo]] | `SURFACE` | Links the two executables: the `aulo` CLI (`aulo.app.cli.main`) and the `aulod` daemon (`aulo.app.daemon.main`). |
| [[aulo-types]] | `CONTRACT` | The domain contract shared by the other modules: ids, ULIDs, text caps and `AuloEvent`. |
| [[aulo-telemetry]] | `LIBRARY` | Logging. |
| [[aulo-config]] | `LIBRARY` | The only module that reads or writes aulo's TOML configuration: the typed `Config` model, layered loading, rendering and the JSON Schema. |
| [[aulo-store]] | `LIBRARY` | Owns SQLite (`aulo.db`). |
| [[aulo-proto]] | `CONTRACT` | The `aulo.v1` API as Kotlin. |
| [[aulo-grpc]] | `LIBRARY` | The gRPC stack: gRPC over HTTP/2 on nghttp2 for every target, with TLS from mbedTLS. |
| [[aulo-secrets]] | `LIBRARY` | Keeps secrets out of files where the OS has a keychain: macOS Keychain, Windows Credential Manager, or the Secret Service on Linux. |
| [[aulo-server]] | `LIBRARY` | Binds services to the gRPC stack and runs the daemon. |
| [[aulo-models]] | `LIBRARY` | Installs speech models into `<aulo home>/models/<id>` from a catalog embedded in the binary. |
| [[aulo-policy]] | `LIBRARY` | Decides whether a tool call runs, asks a person or is refused. Nothing calls it yet. |
| [[aulo-speech]] | `CONTRACT` | The speech engine contract: `SttEngine`, `TtsEngine`, `Vad`, `KeywordSpotter` and `TurnDetector`. |
| [[aulo-voice]] | `LIBRARY` | Picks the speech engine and prepares text for speaking. |
| [[aulo-speech-helper]] | `LIBRARY` | The pipe protocol between aulod and speech helper processes, and both ends of it. |
| [[aulo-speech-sherpa]] | `SURFACE` | The sherpa-onnx speech-to-text helper executable. |
| [[aulo-speech-system]] | `SURFACE` | The `aulo-speech-system tts` helper executable, which speaks with the operating system's voices. |
| [[aulo-speech-openai]] | `LIBRARY` | Speech engines over OpenAI-compatible HTTP endpoints: `OpenAiStt` over `/audio/transcriptions` and `OpenAiTts` over `/audio/speech`. |
| [[aulo-testkit]] | `LIBRARY` | The fake speech engines that tests share. |

Outside the root build:

- [[aulo-chat]]: the Compose Multiplatform chat client and its development server.
- [[build-logic]]: the convention plugins and build tasks.

Other top-level folders: `proto/` (service definitions), `schemas/` (JSON Schemas),
`conan/` (profiles and recipes), `plugins/` (planned plugin SDK examples; only a README
today), `scripts/` (`sync-issues.py`, `isolation-spike.py`), `brand/` (logos).
