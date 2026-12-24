#!/usr/bin/env python3
"""Rewrite generated GitHub Actions YAML so each pinned uses: line is:

    uses: <repo>@<sha> # <tag>

Reads a JSON object of pins ({name: {repo, sha, tag}, ...}) and a YAML file.
If cue export quoted a 'repo@sha # tag' string, it is unquoted into a real comment.
Bare `uses: repo@sha` lines gain ` # tag` when the sha is in the pin map.
Unquoted dotted `version:` values (the mise-action version input) are quoted so YAML
parsers read them as strings. Lines inside block scalars (`run: |` scripts) are literal
text and are never rewritten.
"""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path


# Both arguments must point inside this repository (scripts/ci/ -> repo root).
REPO_ROOT = Path(__file__).resolve().parents[2]

USES_QUOTED = re.compile(
    r"""^(\s+-?\s*uses:\s+)['"]([^'"\s]+@[0-9a-f]{40}) # ([^'"]+)['"]\s*$"""
)
USES_BARE = re.compile(
    r"""^(\s+-?\s*uses:\s+)(?P<repo>[^'"\s#]+@(?P<sha>[0-9a-f]{40}))(?P<rest>\s*(?:#.*)?)?\s*$"""
)

USES_QUOTED_BARE = re.compile(
    r"""^(\s+-?\s*uses:\s+)['"]([^'"\s]+@[0-9a-f]{40})['"]\s*$"""
)

# A mapping key or list item whose value opens a block scalar (`|`, `|-`, `>2+`, ...).
BLOCK_SCALAR = re.compile(
    r"""^(\s*)(?:-\s+)?(?:[^\s#][^:]*:\s*|:\s*)[|>](?:[1-9][+-]?|[+-][1-9]?)?\s*(?:#.*)?$"""
)
LIST_ITEM = re.compile(r"""^(\s*)-(\s|$)""")

# An unquoted dotted mise version, e.g. 2026.11 or 2026.11.14. cue export leaves one-dot
# versions such as 2026.11 unquoted too, and YAML 1.1 parsers read those as floats.
MISE_VERSION = re.compile(r"""^(\s+version:\s+)(\d+(?:\.\d+)+)([ \t]*)$""")


def _indent(line: str) -> int:
    return len(line) - len(line.lstrip(" "))


def _split_lines(text: str) -> list[tuple[str, str, str]]:
    """Split text into (line, body without line ending, line ending) triples."""
    parts = []
    for line in text.splitlines(keepends=True):
        nl = ""
        body = line
        if line.endswith("\n"):
            nl = "\n"
            body = line[:-1]
            if body.endswith("\r"):
                body = body[:-1]
                nl = "\r\n"
        parts.append((line, body, nl))
    return parts


class _Blocks:
    """Tracks whether the current line is literal content of a YAML block scalar."""

    def __init__(self) -> None:
        self.indent: int | None = None

    def content(self, body: str) -> bool:
        """Return True when body is inside a block scalar. Call once per line, in order."""
        if self.indent is not None:
            if not body.strip() or _indent(body) > self.indent:
                return True
            self.indent = None
        if BLOCK_SCALAR.match(body):
            item = LIST_ITEM.match(body)
            # A block opened by a list item (`- run: |`) owns every line indented past the dash.
            self.indent = len(item.group(1)) if item else _indent(body)
        return False


def annotate(text: str, pins: dict) -> str:
    sha_to_tag = {}
    for pin in pins.values():
        if not isinstance(pin, dict):
            continue
        sha, tag = pin.get("sha"), pin.get("tag")
        if sha and tag:
            sha_to_tag[sha] = tag

    blocks = _Blocks()
    out_lines = []
    for line, body, nl in _split_lines(text):
        if blocks.content(body):
            out_lines.append(line)
            continue
        m = USES_QUOTED.match(body)
        if m:
            out_lines.append(f"{m.group(1)}{m.group(2)} # {m.group(3)}{nl}")
            continue
        m = USES_QUOTED_BARE.match(body)
        if m:
            sha = m.group(2).rsplit("@", 1)[-1]
            tag = sha_to_tag.get(sha)
            if tag:
                out_lines.append(f"{m.group(1)}{m.group(2)} # {tag}{nl}")
                continue
        m = USES_BARE.match(body)
        if m:
            sha = m.group("sha")
            tag = sha_to_tag.get(sha)
            if tag and "#" not in (m.group("rest") or ""):
                out_lines.append(f"{m.group(1)}{m.group('repo')} # {tag}{nl}")
                continue
        out_lines.append(line if line.endswith("\n") or line == body else body + nl)
    return _quote_mise_versions("".join(out_lines))


def _quote_mise_versions(text: str) -> str:
    """Quote unquoted dotted `version:` values, leaving block scalar content untouched."""
    blocks = _Blocks()
    out_lines = []
    for line, body, nl in _split_lines(text):
        if blocks.content(body):
            out_lines.append(line)
            continue
        m = MISE_VERSION.match(body)
        if m:
            out_lines.append(f'{m.group(1)}"{m.group(2)}"{m.group(3)}{nl}')
            continue
        out_lines.append(line)
    return "".join(out_lines)


def repo_path(arg: str) -> Path:
    """Resolve a command-line path and refuse anything outside the repository."""
    path = (REPO_ROOT / arg).resolve()
    if not path.is_relative_to(REPO_ROOT):
        raise SystemExit(f"refusing path outside the repository: {arg}")
    return path


def main(argv: list[str]) -> int:
    if len(argv) != 3:
        print("usage: annotate-action-pins.py <pins.json> <workflow.yml>", file=sys.stderr)
        return 2
    pins = json.loads(repo_path(argv[1]).read_text())
    target = repo_path(argv[2])
    target.write_text(annotate(target.read_text(), pins))
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
