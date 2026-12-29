// GitHub Actions workflow `pipeline` of aulo. All workflows in .github/workflows are generated from this
// package with `mise run ci:gen`; `mise run ci:check` fails when they differ from the committed files.
// Edit these files, never the YAML. The rules every repository shares (when CI starts, concurrency,
// the stop step, the manual result) and the action pins come from github.com/pyrlyn/ci. The
// Kotlin/Native Gradle build is in ci.cue; this pipeline calls it.
//
// Order: the linters and scans, then the Linux build and tests, then macOS and Windows. A failed job
// stops the rest. A pull request starts CI once, when it is opened or marked ready for review;
// drafts and later pushes start nothing. Comment `/ci` or `run ci` on the pull request to run it for
// the last commit. GitHub does not count such a run on the pull request, so `manual-result` copies
// its result to the commit, the required check included.
package ci

import (
	"encoding/json"

	rules "github.com/pyrlyn/ci/pipeline"
	shared "github.com/pyrlyn/ci/steps"
)

_semgrepImage: "semgrep/semgrep@sha256:acaac22ffc7b7cc5926de0751b223bce0b2491c33d18422fa72f632c78d81198"

// The commit of pyrlyn/packages (pyrlyn-kit and the shared build settings) that CI builds with. Bump
// it when aulo needs newer shared code; the build in ci.cue takes the same commit.
_packagesRef: "cc286918bf40a71aa09dd5cfcf6497fc173d36de"

// The targets of the build in ci.cue, by stage. linuxArm64 is cross-linked by the Linux x86_64 job.
_linuxTargets: [
	{os: "ubuntu-24.04", target: "linuxX64", task: "LinuxX64", ext: "kexe"},
]
_desktopTargets: [
	{os: "macos-15", target: "macosArm64", task: "MacosArm64", ext: "kexe"},
	{os: "windows-2025", target: "mingwX64", task: "MingwX64", ext: "exe"},
]

// The jobs of the first stage.
_checks: ["cue", "actionlint", "commits", "ktlint", "codeql", "semgrep"]

workflows: pipeline: {
	name: "pipeline"
	on: {
		push: branches: ["main"]
		pull_request: {
			branches: ["main"]
			types:    rules.#PullRequestTypes
		}
		schedule:          [{cron: "17 4 * * 1"}]
		workflow_dispatch: {}
	}
	// A pull request and the manual runs of its branch share a group. Runs of main wait in a queue.
	concurrency: rules.#Concurrency & {
		#prefix:              "pipeline"
		"cancel-in-progress": "${{ github.ref != 'refs/heads/main' }}"
	}
	permissions: contents: "read"

	jobs: {
		// The generated YAML must match ci/cue.
		cue: rules.#Generated & {name: "cue", #stopRun: true}

		// The workflow lint the pre-push hook (hk.pkl) runs, with .github/jactionlint.yaml.
		actionlint: {
			name:              "actionlint"
			if:                rules.#NotDraft
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 10
			permissions:       rules.#StopPermissions
			steps: [
				shared.#Checkout & {with: "persist-credentials": false},
				shared.#MiseInstall & {with: {install_args: "github:jdx/jactionlint shellcheck", version: "2026.12.10"}},
				{run: "jactionlint --color"},
				{name: "Test workflow grep checks", run: "python3 scripts/test-workflow-grep.py"},
				rules.#StopRun,
			]
		}

		// A manual run compares with main. On a push to main there is nothing left to compare, so the
		// job passes at once.
		commits: {
			name:              "commits"
			if:                rules.#NotDraft
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 5
			permissions:       rules.#StopPermissions
			steps: [
				// Full history: the check ranges from the base branch to HEAD.
				shared.#Checkout & {with: {"fetch-depth": 0, "persist-credentials": false}},
				{
					name: "Commit subjects"
					env: BASE_REF: "${{ github.base_ref || 'main' }}"
					run: """
						# An unresolvable base must be an error: rev-list would print nothing and the
						# check would pass itself.
						base="origin/$BASE_REF"
						git rev-parse -q --verify "$base^{commit}" > /dev/null \\
						  || { echo "base branch $base not found" >&2; exit 1; }
						# Merge commits are skipped (git writes their subjects), and so are reverts, which
						# git writes in its own format. Every offender is listed before the step fails.
						pattern='^(T[0-9]+(\\.[0-9]+)*|(feat|fix|docs|ci|test|chore|style|refactor|perf|build)(\\([a-z0-9._/-]+\\))?!?): .+'
						bad=0
						for sha in $(git rev-list --no-merges --reverse "$base..HEAD"); do
						  subject=$(git log -1 --format=%s "$sha")
						  case "$subject" in
						    "Revert "*) continue ;;
						  esac
						  if ! grep -Eq "$pattern" <<<"$subject"; then
						    echo "neither '<task id>: <title>' nor a Conventional Commit: $sha $subject" >&2
						    bad=1
						  fi
						done
						exit $bad
						"""
				},
				rules.#StopRun,
			]
		}

		// ktlint alone, before anything is built. The build in ci.cue repeats it on every target as
		// part of its one Gradle run. The tools are the ones the build installs.
		ktlint: {
			name:              "ktlint"
			if:                rules.#NotDraft
			"runs-on":         "ubuntu-24.04"
			"timeout-minutes": 20
			permissions:       rules.#StopPermissions
			env: {
				KOTLIN_KIT_DIR:      "${{ github.workspace }}/packages/pyrlyn-kit"
				SHARED_SETTINGS_DIR: "${{ github.workspace }}/packages/shared-settings"
			}
			steps: [
				shared.#Checkout & {with: "persist-credentials": false},
				shared.#Checkout & {
					with: {
						repository:            "pyrlyn/packages"
						ref:                   _packagesRef
						path:                  "packages"
						"persist-credentials": false
					}
				},
				shared.#MiseInstall & {with: {install_args: "java python uv conan cmake ninja", version: "2026.12.10"}},
				{uses: shared.#Actions.setupGradle.ref},
				{
					// Restore only: this job must not save a toolchain without what the build adds to it.
					name: "Restore the Kotlin/Native toolchain"
					uses: shared.#Actions.cacheRestore.ref
					with: {
						path:           "~/.konan"
						key:            "konan-${{ runner.os }}-${{ runner.arch }}-${{ hashFiles('gradle/libs.versions.toml') }}"
						"restore-keys": "konan-${{ runner.os }}-${{ runner.arch }}-"
					}
				},
				{run: "./gradlew ktlintCheck --console=plain"},
				rules.#StopRun,
			]
		}

		// Python covers scripts/; Actions covers the workflows. Kotlin/Native is not extracted by
		// CodeQL's java-kotlin mode (that extractor traces a JVM compilation).
		codeql: {
			name:              "codeql / ${{ matrix.language }}"
			if:                rules.#NotDraft
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 30
			permissions: {
				contents:          "read"
				actions:           "write"
				"security-events": "write"
			}
			strategy: {
				"fail-fast": true
				matrix: language: ["actions", "python"]
			}
			steps: [
				shared.#Checkout & {with: "persist-credentials": false},
				{
					uses: shared.#Actions.codeqlInit.ref
					with: {
						languages:    "${{ matrix.language }}"
						"build-mode": "none"
						queries:      "security-and-quality"
					}
				},
				{uses: shared.#Actions.codeqlAnalyze.ref, with: category: "/language:${{ matrix.language }}"},
				rules.#StopRun,
			]
		}

		semgrep: {
			name:              "semgrep"
			if:                rules.#NotDraft
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 30
			permissions: {
				contents:          "read"
				actions:           "write"
				"security-events": "write"
			}
			container: image: _semgrepImage
			steps: [
				shared.#Checkout & {with: "persist-credentials": false},
				{name: "Semgrep scan", run: "semgrep scan --config p/default --sarif --output semgrep.sarif --metrics off"},
				{
					// Code scanning shows suppressed results as open alerts; drop them before upload.
					name: "Drop nosemgrep-suppressed results"
					if:   "always() && hashFiles('semgrep.sarif') != ''"
					run: """
						python3 - <<'PY'
						import json

						with open("semgrep.sarif", encoding="utf-8") as f:
						    sarif = json.load(f)
						dropped = 0
						for run in sarif.get("runs", []):
						    results = run.get("results", [])
						    kept = [r for r in results if not r.get("suppressions")]
						    dropped += len(results) - len(kept)
						    run["results"] = kept
						with open("semgrep.sarif", "w", encoding="utf-8") as f:
						    json.dump(sarif, f)
						print(f"dropped {dropped} nosemgrep-suppressed result(s)")
						PY
						"""
				},
				{
					uses: shared.#Actions.codeqlSarif.ref
					if:   "always() && hashFiles('semgrep.sarif') != ''"
					with: {
						sarif_file: "semgrep.sarif"
						category:   "semgrep"
					}
				},
				rules.#StopRun,
			]
		}

		// The Kotlin/Native build, Linux first; the weekly run is for the scans only.
		linux: {
			name:  "linux"
			needs: _checks
			if:    "github.event_name != 'schedule'"
			uses:  "./.github/workflows/ci.yml"
			with: {
				targets: json.Marshal(_linuxTargets)
			}
		}

		desktop: {
			name:  "desktop"
			needs: ["linux"]
			uses:  "./.github/workflows/ci.yml"
			with: {
				targets: json.Marshal(_desktopTargets)
			}
		}

		// The required check of the protect-main ruleset. It keeps the name `pipeline / gate` that
		// the old reusable workflow produced, so the ruleset does not change. It covers the
		// linters and scans, not the builds. On a draft every job is skipped and so is this one.
		required: {
			name:              "pipeline / gate"
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 5
			needs:             _checks
			if:                "always() && (\(rules.#NotDraft))"
			steps: [{
				name: "Required jobs passed"
				env: {
					RESULTS: "${{ join(needs.*.result, ' ') }}"
				}
				run: """
					for r in $RESULTS; do
					  [ "$r" = success ] || { echo "::error::a required job ended with: $r"; exit 1; }
					done
					"""
			}]
		}

		"manual-result": rules.#ManualResult & {
			needs: [for j in _checks {j}, "linux", "desktop", "required"]
			with: required: "pipeline / gate=required"
		}
	}
}
