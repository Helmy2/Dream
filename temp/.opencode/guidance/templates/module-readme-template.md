# Module README Template

Every Gradle module (and `iosApp`) has a `README.md` at its root that says what is in it and what it uses. For a feature module it is written or updated at the start of each slice, before code, and code must then match it. It replaces the old contract files: no other spec says what a module holds.

The Structure Checks in `.opencode/guidance/new-feature-checklist.md` check (R1) that the README exists with `## Contents` and `## Uses`, and (R2) that it names every `projects.*` dependency of the module by Gradle path (`:shared:core-domain`). R3 and the `dream-checker` review check that Contents matches the code.

Keep it short: lists, not prose. Name things exactly as they are named in code.

```markdown
# :feature:<name>-<layer>

<One sentence: what this module is for.>

## Contents

<List what the module holds. Per layer:>
- domain: each entity with its fields and types (time fields named by meaning and unit, e.g. `createdAtMillis`), repository interfaces, use cases and the actions they implement, time-sensitive behavior and which `TimeProvider` method it uses
- data: storage choice (Room / DataStore / network), entities and DAOs or endpoints, mappers, the Koin `*Module()` function
- api: `NavKey` route types and any public types callers need
- impl: each screen with its states (Loading, Empty, Content, Error) and what the user sees in each, ViewModels with their actions and events, the Koin `*UiModule`
- tests: the behaviors under test (one line each)

## Uses

- `:shared:core-domain` — <what for>
- <every other project dependency, by Gradle path>
- Libraries: <catalog libraries that matter, e.g. Room, Ktor, Koin>

## Changes

<Feature modules only: one line per change to something an earlier slice defined (renamed field, changed action), with the reason. Omit while empty.>
```
