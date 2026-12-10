#!/usr/bin/env python3
"""Cases for the hooks in this folder. Run from the project root: `python3 .claude/hooks/hook_cases.py`.

Builds a throwaway git repository (main plus a feature branch that touches Kotlin UI code) so the review gate
has something to judge, and feeds each hook the JSON Claude Code sends. Exit code = number of failing cases.
"""
import json
import os
import subprocess
import sys
import tempfile

HOOKS = os.path.dirname(os.path.abspath(__file__))


def run(hook, payload, cwd, *args):
    env = dict(os.environ, CLAUDE_PROJECT_DIR=cwd)
    return subprocess.run([sys.executable, os.path.join(HOOKS, hook), *args], input=json.dumps(payload),
                          text=True, capture_output=True, cwd=cwd, env=env).returncode


def bash(command):
    return {"tool_name": "Bash", "tool_input": {"command": command}}


def edit(path):
    return {"tool_name": "Edit", "tool_input": {"file_path": path}}


def git(cwd, *args):
    subprocess.run(["git", *args], cwd=cwd, check=True, capture_output=True)


repo = tempfile.mkdtemp(prefix="dream-hooks-")
git(repo, "init", "-q", "-b", "main")
git(repo, "config", "user.email", "t@example.com")
git(repo, "config", "user.name", "t")
open(os.path.join(repo, "README.md"), "w").write("x\n")
git(repo, "add", ".")
git(repo, "commit", "-qm", "init")
git(repo, "switch", "-qc", "dream/feature/notes")
os.makedirs(os.path.join(repo, "feature/notes-impl/src"))
open(os.path.join(repo, "feature/notes-impl/src/NotesScreen.kt"), "w").write("fun a() = 1\n")
git(repo, "add", ".")
git(repo, "commit", "-qm", "notes: slice 1")
git(repo, "switch", "-q", "main")
record = os.path.join(HOOKS, "record-review.sh")

cases = [
    # guard.py, implementer
    ("guard.py", edit(f"{repo}/feature/notes-impl/src/X.kt"), 0, ["implementer"]),
    ("guard.py", edit(f"{repo}/.claude/agents/dream-general.md"), 2, ["implementer"]),
    ("guard.py", edit(f"{repo}/specs/decisions.yaml"), 2, ["implementer"]),
    ("guard.py", edit(f"{repo}/archtest/src/test/kotlin/x/Exceptions.kt"), 2, ["implementer"]),
    ("guard.py", bash("./gradlew :feature:notes-impl:testAndroidHostTest"), 0, ["implementer"]),
    ("guard.py", bash("./gradlew ktlintFormat"), 0, ["implementer"]),
    ("guard.py", bash("git status && git diff --stat"), 0, ["implementer"]),
    ("guard.py", bash("git branch --show-current"), 0, ["implementer"]),
    ("guard.py", bash("git stash"), 2, ["implementer"]),
    ("guard.py", bash("env A=1 git switch main"), 2, ["implementer"]),
    ("guard.py", bash('bash -c "git commit -m x"'), 2, ["implementer"]),
    ("guard.py", bash("git commit -m \"$(cat <<'EOF'\nmentions git stash\nEOF\n)\""), 2, ["implementer"]),
    ("guard.py", bash("echo 'git stash' > notes.txt"), 0, ["implementer"]),
    ("guard.py", bash("rm -rf feature/notes-impl"), 2, ["implementer"]),
    ("guard.py", bash("rm feature/notes-impl/src/Old.kt"), 0, ["implementer"]),
    ("guard.py", bash("echo x > .claude/settings.json"), 2, ["implementer"]),
    # guard.py, checker
    ("guard.py", bash("adb exec-out screencap -p > build/screens/content-android.png"), 0, ["checker"]),
    ("guard.py", bash("./gradlew assemble > build/gate.log 2>&1"), 0, ["checker"]),
    ("guard.py", bash("./gradlew ktlintFormat"), 2, ["checker"]),
    ("guard.py", bash("sed -i '' s/a/b/ feature/notes-impl/src/X.kt"), 2, ["checker"]),
    ("guard.py", bash("echo x > feature/notes-impl/src/X.kt"), 2, ["checker"]),
    ("guard.py", bash("adb logcat -b crash -d | grep FATAL"), 0, ["checker"]),
    # review-gate.py: unreviewed branch
    ("review-gate.py", bash("git merge --squash dream/feature/notes"), 2, []),
    ("review-gate.py", bash("git commit -m 'feat: notes'"), 2, []),
    ("review-gate.py", bash("git commit -m 'mentions git merge --squash'"), 2, []),
    ("review-gate.py", bash("git switch -c dream/fix/typo && git commit -m 'fix: typo'"), 0, []),
    ("review-gate.py", bash("git log --oneline -3"), 0, []),
    ("review-gate.py", bash("git merge --abort"), 0, []),
]


def record_reviews(*agents):
    git(repo, "switch", "-q", "dream/feature/notes")
    subprocess.run([record, *agents], cwd=repo, env=dict(os.environ, CLAUDE_PROJECT_DIR=repo), check=True,
                   capture_output=True)
    git(repo, "switch", "-q", "main")


later = [
    # after a partial record: still blocked; after the full one: through
    (lambda: record_reviews("dream-checker"), ("review-gate.py", bash("git merge --squash dream/feature/notes"), 2, [])),
    (lambda: record_reviews("dream-ui-reviewer"), ("review-gate.py", bash("git merge --squash dream/feature/notes"), 0, [])),
]

bad = 0
for hook, payload, want, args in cases + [None] * 0:
    got = run(hook, payload, repo, *args)
    bad += got != want
    label = payload["tool_input"].get("command") or payload["tool_input"].get("file_path", "").replace(repo, "")
    print(("ok  " if got == want else "BAD ") + f"{got} {hook} {' '.join(args)} {label!r}"[:110])
for setup, (hook, payload, want, args) in later:
    setup()
    got = run(hook, payload, repo, *args)
    bad += got != want
    print(("ok  " if got == want else "BAD ") + f"{got} {hook} after record: {payload['tool_input']['command']!r}")
which = subprocess.run([sys.executable, os.path.join(HOOKS, "review-gate.py"), "--which", "dream/feature/notes"],
                       cwd=repo, text=True, capture_output=True).stdout.strip()
ok = which == "dream-checker dream-ui-reviewer"
bad += not ok
print(("ok  " if ok else "BAD ") + f"--which: {which!r}")
sys.exit(bad)
