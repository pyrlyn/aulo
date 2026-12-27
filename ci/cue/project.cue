package ci

import "github.com/pyrlyn/ci/pipeline"

pipeline.#Project

// Actions that only this repository uses; the common ones are in github.com/pyrlyn/ci/steps.
pins: {
	buf: {repo: "bufbuild/buf-action", sha: "37ac33d8960807670a6e9719080e885197b09cc6", tag: "v1.7.0"}
}
