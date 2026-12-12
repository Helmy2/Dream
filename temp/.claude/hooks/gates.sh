#!/usr/bin/env bash
# implementer's Stop hook: ktlint, detekt and :archtest:fastArchTest. Exit 2 feeds the failure back.

set -uo pipefail
root="${CLAUDE_PROJECT_DIR:-$PWD}"
[ -x "$root/gradlew" ] || exit 0
cd "$root" || exit 0

# A turn that changed no Kotlin pays for no Gradle run. `git status`, so a new untracked file counts.
git status --porcelain -- '*.kt' '*.kts' 2>/dev/null | grep -q . || exit 0

# Capped so an unfixable failure (a broken toolchain) cannot loop forever.
counter="$(git rev-parse --git-common-dir 2>/dev/null)/gate-blocks"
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
