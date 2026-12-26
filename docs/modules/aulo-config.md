---
title: aulo-config
tags:
  - aulo
  - module
---

# aulo-config

Gradle module `:aulo-config`, role `LIBRARY`.

The only module that reads or writes aulo's TOML configuration: the typed `Config` model, layered loading, rendering and the JSON Schema.

## Entry points

- [Model.kt](../../aulo-config/src/nativeMain/kotlin/aulo/config/Model.kt): the `Config` data classes.
- [Load.kt](../../aulo-config/src/nativeMain/kotlin/aulo/config/Load.kt): `auloHome` and `loadConfig`, which merges defaults, `config.toml`, `.aulo.toml`, `AULO_*` variables and overrides.
- `Render.kt` (output of `aulo config show`), `DefaultToml.kt` (`aulo config default`), `ConfigSchema.kt` (schema generation), `Choice.kt` (`EngineConfig.choice`, which turns a raw voice section into an `EngineChoice`).

## Depends on

[[aulo-telemetry]], [[aulo-speech]]; pyrlyn-kit `toml`, `fs`.

## Notes

`schemas/aulo.schema.json` is generated from the types; after changing them run `just schema`.
