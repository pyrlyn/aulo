---
status: todo
priority: P1
complexity: 3
readiness: 0%
agent:
---

# T15.2. macOS package of aulo-chat

Stage: S15 · Area: release · Depends on: T12.3 · Blocks: 0 task(s)

The Compose Gradle plugin builds a DMG of `aulo-chat` already (`:composeApp:packageDistributionForCurrentOS`), unsigned. Add the usage strings for what the app itself asks for (the microphone), the icon, signing, notarization and the version of the release. Accessibility and Apple Events belong to aulod, the process that acts; the card records how aulod reaches the user's Mac (inside the app bundle or from its own package, T15.1) and where its usage strings live.

Done when:

- notarized DMG from CI that starts on a clean macOS 15
- the version in the package is the version of the release, not the fixed `1.0.0`
