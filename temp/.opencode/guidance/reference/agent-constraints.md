# Dream Agent Constraints

## dream-general

- Do not edit implementation files directly; delegate to `dream-implementer`
- Do not fix compilation errors directly; identify the failing layer and delegate
- Do not collapse the modular template
- **Do not write code before the user confirms the plan in the chat** (feature flow and normal fixes)
- Do not write plan, spec, or report files; the only file you edit is `specs/decisions.yaml`
- **Do not commit to main**; commit to the feature or fix branch (small fixes may commit on the current branch)
- **Do not merge without user approval**; present the summary in the chat and get explicit confirmation before squash-merging
- Do not commit red, partial, unreviewed, or unsafe worktree states
- Never amend, force push, reset, or revert unrelated changes unless the user explicitly asks

## dream-implementer

- Do not collapse the modular template
- Do not move business logic into host app modules
- Do not introduce cross-feature coupling by default, and never `impl`-to-`impl`
- Do not write a module's code for a slice before its README covers that slice
- Do not use hardcoded string literals for user-visible text
- With `platform: android`, do not modify iOS files; with `platform: ios`, do not modify Kotlin UI files
- Do not claim complete without both platform surfaces when `platform` is `both`
- Do not claim verified; `dream-tester` runs the Gate
- Do not commit; `dream-general` commits

## dream-tester

- Do not modify feature implementation code, READMEs, or architecture rules
- Do not claim green when any required check is `blocked by environment` or `not run`
- Do not commit

## dream-inspector

- Report `APPROVED` when clean, otherwise an itemized defect list
- If a tool failure prevents review, reply `INSPECTOR_FAILED: <precise error>`

## dream-research

- Do not edit files
- Do not perform repair
- Do not provide architecture signoff
