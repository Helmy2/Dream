#!/usr/bin/env bash
# Usage: .claude/hooks/record-review.sh checker ui-reviewer
# Run after the reviews pass. Keyed by HEAD, so a later commit needs its own review.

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
dir="$(git rev-parse --git-common-dir)/review-records"
mkdir -p "$dir"
printf '%s\n' "$@" >> "$dir/$head"
sort -u -o "$dir/$head" "$dir/$head"
echo "recorded for ${head:0:8}: $(paste -sd' ' "$dir/$head")"
