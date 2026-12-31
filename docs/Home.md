---
title: aulo documentation
tags:
  - aulo
  - moc
---

# aulo documentation

aulo is a local-first voice agent that controls the computer. This vault holds its
documentation; the repository root is the vault and notes live in `docs/`.

## Start here

- [[Overview]]: what aulo is and what exists today
- [[Architecture]]: the daemon, its clients and the speech stack
- [[Modules]]: one note per Gradle module
- [[Build]]: toolchain, build, test, lint and CI
- [[Usage]]: the `aulo` and `aulod` command lines as implemented
- [[remaining-work]]: what is left to do, by priority

## Specification and research

- [[spec]]: the specification; section numbers are stable and tasks cite them
- [[research]]: sources for external facts and the reuse map
- [[threat-model]]: trust boundaries, STRIDE and the guard for each threat

## Guides and reference

- [[cli]]: the earlier command-line guide (see the warning at its top)
- [gRPC API reference](api/aulo.v1.md): generated from `proto/` by `just api-docs`
- [Website copy](site.md): the project page text for the pyrlyn site

## Spike reports

- [[sherpa-onnx]]: sherpa-onnx from Kotlin/Native (T0.5)
- [[aec]]: acoustic echo cancellation (T0.6)
- [[isolation]]: a separate OS user for GUI work (T9.20)

## Modules

- Executables: [[aulo]], [[aulo-speech-sherpa]], [[aulo-speech-system]]
- Contracts: [[aulo-types]], [[aulo-proto]], [[aulo-speech]]
- Daemon libraries: [[aulo-config]], [[aulo-telemetry]], [[aulo-store]], [[aulo-secrets]],
  [[aulo-grpc]], [[aulo-server]], [[aulo-models]]
- Speech libraries: [[aulo-voice]], [[aulo-speech-helper]], [[aulo-speech-openai]],
  [[aulo-testkit]]
- Client and build: [[aulo-chat]], [[build-logic]]

## Repository files

- [README](../README.md)
- [AGENTS.md](../AGENTS.md): rules for working in the repository
- [Plan](../plan/README.md), [roadmap](../roadmap.md), [ideas](../ideas.md)
- [Toolchain versions](../toolchain.md)
- [docs/README.md](README.md): the plain index of this folder
- [proto/README.md](../proto/README.md), [plugins/README.md](../plugins/README.md),
  [brand/README.md](../brand/README.md)
- [aulo-chat screen descriptions](../aulo-chat/design/)
