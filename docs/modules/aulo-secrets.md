---
title: aulo-secrets
tags:
  - aulo
  - module
---

# aulo-secrets

Gradle module `:aulo-secrets`, role `LIBRARY`.

Keeps secrets out of files where the OS has a keychain: macOS Keychain, Windows Credential Manager, or the Secret Service on Linux.

## Entry points

- [SecretStore.kt](../../aulo-secrets/src/nativeMain/kotlin/aulo/secrets/SecretStore.kt): the `SecretStore` interface.
- `systemSecretStore` per platform (`Keychain.kt`, `CredentialManager.kt`, `Libsecret.kt`) and `FileSecretStore`, the fallback of 0600 files in an owner-only directory.

## Depends on

pyrlyn-kit `fs`.

## Notes

libsecret is LGPL, so it is opened with `dlopen` at run time and never linked. Tests touch the real keychain only with `AULO_KEYCHAIN_TEST` set.
