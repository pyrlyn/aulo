---
title: aulo-proto
tags:
  - aulo
  - module
---

# aulo-proto

Gradle module `:aulo-proto`, role `CONTRACT`.

The `aulo.v1` API as Kotlin. Wire generates the messages and one `<Service>Server` interface per service into `build/generated` on every build. Nothing generated is committed and the module holds no transport.

## Entry points

- [proto/aulo/v1](../../proto/aulo/v1): `common`, `event`, `chat`, `session`, `voice`, `approval`, `config`, `mcp`, `plugin` and `audit` protos; see [proto/README.md](../../proto/README.md).

## Depends on

Wire runtime, kotlinx-coroutines.

## Notes

`buf lint` and `buf breaking` must pass. The generated reference is [docs/api/aulo.v1.md](../api/aulo.v1.md).
