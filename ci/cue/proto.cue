package ci

import (
	"github.com/pyrlyn/ci/pipeline"
	shared "github.com/pyrlyn/ci/steps"
)

workflows: proto: {
	name: "proto"
	on: pull_request: {
		paths: [
			"proto/**",
			"buf.gen.yaml",
			"docs/api/**",
			".github/workflows/proto.yml",
		]
		types: ["opened", "synchronize", "reopened", "ready_for_review"]
	}
	permissions: contents: "read"
	concurrency: {
		group:                "${{ github.workflow }}-${{ github.event.pull_request.number || github.ref }}"
		"cancel-in-progress": true
	}
	jobs: buf: {
		"timeout-minutes": 15
		if:                pipeline.#NotDraft
		"runs-on":         "ubuntu-latest"
		steps: [{
			uses: shared.#Actions.checkout.ref
			with: "persist-credentials": false
		}, {
			// lint, format and breaking are on by default for pull requests; breaking
			// compares against the PR's base branch, so a renumbered or removed field
			// fails the build.
			uses: pins.buf.ref
			with: {
				input:    "proto"
				lint:     true
				format:   true
				breaking: true
				// Reporting only through the job status: comments need a token write
				// scope this check does not otherwise want.
				pr_comment: false
				// No BSR push or archive: the protos are not published there.
				push:    false
				archive: false
			}
		}, {

			// The reference is generated, so a hand edit or a proto change without a regenerate
			// shows up as drift. --intent-to-add makes a brand new file count as a diff too.
			// buf-action leaves buf on PATH for this step.
			name: "API reference is up to date"
			run: """
				buf generate proto
				git add --intent-to-add docs/api
				git diff --exit-code docs/api

				"""
		}]
	}
}
