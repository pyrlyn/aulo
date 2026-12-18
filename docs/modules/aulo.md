---
title: aulo
tags:
  - aulo
  - module
---

# aulo

Gradle module `:aulo`, role `SURFACE`.

Links the two executables: the `aulo` CLI (`aulo.app.cli.main`) and the `aulod` daemon (`aulo.app.daemon.main`).

## Entry points

- [Cli.kt](../../aulo/src/nativeMain/kotlin/aulo/app/cli/Cli.kt): the `aulo` command tree and `runCli`, which takes the environment and project directory as parameters so tests run commands in-process.
- [Models.kt](../../aulo/src/nativeMain/kotlin/aulo/app/cli/Models.kt) and [Connect.kt](../../aulo/src/nativeMain/kotlin/aulo/app/cli/Connect.kt): `aulo models` and `aulo connect`.
- [Daemon.kt](../../aulo/src/nativeMain/kotlin/aulo/app/daemon/Daemon.kt): the `aulod` command tree and `runDaemonCli`.
- [aulo/app/service](../../aulo/src/nativeMain/kotlin/aulo/app/service): launchd, systemd and Task Scheduler backends behind `ServiceManager`; tests use `FakeServiceManager` and never install a real service.
- [signals.def](../../aulo/src/nativeInterop/cinterop/signals.def): the self-pipe that delivers SIGINT and SIGTERM on Unix.

## Depends on

[[aulo-config]], [[aulo-models]], [[aulo-secrets]], [[aulo-server]], [[aulo-store]]; pyrlyn-kit `cli`, `fs`, `http-ktor`, `process`, `toml`.

## Notes

Command fixtures live in [aulo/tests/cmd](../../aulo/tests/cmd/README.md). Commands are listed in [[Usage]].
