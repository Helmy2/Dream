---
description: Display Dream tool overview, available commands, agents, and implemented features
agent: dream-general
---

Display a concise overview of Dream for the user. Read the sources below and present them as terminal-friendly tables.

1. **Overview**: the project description from the first 25 lines of `ONBOARDING.md` (one paragraph).
2. **Commands**: every `.opencode/commands/*.md`, with its `description:` and `agent:` frontmatter.
3. **Agents**: every `.opencode/agents/*.md`, with its `description:` frontmatter.
4. **Features**: every `include(":feature:...")` in `settings.gradle.kts`, grouped by feature name, with the first line under the title of its domain module's `README.md`. If there are none, say "No features yet: the starter shows the placeholder home screen."

Read-only: do not change any file.
