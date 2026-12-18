---
title: aulo-types
tags:
  - aulo
  - module
---

# aulo-types

Gradle module `:aulo-types`, role `CONTRACT`.

The domain contract shared by the other modules: ids, ULIDs, UTF-8 truncation for untrusted text (`truncateUtf8`) and `AuloEvent`.

## Entry points

- [aulo/types](../../aulo-types/src/commonMain/kotlin/aulo/types): `AuloEvent.kt`, `Ids.kt`, `Text.kt`, `Ulid.kt`.

## Depends on

kotlinx-serialization only.
