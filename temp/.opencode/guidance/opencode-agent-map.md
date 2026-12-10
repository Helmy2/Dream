# Dream OpenCode Agent Map

## Purpose

Defines which agent owns each part of a Dream development flow.

## Agents

| Agent | Mode | Edits | Owns |
|---|---|---|---|
| `dream-general` | primary | specs/decisions.yaml only | Picks the flow, plans in the chat, delegates, runs the slice loop, commits, reports |
| `dream-research` | subagent | no | Codebase discovery and context packs (quick / deep), external docs and error research (external) |
| `dream-implementer` | subagent | yes | All code: domain, data, api, wiring, Compose (`-impl`), SwiftUI (`iosApp`), tests, and module READMEs. Optional `platform: android \| ios \| both` |
| `dream-tester` | subagent | no | The Gate: Structure Checks, Gradle builds and tests, `xcodebuild test`, install and launch, logs, screenshots |
| `dream-inspector` | subagent | no | Final review: architecture, README parity, tests, anti-patterns |

## Handoff Rules

- Discovery and external research → `dream-research` (`dream-general` does not search broadly itself)
- Any code change, in any layer → `dream-implementer`. For one-platform UI work pass `platform`; Compose and SwiftUI may run as two parallel calls once the shared layers exist
- Verification, screenshots, device logs → `dream-tester`
- Review of a feature, or of a fix that changed more than 2 files or a shared module → `dream-inspector`
- Inspector defects → `dream-implementer`, max 2 rounds, then escalate to the user

The plan is `dream-general`'s own: it is presented and confirmed in the conversation, never delegated and never written to a file.

## Flows

| Flow | Entry | Steps |
|---|---|---|
| Feature | `/dream-feature`, `/dream-create` | plan in chat → confirm → branch → per slice: READMEs, implement, Gate, commit → inspector → merge on approval |
| Fix | `/dream-fix` | size it → (normal: plan in chat, confirm, branch) → diagnose → implement → targeted checks (+ Gate for normal) → commit → merge on approval |
| Verify | `/dream-verify` | Gate for every feature → repair on a branch → report in chat |
| End to end | `/dream-e2e` | Maestro flows per feature and platform |
| Review | `/dream-review` | `dream-inspector` over the project |

## Model Assignments

By default no agent pins a model: every agent uses the model selected in the current OpenCode session, and subagents inherit the model of the agent that called them. `/dream-init` lets the user keep that default or pick a model per agent; custom choices are written to `opencode.json` under the `agent` key.

Agents that read screenshots (`dream-general`, `dream-tester`, `dream-inspector`, and `dream-implementer` for UI work) need a model with image input. If the active model has none, rely on the `maestro hierarchy` element tree and crash logs, and report visual checks as `not run`.

Pin a model for one agent in `opencode.json`:

```json
{
  "agent": {
    "dream-general": {
      "model": "opencode-go/deepseek-v4-pro"
    }
  }
}
```

Run `opencode models` to see all available models.
