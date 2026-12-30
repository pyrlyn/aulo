#!/usr/bin/env python3
# Regression test for ShellCheck SC2337 in generated workflow scripts.
import os
import re
import subprocess
import tempfile
from pathlib import Path

root = Path(__file__).resolve().parent.parent
bash = os.environ.get("BASH_BIN", "bash")

def lines(workflow):
    return [l.strip() for l in (root / ".github/workflows" / workflow).read_text().splitlines()]

def find(workflow, marker):
    found = []
    for l in lines(workflow):
        if marker in l and "grep " in l:
            if l not in found:
                found.append(l)
    assert found, f"{workflow}: no check containing {marker}"
    return found

commit_lines = [l for l in lines("pipeline.yml") if l.startswith("pattern=")]
assert len(commit_lines) == 1
pattern_line = commit_lines[0]

big = "\n".join(f"extra line {i}" for i in range(20000))
cases = [
    ("ci.yml", '"^$exe "', "aulo 1.0.0\n" + big, True),
    ("ci.yml", '"^$exe "', "other 1.0.0\n" + big, False),
    ("ci.yml", "'^policy.approval_timeout_secs", "policy.approval_timeout_secs = 60  # built-in defaults\n" + big, True),
    ("ci.yml", "'^policy.approval_timeout_secs", big, False),
    ("pipeline.yml", '"$pattern"', "fix(ci): avoid broken pipes", True),
    ("pipeline.yml", '"$pattern"', "invalid subject", False),
]

for workflow in (root / ".github/workflows").glob("*.y*ml"):
    for n, l in enumerate(workflow.read_text().splitlines(), 1):
        assert not re.search(r"\|\s*grep\s+-[A-Za-z]*[qmL]", l), f"{workflow}:{n}: {l}"

with tempfile.TemporaryDirectory() as tmp:
    for workflow, marker, value, success in cases:
        for command in find(workflow, marker):
            if command.startswith("if ! "):
                assert command.endswith("; then")
                command = command + "\nexit 1\nfi"
            script = Path(tmp) / "check.sh"
            script.write_text(
                "#!/usr/bin/env bash\nset -euo pipefail\n"
                'exe=aulo\nout=$(cat "$TEST_FILE")\nsubject=$(cat "$TEST_FILE")\n'
                + pattern_line + "\n" + command + "\n" + ': "$exe" "$out" "$subject" "$pattern"\n'
            )
            data = Path(tmp) / "value.txt"
            data.write_text(value + "\n")
            env = dict(os.environ, TEST_FILE=str(data))
            result = subprocess.run([bash, str(script)], env=env, capture_output=True, text=True)
            assert (result.returncode == 0) == success, (command, result.stderr)
            subprocess.run(["shellcheck", str(script)], check=True)

print("workflow grep checks passed")
