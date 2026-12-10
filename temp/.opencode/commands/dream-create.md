---
description: Create a Dream MVP project
agent: dream-general
---

Use Dream's feature flow to build an MVP from the user's product request in this project.

Treat `$ARGUMENTS` as the product request. Do not ask the user for spec files; derive everything from the request.

Read:
- `.opencode/knowledge-graph/PRODUCT.md`
- `.opencode/guidance/new-feature-checklist.md` (including "First Feature")
- `AGENTS.md`
- relevant `.opencode/knowledge-graph/best-practices/*.md`

Then:

1. **Set up** what `/dream-init` would: git repository, Android SDK in `local.properties`, JDK 17+, Xcode and `xcrun simctl`, Gradle wrapper, and `specs/decisions.yaml`. Skip what is already in place; report any blocker precisely.
2. **Plan in the chat**: split the product request into features, in build order, and show each feature's slices with acceptance lines (see "Feature Flow" in `.opencode/agents/dream-general.md`). Ask **questions? edits? confirm? deny?** No code until confirmed.
3. **Build** each feature in order with the Feature Flow: its own branch `dream/feature/<feature-name>`, module READMEs before code, slice loop with the Gate per slice, `dream-inspector` at the end, and the user's confirmation before each merge to main. The first feature replaces the placeholder home screen.
4. Record the app's architecture decisions in `specs/decisions.yaml`.

Never commit to main, and never commit a slice that is not green.
