---
title: Remaining work
tags:
  - aulo
  - reference
---

# Remaining work

As of 2026-12-31. aulo is in development and has no release. The foundation is done: the Gradle
workspace, config, storage, secrets, the gRPC server and `aulod`, several speech engines and the
`aulo-chat` client. 33 of the 198 cards in [plan/](../plan/README.md) are done and 165 are open. The
daemon does not answer a message yet: it serves chats, health and reflection, but no agent, no tools
and no audio (see [[Overview]]). This note groups the open cards into themes. The cards stay the
record of detail, and the milestones M1 to M4 are defined in [spec.md](../spec.md) section 16.

## P1: the text agent (milestone M1)

- [ ] **Answer a chat with a real model.** Build the shared Kotlin modules for providers, permission
  rules, MCP and the agent loop (T1.1 to T1.20), then the agent session on top of them (T4.1 to
  T4.12). Done when a chat streams an answer from a configured provider, is saved, and continues
  after a daemon restart. Source: [T1.15](../plan/T1.15/task.md), [T4.1](../plan/T4.1/task.md),
  [T4.6](../plan/T4.6/task.md), [T4.8](../plan/T4.8/task.md).
- [ ] **Text chat in the command line.** `aulo chat` over the same RPC, with Ctrl-C as an interrupt.
  Done when it passes fixtures against a scripted provider. Source: [T3.7](../plan/T3.7/task.md).
- [ ] **Safety core before any tool runs.** Policy for every tool call, approvals and grants,
  sandbox profiles, the kill switch and the audit log (T5.1 to T5.13). Done when no tool call can
  run without a policy decision. Source: [T5.1](../plan/T5.1/task.md), [T5.3](../plan/T5.3/task.md),
  [T5.4](../plan/T5.4/task.md), [T5.5](../plan/T5.5/task.md), [[threat-model]].

## P2: voice, computer control and clients

- [ ] **Voice conversation (milestone M2).** Audio capture and playback, echo cancellation, the
  remaining engines and the conversation pipeline with push-to-talk and barge-in (T0.6, T6.1 to
  T6.7, the open T7 cards, T8.1 to T8.17). Done when a recorded voice turn passes end to end in a
  test. Source: [T6.1](../plan/T6.1/task.md), [T8.1](../plan/T8.1/task.md),
  [T8.4](../plan/T8.4/task.md), [T8.16](../plan/T8.16/task.md).
- [ ] **Speech through OpenAI after 2027-01-06.** OpenAI shuts down the models behind its speech
  endpoint on that date, so `aulo-speech-openai` then serves compatible servers only. Done when the
  docs and examples say so and speaking through OpenAI uses the realtime engine. Source:
  [T8.10](../plan/T8.10/task.md), [[research]] section 4.17.
- [ ] **Computer control and MCP (milestone M3).** Shell, app control, the managed browser,
  accessibility, screenshots and input, plus MCP as a client and a server (T9.1 to T9.20, T10.1 to
  T10.8). Done when the P0 cards of both stages are closed. Source: [T9.1](../plan/T9.1/task.md),
  [T9.6](../plan/T9.6/task.md), [T10.1](../plan/T10.1/task.md), [T10.5](../plan/T10.5/task.md).
- [ ] **Plugins, skills and hooks.** Manifest, discovery with grants, process and streaming plugins,
  the SDK (T11.1 to T11.11). Done when an external speech plugin works and a changed plugin asks for
  approval again. Source: [T11.1](../plan/T11.1/task.md), [T11.2](../plan/T11.2/task.md),
  [T11.6](../plan/T11.6/task.md).
- [ ] **Move the desktop cards to `aulo-chat`.** T12.1 to T12.21, [T15.2](../plan/T15.2/task.md) and
  [T15.3](../plan/T15.3/task.md) still describe native SwiftUI and WinUI 3 apps, which decisions D2
  and D12 in [spec.md](../spec.md) replaced with the Compose client. Done when each card is closed
  or rewritten for `aulo-chat` (approvals, voice, settings, quick talk, screen viewer, several
  servers, languages). Source: [T12.1](../plan/T12.1/task.md), [T12.7](../plan/T12.7/task.md),
  [[aulo-chat]].
- [ ] **Build and test `aulo-chat` in CI.** It is a separate Gradle build that no workflow runs.
  Done when its checks run for changes under `aulo-chat/`. Source:
  [pipeline.yml](../.github/workflows/pipeline.yml), [[aulo-chat]].
- [ ] **Clean up the plan.** 38 open cards have no front matter, so
  [sync-issues.py](../scripts/sync-issues.py) stops at the first one. T16.1 to T16.8 were written
  against the retired Rust code and need a check against the Kotlin code.
  [T5.13](../plan/T5.13/task.md), [T9.20](../plan/T9.20/task.md) and [T15.5](../plan/T15.5/task.md)
  look done. Done when the script reads every active card and finished cards have a `done.md`.
- [ ] **Server and first release (milestone M4).** Headless profile, several clients per chat, token
  scopes, limits, container image, release of `aulod` and `aulo`, the user guide and the dependency
  audit. Done when a tagged release installs on each supported platform. Source:
  [T13.1](../plan/T13.1/task.md), [T13.3](../plan/T13.3/task.md), [T15.1](../plan/T15.1/task.md),
  [T15.4](../plan/T15.4/task.md), [T900](../plan/T900/task.md), [roadmap.md](../roadmap.md).

## P3: after 1.0

- [ ] **Bots, routines and memory.** Named teammates, background turns, routines, long-term memory
  and a channel plugin. Done when the cards T14.1 to T14.6 are closed. Source:
  [T14.1](../plan/T14.1/task.md), [T14.3](../plan/T14.3/task.md), [T14.4](../plan/T14.4/task.md).

## Open decisions

- A web target for `aulo-chat` ([spec.md](../spec.md) section 17).
- Attachments in a user turn: images and voice notes are not sent yet ([spec.md](../spec.md) section
  17).

## In progress

- Pull requests [#146](https://github.com/pyrlyn/aulo/pull/146),
  [#147](https://github.com/pyrlyn/aulo/pull/147), [#148](https://github.com/pyrlyn/aulo/pull/148),
  [#149](https://github.com/pyrlyn/aulo/pull/149), [#150](https://github.com/pyrlyn/aulo/pull/150)
  and [#151](https://github.com/pyrlyn/aulo/pull/151) are backups of earlier work, mostly merged
  already; each needs a decision to close or keep.
- [#142](https://github.com/pyrlyn/aulo/pull/142) is an abandoned dependency update. Pending updates
  are listed in [#138](https://github.com/pyrlyn/aulo/issues/138).
