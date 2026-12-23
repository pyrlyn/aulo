// GitHub Actions workflows of aulo generated from CUE. .github/workflows/pipeline.yml is
// generated from this package with `mise run ci:gen`; `mise run ci:check` fails when it differs
// from the committed file. Edit this file, never the YAML. The Kotlin/Native Gradle build is not
// here: it lives in the hand-written ci.yml.
package ci

import (
	"cue.dev/x/githubactions"
	shared "github.com/pyrlyn/ci/steps"
)

// Action pins that the shared github.com/pyrlyn/ci module (package steps) does not carry yet.
// The same versions pyrlyn-archive/ci-old ran here before.
_pins: {
	sonar:         {repo: "SonarSource/sonarqube-scan-action", sha: "df8fcbf68e4d0aa897a60b23717c13dec6bfe079", tag: "v9.0.0"}
	codeqlInit:    {repo: "github/codeql-action/init", sha: "24c54180a607b1449ed407dd24f251e4e9147c8d", tag: "v4.38.3"}
	codeqlAnalyze: {repo: "github/codeql-action/analyze", sha: "24c54180a607b1449ed407dd24f251e4e9147c8d", tag: "v4.38.3"}
	uploadSarif:   {repo: "github/codeql-action/upload-sarif", sha: "24c54180a607b1449ed407dd24f251e4e9147c8d", tag: "v4.38.3"}
}
_uses: {for k, p in _pins {(k): "\(p.repo)@\(p.sha)"}}

_semgrepImage: "semgrep/semgrep@sha256:acaac22ffc7b7cc5926de0751b223bce0b2491c33d18422fa72f632c78d81198"

// Draft pull requests skip every job until marked ready (the trigger lists ready_for_review).
_notDraft: "github.event_name != 'pull_request' || !github.event.pull_request.draft"

workflows: pipeline: githubactions.#Workflow & {
	name: "pipeline"
	on: {
		push: branches: ["main"]
		pull_request: {
			branches: ["main"]
			types:    ["opened", "synchronize", "reopened", "ready_for_review"]
		}
		schedule:          [{cron: "17 4 * * 1"}]
		workflow_dispatch: {}
	}
	concurrency: {
		group:                "pipeline-${{ github.event.pull_request.number || github.ref }}"
		"cancel-in-progress": "${{ github.event_name == 'pull_request' }}"
	}
	permissions: contents: "read"

	jobs: {
		// The generated YAML must match ci/cue.
		cue: {
			name:              "cue"
			if:                _notDraft
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 10
			steps: [
				shared.#Checkout & {with: "persist-credentials": false},
				shared.#MiseInstall & {with: install_args: "cue python"},
				{
					name: "Vet ci/cue and check the generated workflow"
					// Only cue and python are installed; the task must not pull the rest of mise.toml.
					env: MISE_TASK_RUN_AUTO_INSTALL: "false"
					run: "mise run ci:check"
				},
			]
		}

		sonar: {
			if:                "${{ github.event_name != 'pull_request' || (!github.event.pull_request.draft && github.event.pull_request.head.repo.full_name == github.repository && github.actor != 'dependabot[bot]' && github.event.pull_request.user.login != 'dependabot[bot]') }}"
			needs:             ["cue"]
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 15
			steps: [
				{uses: "actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1", with: {"persist-credentials": false, "fetch-depth": 0}},
				{uses: _uses.sonar, env: SONAR_TOKEN: "${{ secrets.SONAR_TOKEN }}"},
			]
		}
		// The workflow lint the pre-push hook (hk.pkl) runs, with .github/jactionlint.yaml.
		actionlint: {
			name:              "actionlint"
			if:                _notDraft
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 10
			steps: [
				shared.#Checkout & {with: "persist-credentials": false},
				shared.#MiseInstall & {with: install_args: "github:jdx/jactionlint shellcheck"},
				{run: "jactionlint --color"},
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
				actions:           "read"
				"security-events": "write"
			}
			strategy: {
				"fail-fast": false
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
			]
		}

		semgrep: {
			name:              "semgrep"
			if:                _notDraft
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 30
			permissions: {
				contents:          "read"
				actions:           "read"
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
			]
		}

		// The required check of the protect-main ruleset. It keeps the name `pipeline / gate` that
		// the old reusable workflow produced, so the ruleset does not change. On a draft every job
		// is skipped and so is this one.
		required: {
			name:              "pipeline / gate"
			"runs-on":         "ubuntu-latest"
			"timeout-minutes": 5
			needs:             ["cue", "actionlint", "codeql", "semgrep"]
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
	}
}
