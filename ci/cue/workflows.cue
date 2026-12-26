// GitHub Actions workflows of aulo generated from CUE. .github/workflows/pipeline.yml and
// ci-command.yml are generated from this package with `mise run ci:gen`; `mise run ci:check` fails
// when they differ from the committed files. Edit this file, never the YAML. The Kotlin/Native Gradle build is not
// here: it lives in the hand-written ci.yml, which the pipeline calls.
//
// Order: the linters and scans, then the Linux build and tests, then macOS and Windows. A failed job
// stops the rest. A pull request starts CI once, when it is opened or marked ready for review;
// drafts and later pushes start nothing. Comment `/ci` or `run ci` on the pull request to run it for
// the last commit. GitHub does not count such a run on the pull request, so `manual-result` copies
// its result to the commit, the required check included.
package ci

import (
	"encoding/json"

	"cue.dev/x/githubactions"
	shared "github.com/pyrlyn/ci/steps"
)

// Action pins that the shared github.com/pyrlyn/ci module (package steps) does not carry yet.
// The same versions pyrlyn-archive/ci-old ran here before.
_pins: {
	codeqlInit:    {repo: "github/codeql-action/init", sha: "24c54180a607b1449ed407dd24f251e4e9147c8d", tag: "v4.38.3"}
	codeqlAnalyze: {repo: "github/codeql-action/analyze", sha: "24c54180a607b1449ed407dd24f251e4e9147c8d", tag: "v4.38.3"}
	uploadSarif:   {repo: "github/codeql-action/upload-sarif", sha: "24c54180a607b1449ed407dd24f251e4e9147c8d", tag: "v4.38.3"}
	setupGradle:   {repo: "gradle/actions/setup-gradle", sha: "8da46b539cd8fe6ab27ca75128919a18d757604c", tag: "v6.4.1"}
}
_uses: {for k, p in _pins {(k): "\(p.repo)@\(p.sha)"}}

_semgrepImage: "semgrep/semgrep@sha256:acaac22ffc7b7cc5926de0751b223bce0b2491c33d18422fa72f632c78d81198"

// The commit of pyrlyn/packages (pyrlyn-kit and the shared build settings) that CI builds with. Bump
// it when aulo needs newer shared code, here and in the hand-written ci.yml.
_packagesRef: "cc286918bf40a71aa09dd5cfcf6497fc173d36de"

// The targets of ci.yml, by stage. linuxArm64 is cross-linked by the Linux x86_64 job.
_linuxTargets: [
	{os: "ubuntu-24.04", target: "linuxX64", task: "LinuxX64", ext: "kexe"},
]
_desktopTargets: [
	{os: "macos-15", target: "macosArm64", task: "MacosArm64", ext: "kexe"},
	{os: "windows-2025", target: "mingwX64", task: "MingwX64", ext: "exe"},
]

// Shared workflows and the stop action of pyrlyn/ci, at one commit.
_ciSha: "6ef9d2e4bb1b1e1bcd3b33fad962d0de7e29d106"

// Draft pull requests skip every job until marked ready (the trigger lists ready_for_review).
_notDraft: "github.event_name != 'pull_request' || !github.event.pull_request.draft"

// Last step of a job that has others beside it: a failure cancels the whole run. The job needs
// `actions: write`.
_stopRun: {
	if:   "failure()"
	uses: "pyrlyn/ci/.github/actions/stop-run@\(_ciSha)"
}
_stopPermissions: {
	contents: "read"
	actions:  "write"
}

// The jobs of the first stage.
_checks: ["cue", "actionlint", "commits", "ktlint", "codeql", "semgrep"]

workflows: pipeline: githubactions.#Workflow & {
	name: "pipeline"
	on: {
		push: branches: ["main"]
		pull_request: {
			branches: ["main"]
			types:    ["opened", "reopened", "ready_for_review"]
		}
		schedule:          [{cron: "17 4 * * 1"}]
		workflow_dispatch: {}
	}
	// A pull request and the manual runs of its branch share a group. Runs of main wait in a queue.
	concurrency: {
		group:                "pipeline-${{ github.event.pull_request.head.label || format('{0}:{1}', github.repository_owner, github.ref_name) }}"
		"cancel-in-progress": "${{ github.ref != 'refs/heads/main' }}"
	}
	permissions: contents: "read"

	jobs: {
		// The generated YAML must match ci/cue.
		cue: {
			name:              "cue"
			if:                _notDraft
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 10
			permissions:       _stopPermissions
			steps: [
				shared.#Checkout & {with: "persist-credentials": false},
				shared.#MiseInstall & {with: {install_args: "cue python", version: "2026.12.10"}},
				{
					name: "Vet ci/cue and check the generated workflow"
					// Only cue and python are installed; the task must not pull the rest of mise.toml.
					env: MISE_TASK_RUN_AUTO_INSTALL: "false"
					run: "mise run ci:check"
				},
				_stopRun,
			]
		}

		// The workflow lint the pre-push hook (hk.pkl) runs, with .github/jactionlint.yaml.
		actionlint: {
			name:              "actionlint"
			if:                _notDraft
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 10
			permissions:       _stopPermissions
			steps: [
				shared.#Checkout & {with: "persist-credentials": false},
				shared.#MiseInstall & {with: {install_args: "github:jdx/jactionlint shellcheck", version: "2026.12.10"}},
				{run: "jactionlint --color"},
				_stopRun,
			]
		}

		// A manual run compares with main. On a push to main there is nothing left to compare, so the
		// job passes at once.
		commits: {
			name:              "commits"
			if:                _notDraft
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 5
			permissions:       _stopPermissions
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
						  if ! printf '%s\\n' "$subject" | grep -Eq "$pattern"; then
						    echo "neither '<task id>: <title>' nor a Conventional Commit: $sha $subject" >&2
						    bad=1
						  fi
						done
						exit $bad
						"""
				},
				_stopRun,
			]
		}

		// ktlint alone, before anything is built. The build in ci.yml repeats it on every target as
		// part of its one Gradle run. The tools are the ones the build installs.
		ktlint: {
			name:              "ktlint"
			if:                _notDraft
			"runs-on":         "ubuntu-24.04"
			"timeout-minutes": 20
			permissions:       _stopPermissions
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
				{uses: _uses.setupGradle},
				{
					// Restore only: this job must not save a toolchain without what the build adds to it.
					name: "Restore the Kotlin/Native toolchain"
					uses: "actions/cache/restore@\(shared.#Actions.cache.sha)"
					with: {
						path:           "~/.konan"
						key:            "konan-${{ runner.os }}-${{ runner.arch }}-${{ hashFiles('gradle/libs.versions.toml') }}"
						"restore-keys": "konan-${{ runner.os }}-${{ runner.arch }}-"
					}
				},
				{run: "./gradlew ktlintCheck --console=plain"},
				_stopRun,
			]
		}

		// Python covers scripts/; Actions covers the workflows. Kotlin/Native is not extracted by
		// CodeQL's java-kotlin mode (that extractor traces a JVM compilation).
		codeql: {
			name:              "codeql / ${{ matrix.language }}"
			if:                _notDraft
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
					uses: _uses.codeqlInit
					with: {
						languages:    "${{ matrix.language }}"
						"build-mode": "none"
						queries:      "security-and-quality"
					}
				},
				{uses: _uses.codeqlAnalyze, with: category: "/language:${{ matrix.language }}"},
				_stopRun,
			]
		}

		semgrep: {
			name:              "semgrep"
			if:                _notDraft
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
					uses: _uses.uploadSarif
					if:   "always() && hashFiles('semgrep.sarif') != ''"
					with: {
						sarif_file: "semgrep.sarif"
						category:   "semgrep"
					}
				},
				_stopRun,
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
			if:                "always() && (\(_notDraft))"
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

		"manual-result": {
			name:  "manual result"
			needs: [for j in _checks {j}, "linux", "desktop", "required"]
			if:    "always() && github.event_name == 'workflow_dispatch'"
			permissions: statuses: "write"
			uses: "pyrlyn/ci/.github/workflows/ci-report.yml@\(_ciSha)"
			with: {
				needs:    "${{ toJSON(needs) }}"
				required: "pipeline / gate=required"
			}
		}
	}
}

// Comment `/ci`, `run ci` or `запусти ci` on a pull request to run pipeline.yml for its last commit.
// Needs write access to the repository. GitHub starts this workflow from the default branch. The
// shared workflow checks the author's access and never runs code of the pull request.
workflows: "ci-command": githubactions.#Workflow & {
	name: "CI command"
	on: issue_comment: types: ["created"]
	permissions: {}
	// One group per comment, so that a later comment never drops the command.
	concurrency: {
		group:                "ci-command-${{ github.event.comment.id }}"
		"cancel-in-progress": true
	}
	jobs: command: {
		permissions: {
			actions:         "write"
			contents:        "read"
			"pull-requests": "write"
			statuses:        "write"
		}
		uses: "pyrlyn/ci/.github/workflows/ci-command.yml@\(_ciSha)"
		with: workflows: "pipeline.yml"
	}
}
