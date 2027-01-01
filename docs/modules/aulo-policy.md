---
title: aulo-policy
tags:
  - aulo
  - module
---

# aulo-policy

Gradle module `:aulo-policy`, role `LIBRARY`.

Decides whether a tool call runs, asks a person or is refused (spec §7). Pure code: no storage, no sandbox, no model.

## Entry points

In [aulo/policy](../../aulo-policy/src/commonMain/kotlin/aulo/policy):

- `Subject.kt`: what a call acts on (`Shell`, `App`, `Site`, `File`, `Mcp`, `Input`). Each accepts one spelling only.
- `Policy.kt`: `Policy.judge` gives a `Verdict` (Allow, Ask or Deny, and the step that settled it).
- `Gate.kt`: `Gate` turns a call into a `Ruling`. `Ruling.Run` carries a `Permit`, which only a `Gate` can make and
  which runs one call once.
- `Grants.kt`: `Grant`, a standing answer, and `GrantBook`, where the daemon keeps them.

## Depends on

[[aulo-types]].

## How a call is decided

Every subject of the call goes through these steps, and the strictest verdict counts:

1. Deny rules and "never" answers refuse.
2. Allow rules allow, then ask rules ask, then an "always" answer allows.
3. Otherwise a call with a known risk asks, a read included. A call of unknown risk, or one that names no subject, is
   refused.
4. A subject on the blocklist always asks, by click. Once untrusted content entered the turn, every call that changes
   something asks.
5. With nobody attached, only a read that is already allowed runs.

A rule, blocklist or grant store that throws refuses the call.

An open question is refused when its time is up, and `Gate.stop` refuses all of them. A spoken yes approves only one
call, and never a destructive, paying or blocklisted one. An "always" becomes a grant only where a grant can settle the
next call; elsewhere it counts once.

## Not here yet

Nothing calls the module: there is no agent loop to call it. The rule grammar (T1.8), the shell classifier (T5.2), the
blocklist's entries (T5.6), grants in `aulo.db` (T5.3), the sandbox (T5.4), cancelling running tools (T5.5), the
sentinel (T5.8) and the audit log (T5.9) are their own tasks. The interfaces `SubjectRule`, `Blocklist` and `GrantBook`
are where the first, third and fourth plug in.
