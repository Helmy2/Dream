#!/usr/bin/env bash
#
# Records that review agents ran on the current branch as it stands at HEAD, for review-gate.py:
#
#   .claude/hooks/record-review.sh dream-checker dream-ui-reviewer
#
# Run it only after the reviewers reported and their critical and warning defects are fixed and committed.
# The record lives in the git directory (never committed) under the HEAD commit, so the next commit needs its
# own review.

set -euo pipefail
cd "${CLAUDE_PROJECT_DIR:-$(git rev-parse --show-toplevel)}"

known=$(python3 "$(dirname "$0")/review-gate.py" --all | paste -sd' ' -)
[ "$#" -gt 0 ] || { echo "usage: $0 <reviewer>... (one of: $known)" >&2; exit 1; }
for agent in "$@"; do
  case " $known " in
    *" $agent "*) ;;
    *) echo "unknown reviewer: $agent (one of: $known)" >&2; exit 1 ;;
  esac
done

[ "$(git branch --show-current)" != "main" ] || { echo "record on the reviewed branch, not on main" >&2; exit 1; }
if [ -n "$(git status --porcelain --untracked-files=no)" ]; then
  echo "commit the reviewed fixes first: a record names HEAD, and uncommitted changes are not in it" >&2
  exit 1
fi

head=$(git rev-parse HEAD)
dir="$(git rev-parse --git-common-dir)/dream-reviews"
mkdir -p "$dir"
printf '%s\n' "$@" >> "$dir/$head"
sort -u -o "$dir/$head" "$dir/$head"
echo "recorded for ${head:0:8}: $(paste -sd' ' "$dir/$head")"
