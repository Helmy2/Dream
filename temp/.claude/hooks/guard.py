#!/usr/bin/env python3
"""PreToolUse guard for Dream's subagents: `guard.py implementer` or `guard.py checker`.

A blocklist, wired in each agent's frontmatter. The subagents share the user's checkout and branch, so a stray
`git stash`, `git switch` or `rm -rf` takes the slice with it, and an edit to `.claude/` or `specs/decisions.yaml`
changes the rules the work is judged by. Exit 2 blocks the call and shows the reason to the agent; anything
the guard cannot read exits 0, because a guard that blocks on its own confusion gets disabled.
"""
import json
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import shell  # noqa: E402

# Only dream-general changes branches, commits and merges; it runs them in the main session.
GIT_STATE = {"commit", "stash", "reset", "checkout", "switch", "branch", "merge", "push", "rebase", "clean",
             "restore", "cherry-pick", "revert", "tag", "am", "apply", "pull", "worktree", "update-ref"}
# The files that define the rules or record decisions with the user.
PROTECTED = [
    (r"^\.claude/", ".claude/ holds the agents, rules and hooks; dream-general changes them with the user"),
    (r"^specs/decisions\.yaml$", "dream-general records decisions with the user"),
    (r"^\.git/", "git internals"),
    (r"^archtest/.*/Exceptions\.kt$", "a Structure Check exception needs the user's yes; dream-general records it"),
]
# The checker reports; it never changes the tree. Writing outside build/ is the line.
CHECKER_WRITERS = {"ktlintFormat", "spotlessApply"}


def block(reason):
    print(f"Blocked by .claude/hooks/guard.py ({AGENT}): {reason}", file=sys.stderr)
    sys.exit(2)


def relative(path):
    root = os.path.realpath(os.environ.get("CLAUDE_PROJECT_DIR") or os.getcwd())
    full = os.path.realpath(path if os.path.isabs(path) else os.path.join(root, path))
    return os.path.relpath(full, root) if full.startswith(root + os.sep) else None


def check_path(path, verb):
    rel = relative(path)
    if rel is None:
        if AGENT == "implementer" and not path.startswith(("/tmp/", "/private/tmp/", "/dev/")):
            block(f"{verb} outside the project: {path}")
        return
    for pattern, why in PROTECTED:
        if re.search(pattern, rel):
            block(f"{verb} {rel}: {why}. Report what should change instead.")
    if AGENT == "checker" and verb != "read" and not rel.startswith("build/") and "/build/" not in rel:
        block(f"dream-checker writes only under build/ (screenshots, logs): {rel}")


def check_bash(command):
    try:
        cmds = list(shell.commands(command))
    except shell.Unparsable:
        if re.search(r"\bgit\b.*\b(" + "|".join(GIT_STATE) + r")\b|\brm\s+-", command):
            block("cannot parse this command and it may change git state or delete files; simplify it")
        return
    for words in cmds:
        program = os.path.basename(words[0])
        sub, args = shell.git_subcommand(words)
        if sub in GIT_STATE:
            if sub == "branch" and not any(a in ("-d", "-D", "-m", "-M", "-c", "-C", "--delete", "--move", "-f", "--force")
                                           for a in args) and not [a for a in args if not a.startswith("-")]:
                continue  # `git branch`, `git branch --show-current`: read-only
            if sub in ("stash",) and args[:1] == ["list"]:
                continue
            block(f"`git {sub}` changes the branch or history; only dream-general runs it. Report back instead.")
        if program == "rm" and any(re.match(r"^-\w*[rRf]", a) or a in ("--recursive", "--force") for a in words[1:]):
            block("`rm -r`/`rm -f`: delete files one by one with Edit/Write, or report what should go")
        if AGENT == "checker":
            if any(w.lstrip(":").split(":")[-1] in CHECKER_WRITERS for w in words if program in ("gradlew", "./gradlew")):
                block("dream-checker does not reformat code; report the ktlintCheck failure")
            if program in ("sed", "perl") and any(a.startswith("-i") for a in words[1:]):
                block("dream-checker does not edit files")
            if program in ("mv", "cp", "tee", "touch", "patch", "truncate"):
                for target in words[1:]:
                    if not target.startswith("-"):
                        check_path(target, "write")
    for target in shell.redirect_targets(command):
        if target not in ("/dev/null", "/dev/stderr", "/dev/stdout"):
            check_path(target, "write")


AGENT = sys.argv[1] if len(sys.argv) > 1 else "implementer"
try:
    call = json.load(sys.stdin)
except ValueError:
    sys.exit(0)
tool = call.get("tool_name", "")
args = call.get("tool_input") or {}
if tool in ("Edit", "Write", "MultiEdit", "NotebookEdit"):
    check_path(args.get("file_path") or args.get("notebook_path") or "", "edit")
elif tool == "Bash":
    check_bash(args.get("command", ""))
sys.exit(0)
