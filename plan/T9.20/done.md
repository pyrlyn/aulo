# T9.20. Done

[docs/spikes/isolation.md](../../docs/spikes/isolation.md) is the report, and
[scripts/isolation-spike.py](../../scripts/isolation-spike.py) is its working prototype (#52). The
script uses only the operating system, so the move to Kotlin/Native does not change its result.

- A second OS user with a private X display is a real boundary on Linux: the report records a run in
  which the calling user could open neither the other user's file nor the display socket.
- A VM is a no-go for now, and the isolation level to build next is the container (T13.5).

The run was not repeated for this report. macOS Screen Sharing and the Windows agent workspace were
not tried; a card for them makes sense only if T13.5 turns out not to be enough.
