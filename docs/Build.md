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
| arbitre, hk, shellcheck | workflow lint and the pre-push hook |
| CUE | generates the workflows from [ci/cue](../ci/cue/) |
| Node, agent-browser, agent-device | browser and device automation CLIs |

`mise.toml` holds the exact versions; [toolchain.md](../toolchain.md) says why each tool and
library is here.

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
mise x -- arbitre                    # lint workflows, composite actions, dependabot.yml
mise x -- arbitre --baseline-write   # refresh the baseline after fixing findings
mise x -- hk install --mise              # install the pre-push hook once per clone
```

ShellCheck 0.12 warns (SC2337) when a pipeline sends output to `grep -q` with `pipefail` enabled. Workflow scripts therefore use here-strings (`<<<`) and run with bash.
Run `python3 scripts/test-workflow-grep.py` to test these checks; the `actionlint` job of `pipeline.yml` runs the same test. To disable the test, remove the
`Test workflow grep checks` step from `ci/cue/workflows.cue` and regenerate.
The test covers the smoke-test and commit-subject checks only.

Generated workflows (`.github/workflows/*.yml`; change `ci/cue/`, never the YAML):

```bash
mise run ci:gen      # vet ci/cue and regenerate the workflows
mise run ci:check    # fail when a committed file differs from the source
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
[aulo-chat/README.md](../aulo-chat/README.md). Its workflow is described under [[#CI]].

## CI

Draft pull requests skip the jobs of every workflow below.

[ci.yml](../.github/workflows/ci.yml):

- checks commit subjects against the Conventional Commits pattern (a task id such as
  `T3.4:` is also accepted);
- on macOS (`macosArm64`), Ubuntu (`linuxX64`) and Windows (`mingwX64`) links the release
  `aulo` and `aulod` executables and the test binaries of `aulo-grpc`, `aulo-server` and
  `aulo-secrets`, runs `./gradlew test ktlintCheck`, then smoke-tests the executables with
  `--version` and `aulo config show --origin`;
- cross-links `linuxArm64` on the Linux job and runs those binaries on an ARM runner.

[aulo-chat.yml](../.github/workflows/aulo-chat.yml), for pull requests that change `aulo-chat/` or
`proto/`:

- on Ubuntu runs the tests of the development server, the shared module and the desktop UI, and
  builds the debug APK;
- on macOS links the iOS framework.

It is not part of `pipeline / gate`, and `/ci` does not start it; start it by hand from the Actions
page to check a later commit.

> [!warning] CI may not run the tests
> While the repository variable `SKIP_CI_TESTS` is `true`, CI leaves out `test` and
> `ktlintCheck` and only links and smoke-tests; the job then shows a `SKIP_CI_TESTS` notice.
> Run `./gradlew test ktlintCheck` locally before merging. `MACOS_CI_DISABLED` turns the
> macOS job into a no-op in the same way. Both variables apply to `aulo-chat.yml` too.

The workflows are generated from [ci/cue](../ci/cue/) and the shared `github.com/pyrlyn/ci`
module. [pipeline.yml](../.github/workflows/pipeline.yml) checks that the YAML is up to date,
lints the workflows and runs the CodeQL and Semgrep scans, also once a week. Its
`pipeline / gate` job fails when any of them did not pass.

[proto.yml](../.github/workflows/proto.yml) runs buf on proto changes and fails when
`docs/api` is not up to date with `buf generate proto`.
