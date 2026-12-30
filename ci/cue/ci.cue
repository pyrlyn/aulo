package ci

import (
	shared "github.com/pyrlyn/ci/steps"
)

// The Gradle Kotlin/Native build. Each target builds and tests on its own runner (cinterop with
// native libraries cannot be cross-built in general); linuxArm64 is cross-linked on Linux x86_64 and
// run on an arm64 runner. pipeline.yml calls this workflow twice, after its linters: first with the
// Linux target, then with macOS and Windows. It has the triggers and says when CI runs.
workflows: ci: {
	name: "CI"
	on: workflow_call: inputs: targets: {
		description: "Targets to build, a JSON list of objects with os, target, task and ext"
		type:        "string"
		required:    true
	}
	permissions: contents: "read"

	// Shared Kotlin/Native libraries (pyrlyn-kit) and the build settings they need, from a checkout of
	// pyrlyn/packages next to the repository (settings.gradle.kts reads these variables).
	env: {
		KOTLIN_KIT_DIR:      "${{ github.workspace }}/packages/pyrlyn-kit"
		SHARED_SETTINGS_DIR: "${{ github.workspace }}/packages/shared-settings"
	}
	jobs: {
		build: {
			name: "${{ matrix.os }} (${{ matrix.target }})"
			// Fork PRs keep the hosted macOS label; MACOS_CI_DISABLED moves the macOS job to Ubuntu as a no-op.
			"runs-on":         "${{ matrix.os }}"
			"timeout-minutes": 60
			strategy: {
				"fail-fast": true
				matrix: include: "${{ fromJSON(inputs.targets) }}"
			}
			defaults: run: shell: "bash"
			env: {
				RUN:        "${{ !(vars.MACOS_CI_DISABLED == 'true' && startsWith(matrix.os, 'macos')) }}"
				SKIP_TESTS: "${{ vars.SKIP_CI_TESTS == 'true' }}"
			}
			steps: [{
				if:   "env.RUN == 'true'"
				uses: shared.#Actions.checkout.ref
				with: "persist-credentials": false
			}, {
				if:   "env.RUN == 'true'"
				uses: shared.#Actions.checkout.ref
				with: {
					repository:            "pyrlyn/packages"
					ref:                   _packagesRef
					path:                  "packages"
					"persist-credentials": false
				}
			}, {

				// The JDK and what builds the C libraries with Conan: SQLite for Windows (pyrlyn-kit's
				// db-native) and nghttp2 for Linux and Windows (aulo-grpc). mise installs Conan with uv into
				// its pinned Python; the lint and agent tools in mise.toml are not needed to build.
				if:   "env.RUN == 'true'"
				name: "Install the JDK and the C library build tools (mise.toml)"
				uses: shared.#Actions.mise.ref
				with: {
					version:      "2026.12.15"
					install_args: "java python uv conan cmake ninja"
				}
			}, {
				if:   "env.RUN == 'true'"
				uses: shared.#Actions.setupGradle.ref
			}, {
				if:   "env.RUN == 'true'"
				name: "Cache the Kotlin/Native toolchain"
				uses: shared.#Actions.cache.ref
				with: {
					path: "~/.konan"
					key:  "konan-${{ runner.os }}-${{ runner.arch }}-${{ hashFiles('gradle/libs.versions.toml') }}"
					// pyrlyn-kit's conan script reads konan.properties when Gradle creates its task, before
					// Kotlin/Native is downloaded; an older cache still holds the toolchain after a catalog
					// change that leaves the Kotlin version alone.
					"restore-keys": "konan-${{ runner.os }}-${{ runner.arch }}-"
				}
			}, {

				// pyrlyn-kit's conan script reads konan.properties while Gradle creates the Windows task, and
				// Gradle downloads Kotlin/Native only later, so a run without a warm cache always failed there.
				// The archive comes from Maven Central, where the Kotlin Gradle plugin fetches it too.
				if:    "env.RUN == 'true' && runner.os == 'Windows'"
				name:  "Fetch Kotlin/Native on a cold cache"
				shell: "pwsh"
				run: """
					$version = (Select-String -Path gradle/libs.versions.toml -Pattern '^kotlin = "(.+)"$').Matches[0].Groups[1].Value
					$konan = Join-Path $HOME '.konan'
					$dist = Join-Path $konan "kotlin-native-prebuilt-windows-x86_64-$version"
					if (Test-Path (Join-Path $dist 'konan/konan.properties')) { exit 0 }
					$url = "https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-native-prebuilt/$version/kotlin-native-prebuilt-$version-windows-x86_64.zip"
					$zip = Join-Path $env:RUNNER_TEMP 'kotlin-native.zip'
					Invoke-WebRequest -Uri $url -OutFile $zip
					# Maven Central may serve the checksum as bytes, so it is read from a file, not .Content.
					Invoke-WebRequest -Uri "$url.sha1" -OutFile "$zip.sha1"
					$expected = (Get-Content -Raw "$zip.sha1").Trim().Split()[0]
					$actual = (Get-FileHash -Algorithm SHA1 $zip).Hash
					if ($actual -ne $expected) { throw "Kotlin/Native $version checksum mismatch: $actual, expected $expected" }
					New-Item -ItemType Directory -Force $konan | Out-Null
					Expand-Archive -Path $zip -DestinationPath $konan
					if (-not (Test-Path (Join-Path $dist 'konan/konan.properties'))) { throw "konan.properties is not in $dist" }

					"""
			}, {

				// One Gradle invocation: each extra one re-resolves the build classpath, and Maven Central
				// answers GitHub's Linux runners with 429 often enough to fail a second pass.
				if:   "env.RUN == 'true'"
				name: "Test, lint and link"
				env: {
					TASK:   "${{ matrix.task }}"
					TARGET: "${{ matrix.target }}"
				}
				run: """
					# The aulo-grpc and aulo-server test binaries link nghttp2, which Conan builds on this
					# runner; the executables do not link it until aulod serves gRPC (T3.6).
					tasks=(":aulo:linkAuloReleaseExecutable$TASK" ":aulo:linkAulodReleaseExecutable$TASK")
					tasks+=(":aulo-grpc:linkDebugTest$TASK" ":aulo-server:linkDebugTest$TASK" ":aulo-secrets:linkDebugTest$TASK")
					if [ "$SKIP_TESTS" = true ]; then
					  echo "::notice title=SKIP_CI_TESTS::tests skipped by SKIP_CI_TESTS"
					else
					  tasks+=(test ktlintCheck)
					fi
					# linuxArm64 is cross-linked here and run by the linux-arm64 job.
					if [ "$TARGET" = linuxX64 ]; then
					  tasks+=(:aulo:linkAuloReleaseExecutableLinuxArm64 :aulo:linkAulodReleaseExecutableLinuxArm64 :aulo:linkDebugTestLinuxArm64)
					  tasks+=(:aulo-grpc:linkDebugTestLinuxArm64 :aulo-server:linkDebugTestLinuxArm64 :aulo-secrets:linkDebugTestLinuxArm64)
					fi
					./gradlew "${tasks[@]}" --console=plain

					"""
			}, {
				if:   "env.RUN == 'true'"
				name: "Smoke test"
				env: {
					TARGET: "${{ matrix.target }}"
					EXT:    "${{ matrix.ext }}"
				}
				run: """
					for exe in aulo aulod; do
					  out=$("aulo/build/bin/$TARGET/${exe}ReleaseExecutable/$exe.$EXT" --version)
					  echo "$out"
					  printf '%s\\n' "$out" | grep -q "^$exe " || { echo "$exe did not print its version" >&2; exit 1; }
					done
					out=$("aulo/build/bin/$TARGET/auloReleaseExecutable/aulo.$EXT" config show --origin)
					echo "$out"
					printf '%s\\n' "$out" | grep -q '^policy.approval_timeout_secs = 60  # built-in defaults' || { echo "aulo config show failed" >&2; exit 1; }

					"""
			}, {
				if:   "env.RUN == 'true' && matrix.target == 'linuxX64'"
				uses: shared.#Actions.uploadArtifact.ref
				with: {
					name: "linuxArm64-binaries"
					path: """
						aulo/build/bin/linuxArm64/auloReleaseExecutable/aulo.kexe
						aulo/build/bin/linuxArm64/aulodReleaseExecutable/aulod.kexe
						aulo/build/bin/linuxArm64/debugTest/test.kexe

						"""
					"if-no-files-found": "error"
					"retention-days":    3
				}
			}, {
				if:   "env.RUN == 'true'"
				uses: shared.#Actions.uploadArtifact.ref
				with: {
					name: "aulo-${{ matrix.target }}"
					path: """
						aulo/build/bin/${{ matrix.target }}/auloReleaseExecutable/aulo.${{ matrix.ext }}
						aulo/build/bin/${{ matrix.target }}/aulodReleaseExecutable/aulod.${{ matrix.ext }}

						"""
					"if-no-files-found": "error"
				}
			}]
		}

		// Runs what the Linux x86_64 job cross-linked for linuxArm64: the tests and both executables.
		"linux-arm64": {
			name:              "ubuntu-24.04-arm (linuxArm64)"
			needs:             "build"
			if:                "contains(inputs.targets, 'linuxX64')"
			"runs-on":         "ubuntu-24.04-arm"
			"timeout-minutes": 15
			env: {
				RUN:        "true"
				SKIP_TESTS: "${{ vars.SKIP_CI_TESTS == 'true' }}"
			}
			steps: [{
				if:   "env.RUN == 'true'"
				uses: shared.#Actions.downloadArtifact.ref
				with: {
					name: "linuxArm64-binaries"
					path: "bin"
				}
			}, {
				if:   "env.RUN == 'true' && env.SKIP_TESTS != 'true'"
				name: "Tests"
				run: """
					chmod +x bin/debugTest/test.kexe
					bin/debugTest/test.kexe

					"""
			}, {
				if:   "env.RUN == 'true'"
				name: "Smoke test"
				run: """
					for exe in aulo aulod; do
					  chmod +x "bin/${exe}ReleaseExecutable/$exe.kexe"
					  out=$("bin/${exe}ReleaseExecutable/$exe.kexe" --version)
					  echo "$out"
					  printf '%s\\n' "$out" | grep -q "^$exe " || { echo "$exe did not print its version" >&2; exit 1; }
					done
					out=$(bin/auloReleaseExecutable/aulo.kexe config show --origin)
					echo "$out"
					printf '%s\\n' "$out" | grep -q '^policy.approval_timeout_secs = 60  # built-in defaults' || { echo "aulo config show failed" >&2; exit 1; }

					"""
			}]
		}
	}
}
