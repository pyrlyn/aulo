---
title: Build and test
tags:
  - aulo
  - guide
---

# Build and test

## Toolchain

The Gradle wrapper brings Gradle and the Kotlin/Native toolchain. [mise.toml](../mise.toml)
pins the rest:

| Tool | Purpose |
| --- | --- |
| Java (Temurin 21) | runs Gradle and the Kotlin/Native compiler |
| just | wrappers in the [justfile](../justfile) |
| Conan, CMake, Ninja | build and fetch the C libraries |
| Python, uv | `scripts/sync-issues.py` |
| jactionlint, hk, shellcheck | workflow lint and the pre-push hook |
| Node, agent-browser, agent-device | browser and device automation CLIs |

Exact versions of every tool and library are recorded in [toolchain.md](../toolchain.md).

```bash
mise install               # JDK 21 and the lint tools
```

## pyrlyn-kit

The shared Kotlin/Native libraries (`pyrlyn.kit:<module>`) come from `pyrlyn-kit` in
`pyrlyn/packages`, included as a Gradle build. Gradle looks for it in the first ancestor
directory named `packages/`, or through the `KOTLIN_KIT_DIR` and `SHARED_SETTINGS_DIR`
environment variables. CI checks it out at a pinned commit.

## Commands

```bash
./gradlew test             # host-target tests, including checkModuleGraph (just test)
./gradlew ktlintCheck      # style (just lint)
./gradlew assemble         # aulo and aulod executables in aulo/build/bin/ (just build)
just schema                # regenerate schemas/aulo.schema.json from the config types
just api-docs              # regenerate docs/api from proto/ (buf generate proto)
```

Workflow lint:

```bash
mise x -- jactionlint                    # lint workflows, composite actions, dependabot.yml
mise x -- jactionlint --baseline-write   # refresh the baseline after fixing findings
mise x -- hk install --mise              # install the pre-push hook once per clone
```

Protos, from the `proto/` directory:

```sh
buf lint && buf build && buf format -d
```

## Fixtures and snapshots

- `aulo` and `aulod` commands are tested in-process from fixtures in
  [aulo/tests/cmd](../aulo/tests/cmd/README.md). After an intended output change run
  `AULO_UPDATE_FIXTURES=1 ./gradlew :aulo:allTests` and review the diff.
- The speakable-text golden outputs are in `aulo-voice/tests/snapshots`; update them with
  `AULO_UPDATE_FIXTURES=1 ./gradlew :aulo-voice:allTests`.
- A stale `schemas/aulo.schema.json` fails a test; `just schema` rewrites it.

Some tests run only when an environment variable points at an external resource:
`AULO_GRPCURL` (a grpcurl binary), `AULO_KEYCHAIN_TEST` (the real keychain),
`AULO_SHERPA_MODELS` and `AULO_FLEURS` (word error rate on FLEURS).

## C libraries

C libraries come only through Conan. A module applies the `aulo.conan` plugin, lists the
libraries in its `conanfile.txt`, pins recipe revisions in `conan.lock` and binds each one
with a `.def` file. Profiles are in [conan/](../conan/). After changing a `conanfile.txt`,
recreate the lock:

```bash
conan lock create <module>/conanfile.txt --lockfile-out=<module>/conan.lock \
  -pr:h=conan/macosArm64.profile -pr:b=conan/build.profile
```

Packages missing from Conan Center have recipes in `conan/recipes/<name>/`.

## aulo-chat

[[aulo-chat]] is a separate Gradle build with its own commands; see
[aulo-chat/README.md](../aulo-chat/README.md).

## CI

[ci.yml](../.github/workflows/ci.yml):

- checks commit subjects against the Conventional Commits pattern (a task id such as
  `T3.4:` is also accepted);
- on macOS (`macosArm64`), Ubuntu (`linuxX64`) and Windows (`mingwX64`) runs
  `./gradlew test ktlintCheck`, links the release `aulo` and `aulod` executables and the
  test binaries of `aulo-grpc`, `aulo-server` and `aulo-secrets`, then smoke-tests the
  executables with `--version` and `aulo config show --origin`;
- cross-links `linuxArm64` on the Linux job and runs those binaries on an ARM runner.

Draft pull requests skip the build jobs.
[proto.yml](../.github/workflows/proto.yml) runs buf on proto changes and fails when
`docs/api` is not up to date with `buf generate proto`.
