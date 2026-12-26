---
title: aulo-models
tags:
  - aulo
  - module
---

# aulo-models

Gradle module `:aulo-models`, role `LIBRARY`.

Installs speech models into `<aulo home>/models/<id>` from a catalog embedded in the binary.

## Entry points

- [data/models.json](../../aulo-models/data/models.json): the catalog; every entry is pinned to an immutable URL with each file's size and SHA-256.
- [aulo/models](../../aulo-models/src/nativeMain/kotlin/aulo/models): `Catalog.kt`, `Download.kt`, `Manager.kt` (`ModelManager`), `ModelException.kt`.

## Depends on

pyrlyn-kit `http`, `fs`; okio; kotlinx-serialization JSON.

## Notes

A download streams into `<file>.part`, is hashed on the way and gets its final name only when the hash matches; a later pull resumes it with `Range`. One pull or removal per model at a time through a `FileLock`. The HTTP client comes from the caller, so tests use an in-process fake.
