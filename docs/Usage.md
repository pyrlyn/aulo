---
title: Usage
tags:
  - aulo
  - guide
---

# Usage

There is no release. Build the executables first ([[Build]]); they are written to
`aulo/build/bin/<target>/`. The commands below are the ones defined in
[Cli.kt](../aulo/src/nativeMain/kotlin/aulo/app/cli/Cli.kt) and
[Daemon.kt](../aulo/src/nativeMain/kotlin/aulo/app/daemon/Daemon.kt).

## The aulo home

Both programs work in the aulo home: `AULO_HOME` when set, otherwise `.aulo` in the user's
home directory (`HOME`, or `USERPROFILE`). `aulod` also takes `--home DIR`, which wins over
both. The home holds `config.toml`, the database `aulo.db`, `run/` (socket, lock, pidfile),
`models/`, `logs/` and, for a TCP listener without its own certificate, `tls/`.

## aulo

```bash
aulo config show              # the effective configuration as TOML, secrets masked
aulo config show --origin     # the same, each value tagged with the layer it comes from
aulo config default           # every key with its default, commented out
aulo models ls                # the model catalog with each model's install state
aulo models pull ID           # download a model, checking every file's SHA-256
aulo models rm ID             # delete a model, partial downloads included
aulo connect ADDR --pin SHA256   # check a remote aulod
aulo --version
```

`aulo connect` makes a TLS handshake that accepts only the certificate with the given
SHA-256 (as `aulod` logs it at start, colons optional), then a health check with the bearer
token from `AULO_TOKEN` when it is set. Nothing is saved.

The catalog built into the binary has two speech-to-text models:
`parakeet-tdt-0.6b-v3-int8` and `moonshine-base-en-quantized`. An interrupted download
resumes on the next `pull`.

## aulod

```bash
aulod run                           # run in the foreground until SIGINT or SIGTERM
aulod run --config FILE             # read FILE instead of <home>/config.toml
aulod run --listen HOST:PORT        # also serve TCP, overriding daemon.listen
aulod service install               # run aulod at login for this home
aulod service status
aulod service uninstall
aulod --home DIR <command>          # choose the aulo home
```

A subcommand is required. `aulod run` always serves the local Unix socket
`<home>/run/aulod.sock`. A TCP listener always uses TLS: either the files named by
`daemon.tls_cert` and `daemon.tls_key` (set both or neither) or a self-signed certificate
that aulod creates once in `<home>/tls`. The certificate's SHA-256 is logged at start; give
it to `aulo connect --pin`. TCP clients send `authorization: Bearer <token>`.

The service is a launchd agent on macOS, a systemd user unit on Linux and a Task Scheduler
task on Windows. It runs `<aulod> run --home <home>`.

## Configuration

Settings are layered, lowest first: built-in defaults, `<home>/config.toml`, the project's
`.aulo.toml`, `AULO_*` environment variables (`__` separates levels, for example
`AULO_VOICE__LISTEN`), and command-line overrides. An unknown key, a wrong type or bad TOML
in a layer is an error that names the layer. The JSON Schema of the file is
[schemas/aulo.schema.json](../schemas/aulo.schema.json).

```bash
aulo config default > "$AULO_HOME/config.toml"
AULO_VOICE__LISTEN=wake-word aulo config show --origin
```

## The gRPC API

Clients talk to `aulod` over gRPC. The reference generated from the protos is
[api/aulo.v1.md](api/aulo.v1.md). Today the daemon serves `ChatService`, health and server
reflection; the other services are defined but not served. [[aulo-chat]] is the official
client and runs against its own development server.
