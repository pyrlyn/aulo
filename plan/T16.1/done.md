# T16.1. Done

Fixed by the Kotlin daemon (T3.4, T3.6 and T3.8). `runDaemon` in
`aulo-server/src/nativeMain/kotlin/aulo/server/Daemon.kt` calls `ensureFirstToken` before it opens any
listener, so a TCP listener always has a token, and a failure to make one fails the start.

Tests: `the_first_token_is_made_once_and_only_its_hash_is_stored` in `ServerTest` and
`a_tcp_listener_serves_the_logged_self_signed_pin_and_wants_the_first_token` in `DaemonTest`.

One difference from the card: the token is made on the first run with or without `daemon.listen`, so a
daemon with only the local socket stores one too. T3.4 decided that.
