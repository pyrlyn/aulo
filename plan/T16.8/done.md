# T16.8. Done

The Rust CLI tests are gone. `CmdTest` runs each fixture of `aulo/tests/cmd` in-process and passes
only the variables of its `[env]` table plus `AULO_HOME`, so a command sees nothing of the developer's
environment.

There is no `aulo auth` command yet; T4.2 adds it, and its fixtures get the same isolation.
