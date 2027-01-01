---
status: todo
priority: P0
complexity: 4
readiness: 0%
agent:
---

# T12.1. aulo-chat: connection to aulod and client state

Stage: S12 · Area: apps · Depends on: T12.22, T4.8 · Blocks: 5 task(s)

The skeleton (T12.22) talks plaintext gRPC to the development server and follows one chat. Move `:shared` of `aulo-chat` to the real daemon and to everything a client keeps track of:

- connections to aulod: TLS on a TCP address, with the certificate pin and the token (T3.4, T3.8); on desktop also the local socket, if the gRPC library can use one on the JVM (check first), and the local daemon is started when none runs;
- a backoff reconnect beside the Retry button;
- tool calls, approvals and takeovers from the `Converse` events, which the client drops today;
- an inbox over all chats: waiting approvals, takeovers, finished turns;
- state updates coalesced to at most one per 16 ms frame.

All of it is common Kotlin with no Compose dependency; a platform source set holds only what its system must do (socket, process, key storage).

Done when:

- a replayed event log gives the same state as the live run
- the client completes a turn against a test aulod over TLS with the pin and the token, and refuses another certificate
- a burst of deltas produces at most one state update per frame
