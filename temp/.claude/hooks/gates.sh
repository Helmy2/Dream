#!/usr/bin/env bash
#
# dream-implementer's Stop hook (wired in its frontmatter, so it runs when that subagent finishes): the fast
# gates, while the change is still in the agent's context. ktlint, detekt and the Structure Checks that hold
# mid-feature (`:archtest:fastArchTest`: module graph, layer purity, READMEs). Builds, tests and the
# completeness checks stay with dream-checker's Gate.
#
# Exit 2 blocks the stop and feeds the output back; anything that is not a gate failure exits 0.

set -uo pipefail
root="${CLAUDE_PROJECT_DIR:-$PWD}"
[ -x "$root/gradlew" ] || exit 0
cd "$root" || exit 0

# A turn that changed no Kotlin pays for no Gradle run. `git status`, so a new untracked file counts.
git status --porcelain -- '*.kt' '*.kts' 2>/dev/null | grep -q . || exit 0

# After three blocked stops in a row, let the agent hand back: it must report the failure, and dream-general
# decides. Without a cap an unfixable failure (a broken toolchain) would loop forever.
counter="$(git rev-parse --git-common-dir 2>/dev/null)/dream-gates-blocked"
if out=$(./gradlew --console=plain --continue ktlintCheck detekt :archtest:fastArchTest 2>&1); then
  rm -f "$counter"
  exit 0
fi
# Gradle chatter that says nothing about the failure.
NOISE='^\s*at |^$|^> Task [^ ]+( (UP-TO-DATE|SKIPPED|NO-SOURCE|FROM-CACHE))?$|^\* (Try|Get more)|^> (Run with|Get more)|kotlin-logging|BUILD FAILED|^FAILURE|What went wrong|^\[Incubating\]|^[=-]+$|^[0-9]+: Task failed|actionable task|[Cc]onfiguration cache|Deprecated Gradle|--warning-mode|docs\.gradle\.org|^You can use|^For more on'
blocked=$(( $(cat "$counter" 2>/dev/null || echo 0) + 1 ))
echo "$blocked" > "$counter"
if [ "$blocked" -gt 3 ]; then
  rm -f "$counter"
  echo "Fast gates still FAILED after 3 attempts; hand back and report this failure as FAILED." >&2
  exit 0
fi

{
  echo "Fast gates FAILED (ktlintCheck, detekt, :archtest:fastArchTest). Fix these before handing back:"
  echo "  ktlint → ./gradlew ktlintFormat; detekt → fix by hand (rule name and file:line below);"
  echo "  archtest → the line starts with the Structure Check ID (.claude/guidance/new-feature-checklist.md)."
  echo
  printf '%s\n' "$out" | grep -vE "$NOISE" | tail -n 40
} >&2
exit 2
