---
title: Overview
tags:
  - aulo
  - overview
---

# Overview

aulo is a local-first voice agent that controls the computer: speech in and out with
switchable engines, shell, app, browser and desktop control, MCP as client and server,
plugins, and local or remote models. One daemon, `aulod`, serves a gRPC API (`aulo.v1`) to
the chat client `aulo-chat`, to the `aulo` CLI and to remote clients. The full scope is in
[[spec]]; the sources behind it are in [[research]].

The implementation is Kotlin/Native (Gradle Kotlin Multiplatform, native targets
`macosArm64`, `linuxX64`, `linuxArm64` and `mingwX64`). There is no release yet.

## What exists today

These parts are in the repository and covered by tests:

- **Daemon and CLI.** `aulod run` starts the gRPC server on a local Unix socket and,
  when configured, on TCP with TLS 1.3. `aulod service install|uninstall|status` manages a
  launchd agent, a systemd user unit or a Task Scheduler task. `aulo` has `config show`,
  `config default`, `models ls|pull|rm` and `connect`. See [[Usage]].
- **API.** Ten `.proto` files define the `aulo.v1` services ([[aulo-proto]]). The daemon
  serves `ChatService` plus gRPC health and server reflection ([[aulo-server]]).
- **Foundation libraries.** Typed layered configuration ([[aulo-config]]), redacting logs
  ([[aulo-telemetry]]), SQLite storage with migrations ([[aulo-store]]), OS keychain access
  ([[aulo-secrets]]) and a gRPC over HTTP/2 stack with TLS ([[aulo-grpc]]).
- **Speech building blocks.** Engine contracts ([[aulo-speech]]), the engine registry with
  fallback and the speakable-text normalizer ([[aulo-voice]]), a model manager with pinned
  downloads ([[aulo-models]]), sherpa-onnx speech-to-text and macOS system voices as helper
  processes ([[aulo-speech-helper]], [[aulo-speech-sherpa]], [[aulo-speech-system]]), and
  OpenAI-compatible speech-to-text and text-to-speech ([[aulo-speech-openai]]).
- **Chat client skeleton.** [[aulo-chat]] is a Compose Multiplatform app (Android, iOS,
  desktop) with a development server that stands in for `aulod`.

> [!note]
> The speech engines are libraries and helper executables. Nothing in the `aulo` or `aulod`
> executables registers them yet, so the daemon does not capture or play audio today.

## What is planned

The agent loop, the rest of the policy engine ([[aulo-policy]] holds its decision logic, which
nothing calls yet), tools for shell, apps, browser and
desktop, MCP, plugins, audio capture and playback, and the remaining gRPC services are
specified in [[spec]] and scheduled as tasks in [plan/](../plan/README.md). A task is closed
when its folder holds a `done.md`. Approved work that is not scheduled yet is in
[roadmap.md](../roadmap.md).

## Related pyrlyn projects

- **pyrlyn-kit** (from `pyrlyn/packages`) supplies the shared Kotlin/Native libraries aulo
  uses: CLI parsing, files, TOML, HTTP, processes and SQLite adapters. It is included as a
  Gradle build; see [[Build#pyrlyn-kit]].
- The project website text lives in [site.md](site.md) and is copied to `pyrlyn/landing`.

## License

GNU GPLv3, a royalty-free licence or a commercial licence, at the user's choice; see the
[README](../README.md#license).
