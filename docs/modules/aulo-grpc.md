---
title: aulo-grpc
tags:
  - aulo
  - module
---

# aulo-grpc

Gradle module `:aulo-grpc`, role `LIBRARY`.

The gRPC stack: gRPC over HTTP/2 on nghttp2 for every target, with TLS from mbedTLS. It knows no aulo service.

## Entry points

- [aulo/grpc](../../aulo-grpc/src/nativeMain/kotlin/aulo/grpc): `GrpcServer.kt`, `GrpcClient.kt`, `Http2Connection.kt`, `Nghttp2.kt`, `Tls.kt` (`TlsServer`, `TlsClient`, `selfSigned`, pins).
- Common code: `Framing.kt`, `GrpcTimeout.kt`, `Limits.kt`, `ServerHandler.kt`, `Status.kt`.
- C bindings: [nghttp2.def and mbedtls.def](../../aulo-grpc/src/nativeInterop/cinterop).

## Depends on

nghttp2 and mbedTLS through Conan; ktor-network; kotlinx-coroutines.

## Notes

TLS 1.3 only, ALPN `h2`, a memory BIO. mbedTLS is built without threading, so every shim entry point takes one process-wide lock. Clients pin the SHA-256 of the server certificate; there is no CA verification.
