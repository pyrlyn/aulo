---
title: Architecture
tags:
  - aulo
  - architecture
---

# Architecture

This note describes the code as it is. The target design, including the parts that are not
built yet, is in [[spec]].

## Components

```mermaid
flowchart LR
    chat["aulo-chat (Compose client)"] -- "aulo.v1 gRPC" --> server
    cli["aulo CLI"] -- "connect: TLS + health" --> server
    subgraph aulod
        server["aulo-server: AuloServer, Authenticator, ChatService"]
        grpc["aulo-grpc: HTTP/2 (nghttp2), TLS (mbedTLS)"]
        store["aulo-store: SQLite"]
        secrets["aulo-secrets: OS keychain"]
        config["aulo-config: layered TOML"]
        server --> grpc
        server --> store
        server --> secrets
        server --> config
    end
    subgraph speech["Speech libraries (not wired into aulod yet)"]
        voice["aulo-voice: registries, fallback, speakable text"]
        helper["aulo-speech-helper: pipe protocol"]
        openai["aulo-speech-openai: HTTP engines"]
        voice --> helper
        voice --> openai
    end
    helper -- "stdin/stdout frames" --> sherpa["aulo-speech-sherpa process"]
    helper -- "stdin/stdout frames" --> system["aulo-speech-system process"]
```

## Module roles

Every Gradle module declares a role in its build file (`aulo { role = ModuleRole.X }`):

- `CONTRACT`: types only, no I/O, HTTP, storage or native library; depends only on contracts.
- `LIBRARY`: everything else that is not an executable.
- `SURFACE`: links an executable; nothing depends on it.

SQLite, the gRPC stack, sherpa-onnx and a WASM runtime each have one owner module. The
`checkModuleGraph` task, run by `./gradlew test`, enforces these rules; the lists are in
[ModuleGraph.kt](../build-logic/src/main/kotlin/aulo/buildlogic/ModuleGraph.kt). See
[[build-logic]].

## How aulod starts

`aulod run` ([[aulo]]) loads the configuration and calls `runDaemon` in [[aulo-server]]:

1. The run directory `<home>/run` is created owner-only.
2. An exclusive `FileLock` on `run/aulod.lock` makes sure one aulod runs per home; a second
   one fails and reports the pid from `run/aulod.pid`. Under the lock, a socket left at
   `run/aulod.sock` by an aulod that died is removed when nothing answers on it; a file of
   another kind there, or a socket something else listens on, stops the start instead.
3. The store (`aulo.db`) is opened and `ensureFirstToken` creates the first API token if
   there is none, keeping only its SHA-256 hash in the store and the value in the secret
   store.
4. `AuloServer` starts on the Unix socket `<home>/run/aulod.sock` and, when `daemon.listen`
   is set, on TCP with TLS. The certificate's SHA-256 pin is logged.
5. On SIGINT or SIGTERM (Ctrl+C on Windows) the server shuts down, giving open calls a
   grace period, then the pidfile is removed and the lock released.

On Unix the signals arrive through a self-pipe in a C shim
([signals.def](../aulo/src/nativeInterop/cinterop/signals.def)), because the Kotlin/Native
runtime starts threads before `main` and signal masks cannot cover them.

## API and authentication

The API is defined in `proto/aulo/v1` ([[aulo-proto]]). Kotlin/Native cannot reflect, so a
Wire schema handler in [[build-logic]] generates `grpcHandlers()` for every service
interface and the descriptors that server reflection serves.

`AuloServer` runs every method through `Authenticator`. The local socket is owner-only
(directory 0700, socket 0600), so its owner needs no token. A TCP call needs
`authorization: Bearer <token>`; tokens are compared in constant time against stored
hashes. Clients do not verify a CA chain; they pin the SHA-256 of the server certificate.

## Storage, configuration and secrets

- [[aulo-store]] owns SQLite. SQL lives only in SQLDelight `.sq` files and in migration
  directories; services share one `Store` through `SharedStore`, one caller at a time.
- [[aulo-config]] is the only module that reads or writes the TOML configuration. Layers,
  lowest first: built-in defaults, `<home>/config.toml`, the project's `.aulo.toml`,
  `AULO_*` environment variables, command-line overrides.
- [[aulo-secrets]] keeps secrets in the OS keychain and falls back to owner-only files.
- [[aulo-telemetry]] masks every log record with `Redact` before writing it.

## Speech

[[aulo-speech]] defines the engine contracts (`SttEngine`, `TtsEngine`, `Vad`,
`KeywordSpotter`, `TurnDetector`): push then poll, never suspending or blocking, output
written into caller buffers. Engines throw only `SpeechException`.

[[aulo-voice]] holds engine factories in `SttRegistry` and `TtsRegistry`, orders the
candidates (chat over bot over the `[voice.stt]` and `[voice.tts]` config sections) and
falls back past a failing engine with a warning.

Engines that run native inference live in separate processes so that a crash is an engine
failure and not a daemon crash. [[aulo-speech-helper]] defines the framed pipe protocol and
both ends of it; [[aulo-speech-sherpa]] and [[aulo-speech-system]] are the helper
executables. [[aulo-speech-openai]] talks to OpenAI-compatible HTTP endpoints instead.
Speech models are installed by [[aulo-models]] from a catalog pinned by size and SHA-256.

## Design rules

The hard rules that shape the design (policy outside the model, voice never widens access,
secrets never reach the model, all external input untrusted, fail open on extensions,
bounded audio buffers) are listed in [AGENTS.md](../AGENTS.md) and argued in [[spec]] and
[[threat-model]]. Settled decisions D1 to D12 are in spec section 17.
