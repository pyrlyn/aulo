# T16.7. Done

All three items are settled in the current code:

- `aulo models pull <id>` exists (T7.3), so a message that names it is right.
- `scripts/sync-issues.py` reads the cards themselves, not a summary table. A card without front
  matter, heading, Stage line, priority or complexity ends it with the name of the file.
- `daemon.listen` fails early and with a named error: `Listeners.from` throws
  `ListenerConfigException` before the home is touched (`listener_errors_come_before_the_home_is_touched`
  in `DaemonTest`), and the token is made before anything binds (T16.1). Every TCP listener serves TLS
  (T3.8), so there is no listener without TLS left to refuse.
