---
status: todo
priority: P2
complexity: 3
readiness: 0%
agent:
---

# T15.3. Windows and Linux packages

Stage: S15 · Area: release · Depends on: T12.3, T15.1 · Blocks: 0 task(s)

`aulo-chat`: MSI for Windows x86_64 and deb for Linux, the targets its Compose Gradle build names already, with icon, version and menu entry. aulod and the CLI on Linux: deb and AppImage from the binaries of T15.1.

Done when:

- packages build in CI, and each installs, starts and uninstalls on a clean system
