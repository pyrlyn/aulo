---
title: aulo-server
tags:
  - aulo
  - module
---

# aulo-server

Gradle module `:aulo-server`, role `LIBRARY`.

Binds services to the gRPC stack and runs the daemon.

## Entry points

- [AuloServer.kt](../../aulo-server/src/nativeMain/kotlin/aulo/server/AuloServer.kt): the server; health and reflection are built in.
- [Daemon.kt](../../aulo-server/src/nativeMain/kotlin/aulo/server/Daemon.kt): `runDaemon` and `serviceHandlers`, the list of services aulod serves.
- `Authenticator.kt` and `FirstToken.kt` (`ensureFirstToken`): authentication.
- `ChatService.kt`, `SharedStore.kt`, `Pages.kt`: the first service, shared store access and paging with opaque `page_token`s.
- `Listeners.kt`, `ServerTls.kt`: the Unix socket, the TCP listener and its certificate.

## Depends on

[[aulo-proto]], [[aulo-grpc]], [[aulo-config]], [[aulo-types]], [[aulo-secrets]], [[aulo-store]]; pyrlyn-kit `fs`, `process`.

## Notes

`grpc.health.v1` and `grpc.reflection.v1` are vendored in `aulo-server/src/proto/` and never edited. With `AULO_GRPCURL` naming a grpcurl binary the tests also check the server with grpcurl. See [[Architecture#How aulod starts]].
