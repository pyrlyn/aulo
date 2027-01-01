# T15.5. Done

[docs/api/aulo.v1.md](../../docs/api/aulo.v1.md) is generated from `proto/` by `just api-docs`
(`buf generate proto` with `buf.gen.yaml`).

Checked against "reference regenerates in CI": the step `API reference is up to date` of
[proto.yml](../../.github/workflows/proto.yml) regenerates the reference on every pull request that
touches `proto/`, `buf.gen.yaml` or `docs/api/` and fails when the committed file differs. Its last
run passed: https://github.com/pyrlyn/aulo/actions/runs/38727426922 (2026-10-15).

Not part of this card: a hand-written API guide. The user guide is T15.4.
