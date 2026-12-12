#!/usr/bin/env python3
"""Blocks `git merge` into main until the reviewers the branch diff needs are recorded for its tip
(record-review.sh), and any commit on main that does not complete a squash merge or start the repository.
No hook can start an agent, so this enforces the record. `--which [ref]` and `--all` print reviewer names.
"""
import json
import os
import re
import subprocess
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import shell  # noqa: E402

REVIEWERS = ["checker", "ui-reviewer", "security-reviewer"]
CODE = re.compile(r"\.(kt|kts|swift)$")
UI = re.compile(r"^feature/[^/]+-impl/|^shared/(designsystem|core-strings|core-presentation|navigation|umbrella-ui)/"
                r"|^iosApp/src/.*(Views?/|View\.swift$|\.xcstrings$)|^androidApp/src/main/res/")
SECURITY = re.compile(r"AndroidManifest\.xml$|Info\.plist$|\.entitlements$|build\.gradle\.kts$|libs\.versions\.toml$"
                      r"|^shared/core-data/|^feature/[^/]+-data/.*(remote|network|api|http|storage|datastore|session"
                      r"|auth|token|secure|crypto)|/Bridge/|proguard|network_security_config|gradle\.properties$")


def git(*args):
    out = subprocess.run(("git",) + args, capture_output=True, text=True, errors="surrogateescape")
    return out.stdout.strip() if out.returncode == 0 else None


def needed(ref):
    base = git("merge-base", "main", ref)
    if not base:
        return [], []
    files = [f for f in (git("diff", "--name-only", "--no-renames", "-z", base, ref) or "").split("\0") if f]
    required = []
    if any(CODE.search(f) for f in files):
        required.append("checker")
    if any(UI.search(f) for f in files):
        required.append("ui-reviewer")
    if any(SECURITY.search(f) for f in files):
        required.append("security-reviewer")
    return required, files


def recorded(sha):
    common = git("rev-parse", "--git-common-dir") or ".git"
    path = os.path.join(common, "review-records", sha)
    return {line.strip() for line in open(path)} if os.path.exists(path) else set()


def block(message):
    print(message, file=sys.stderr)
    sys.exit(2)


def gate_merge(args):
    refs = [a for a in args if not a.startswith("-") and a not in ("-m",)]
    if "--abort" in args or "--continue" in args or "--quit" in args or not refs:
        return
    ref = refs[-1]
    tip = git("rev-parse", "--verify", "--quiet", ref + "^{commit}")
    if not tip:
        return
    required, _ = needed(ref)
    missing = [r for r in required if r not in recorded(tip)]
    if missing:
        block(
            f"Review gate: {ref} ({tip[:8]}) is not reviewed for merging into main.\n"
            f"Run these reviewers on `git diff main...{ref}` (in parallel, each given the diff, not your conclusions), "
            f"fix their critical and warning defects through implementer, commit, and re-run them:\n  "
            + "\n  ".join(missing)
            + f"\nThen, on {ref}: .claude/hooks/record-review.sh {' '.join(missing)}\n"
            "A fix committed after a review is a new tip and is reviewed again."
        )


def gate_commit():
    if git("rev-parse", "--verify", "--quiet", "HEAD") is None:
        return  # first commit of a new repository (/feature scaffold)
    common = git("rev-parse", "--git-dir") or ".git"
    if os.path.exists(os.path.join(common, "SQUASH_MSG")) or os.path.exists(os.path.join(common, "MERGE_HEAD")):
        return  # completes a merge the merge gate already let through
    block("Review gate: never commit on main. Create the branch first (feature/<name>, fix/<desc>), "
          "commit there, and merge after review.")


def main():
    mode = sys.argv[1] if len(sys.argv) > 1 else ""
    if mode == "--all":
        print("\n".join(REVIEWERS))
        return
    if mode == "--which":
        print(" ".join(needed(sys.argv[2] if len(sys.argv) > 2 else "HEAD")[0]))
        return
    try:
        command = (json.load(sys.stdin).get("tool_input") or {}).get("command", "")
    except (ValueError, AttributeError):
        return
    if not re.search(r"\b(merge|commit)\b", command):
        return
    try:
        cmds = list(shell.commands(command))
    except shell.Unparsable:
        return
    for words in cmds:
        sub, args = shell.git_subcommand(words)
        if sub not in ("merge", "commit"):
            continue
        # The branch the command runs on: a `git switch main` earlier in the same command counts.
        branch = git("branch", "--show-current")
        for earlier in cmds[:cmds.index(words)]:
            moved, moved_args = shell.git_subcommand(earlier)
            if moved in ("switch", "checkout"):
                targets = [a for a in moved_args if not a.startswith("-")]
                creates = any(a in ("-c", "-C", "-b", "-B", "--create") for a in moved_args)
                branch = "(new branch)" if creates else (targets[0] if targets else branch)
        if branch != "main":
            continue
        if sub == "merge":
            gate_merge(args)
        else:
            gate_commit()


main()
