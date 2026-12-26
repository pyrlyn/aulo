---
title: aulo-telemetry
tags:
  - aulo
  - module
---

# aulo-telemetry

Gradle module `:aulo-telemetry`, role `LIBRARY`.

Logging. `Logger` masks every record with `Redact` before writing; `RotatingFileSink` writes the log files under `<home>/logs`.

## Entry points

- [aulo/telemetry](../../aulo-telemetry/src/nativeMain/kotlin/aulo/telemetry): `Logger.kt`, `Redact.kt`, `RotatingFileSink.kt`, `LogLevel.kt`.

## Depends on

pyrlyn-kit `fs`; kotlinx-serialization JSON.

## Notes

Anything else that shows configured or untrusted text to a person masks it with `Redact` too; there is one rule set.
