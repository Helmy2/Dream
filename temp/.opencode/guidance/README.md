# Dream Guidance

This folder contains the operational guidance layer for Dream agents.

The knowledge graph stores reusable architectural rules.
The template stores runnable starting code.
This folder tells OpenCode agents how to use both consistently.

## Files

- `opencode-agent-map.md`: stage-to-agent ownership map for Dream
- `dream-agent-operating-guide.md`: default workflow and non-negotiable operating rules
- `new-feature-checklist.md`: Structure Checks (the agent-run gate) and the feature checklist
- `reference/`: agent constraints, non-negotiable rules, skip conditions, verification commands and known failure patterns, Gradle build reference
- `templates/`: module README and Maestro smoke checklist templates

## Intended Use

OpenCode agents working on Dream should read these files in order:

1. `opencode-agent-map.md`
2. `dream-agent-operating-guide.md`

Then the command's own file and `new-feature-checklist.md`.
