---
description: Review a Dream project against Dream rules
agent: dream-inspector
subtask: true
---

Review the current Dream project against the knowledge graph, Dream operating guide, and module READMEs.

Read:
- `.opencode/guidance/opencode-agent-map.md`
- `.opencode/guidance/dream-agent-operating-guide.md`
- `.opencode/knowledge-graph/README.md`
- relevant `.opencode/knowledge-graph/best-practices/*.md`
- `specs/decisions.yaml`
- the `README.md` of each module involved

Focus on:
- architectural violations (Clean Architecture, SOLID)
- regressions
- module README drift
- missing verification coverage
- clean-code violations: hardcoded values, dead code, unsafe production patterns, locale gaps, import hygiene
- field-level README integrity: every entity field, action, screen state, time-sensitive behavior, and test listed in a module's README must map to code, and the README must list everything the module holds and uses (`verify-feature.sh` R1/R2 check structure and dependencies)
- generated-feature DI must use Koin compiler plugin DSL registrations, not annotation-based DI such as `@KoinViewModel`, `@Module`, or `@ComponentScan`

Report concrete findings with file references before any summary.
