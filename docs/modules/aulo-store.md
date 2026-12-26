---
title: aulo-store
tags:
  - aulo
  - module
---

# aulo-store

Gradle module `:aulo-store`, role `LIBRARY`.

Owns SQLite (`aulo.db`). Callers use the typed methods of `Store`.

## Entry points

- [Store.kt](../../aulo-store/src/nativeMain/kotlin/aulo/store/Store.kt), `Migrations.kt`, `Search.kt`, `Model.kt`.
- SQLDelight `.sq` files: chats, messages, message search, bots, tool calls, usage, grants, audit, API tokens.
- [migrations/](../../aulo-store/migrations): one directory per migration (`YYYY-MM-DD-HHMMSS_name`) with `up.sql` and `down.sql`.

## Depends on

[[aulo-types]]; pyrlyn-kit `db-sqldelight`, `fs`, and `db-room` (Unix) or `db-native` (Windows).

## Notes

A schema change is a new migration directory plus the same change in the `.sq` files; `MigrationsTest` fails if they disagree. A migration that has reached `main` is never edited.
