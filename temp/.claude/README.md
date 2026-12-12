# Claude Code setup for this Dream project

What this folder gives every session, and when each piece applies. The flow itself (agents, slices, Gate, git) is in `guidance/agent-operating-guide.md`; the architecture rules are in `best-practices/README.md`. This page is only about the tooling.

## What loads, and when

| Piece | Where | When it applies |
|---|---|---|
| Project instructions | `CLAUDE.md` imports `AGENTS.md` and the operating guide | Every session and subagent, automatically |
| Main session as `general` | `settings.json` → `agent` | Every session started in this folder |
| Layer rules | `rules/domain.md`, `data.md`, `compose-impl.md`, `ios.md`, `build-wiring.md` (`paths:` in each) | When Claude reads or edits a matching file, in the main session and in subagents |
| Agents | `agents/` (see below) | When `general` delegates; `general`, `general-purpose` and `claude` cannot be started as subagents (`permissions.deny`) |
| Commands | `commands/create`, `feature`, `fix`, `check` | Only when you type them (`disable-model-invocation`) |
| Fast gates | `implementer` frontmatter → `Stop` → `hooks/gates.sh` | When the implementer finishes with `.kt`/`.kts` changes: ktlint, detekt, `:archtest:fastArchTest`; a failure is sent back to it (at most 3 times) |
| Subagent guard | `implementer` and `checker` frontmatter → `PreToolUse` → `hooks/guard.py` | Every edit and shell command of those agents: no edits to `.claude/` or archtest exceptions, no git command that changes the branch; the checker writes only under `build/` |
| Review gate | `settings.json` → `PreToolUse` on Bash → `hooks/review-gate.py` | Any `git merge` into main (needs the reviewers the diff calls for, recorded for the branch's tip with `hooks/record-review.sh`) and any commit on main that does not complete a merge |
| Allowed commands | `settings.json` → `permissions.allow` | Gradle, Xcode, simulator, adb, Maestro, the flow's git branch and commit commands, `record-review.sh`: no prompt |
| Secrets | `settings.json` → `permissions.deny` | Claude's file tools never read `.env*`, keystores (`*.jks`, `*.keystore`, `*.p12`) or `keystore.properties`. A script that opens a file itself is not stopped by this |
| Attribution | `settings.json` → `attribution`, `includeCoAuthoredBy` | Commits and PRs Claude Code writes carry no AI trailer or "Generated with" line |

## Agents

| Agent | Does | Edits |
|---|---|---|
| `general` | Main session: plans, delegates, commits, merges | archtest exceptions (with your yes) |
| `research` | Codebase discovery and external docs | no |
| `implementer` | All code, tests and module READMEs | yes (guarded) |
| `checker` | The Gate, and the code review in review mode | no (guarded) |
| `ui-reviewer` | Accessibility, localization and RTL, recomposition, window sizes | no (Read, Glob, Grep only) |
| `security-reviewer` | Secrets, logging, network, storage, entry points, dependencies | no (Read, Glob, Grep only) |

`python3 .claude/hooks/review-gate.py --which` prints the reviewers the current branch needs: `checker` for any code, plus the UI and security reviewers when the diff touches their files. That script is the one source of that list.

## Checks outside Claude

The Gate's checks are ordinary Gradle tasks, so you can run them yourself: `./gradlew :archtest:test` (Structure Checks), `ktlintCheck detekt`, `testAndroidHostTest koverVerify` (tests and the coverage floor), `:androidApp:lintDebug`. The full list is in `guidance/gradle-build.md`.

## Changing this setup

- **A rule for some files:** `rules/<name>.md` with a `paths:` list; keep it a summary that names the best-practice file and the archtest IDs behind it.
- **An agent:** `agents/<name>.md` with `name`, `description` and the narrowest `tools` list. A reviewer that the review gate should require goes in `REVIEWERS` and the path patterns in `hooks/review-gate.py`.
- **A hook:** a script in `hooks/` wired in `settings.json` or an agent's frontmatter. Exit 2 to block with a message that names the fix; exit 0 on anything that is not a rule failure, because a hook that blocks on its own confusion gets disabled. Add its cases to `hooks/hook_cases.py` and run `python3 .claude/hooks/hook_cases.py`.
- **A Structure Check:** a test in `archtest/` and its row in `guidance/new-feature-checklist.md`.
- Claude Code asks before every edit under `.claude/`. New rules, agents and hooks load when a session starts: start a new session after changing them.
