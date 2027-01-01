package ci

import (
	rules "github.com/pyrlyn/ci/pipeline"
	shared "github.com/pyrlyn/ci/steps"
)

// The official client, a Gradle build of its own. Pull requests that touch it, or the contract it
// is generated from, build and test it: desktop, Android and the development server on Linux, then
// the iOS framework on macOS. It starts as pipeline.yml does, once when the pull request is opened
// or marked ready; run it by hand to check a later commit.
workflows: "aulo-chat": {
	name: "aulo-chat"
	on: {
		pull_request: {
			branches: ["main"]
			paths: [
				"aulo-chat/**",
				"proto/**",
				".github/workflows/aulo-chat.yml",
			]
			types: rules.#PullRequestTypes
		}
		workflow_dispatch: {}
	}
	permissions: contents: "read"
	concurrency: rules.#Concurrency & {#prefix: "aulo-chat"}

	// Gradle resolves :proto's sources from ../proto, so the whole repository is checked out.
	_setup: [
		shared.#Checkout & {with: "persist-credentials": false},
		shared.#MiseInstall & {with: {install_args: "java", version: "2026.12.15"}},
		{uses: shared.#Actions.setupGradle.ref},
	]

	jobs: {
		linux: {
			name:              "desktop, Android and server"
			if:                rules.#NotDraft
			"runs-on":         "ubuntu-24.04"
			"timeout-minutes": 45
			defaults: run: "working-directory": "aulo-chat"
			env: SKIP_TESTS: "${{ vars.SKIP_CI_TESTS == 'true' }}"
			steps: [
				for s in _setup {s},
				{
					// One Gradle invocation, as in ci.cue. The tests compile the desktop target.
					name: "Test and build"
					run: """
						tasks=(:androidApp:assembleDebug)
						if [ "$SKIP_TESTS" = true ]; then
						  echo "::notice title=SKIP_CI_TESTS::tests skipped by SKIP_CI_TESTS"
						  tasks+=(:server:classes :shared:jvmMainClasses :composeApp:jvmMainClasses)
						else
						  tasks+=(:server:test :shared:jvmTest :composeApp:jvmTest)
						fi
						./gradlew "${tasks[@]}" --console=plain
						"""
				},
			]
		}

		// Kotlin/Native links the iOS framework only on macOS.
		ios: {
			name:              "iOS framework"
			needs:             "linux"
			if:                "vars.MACOS_CI_DISABLED != 'true'"
			"runs-on":         "macos-15"
			"timeout-minutes": 60
			defaults: run: "working-directory": "aulo-chat"
			steps: [
				for s in _setup {s},
				{
					name: "Cache the Kotlin/Native toolchain"
					uses: shared.#Actions.cache.ref
					with: {
						path: "~/.konan"
						key:  "konan-aulo-chat-${{ runner.os }}-${{ runner.arch }}-${{ hashFiles('aulo-chat/gradle/libs.versions.toml') }}"
					}
				},
				{
					name: "Link the framework"
					run:  "./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64 --console=plain"
				},
			]
		}
	}
}
