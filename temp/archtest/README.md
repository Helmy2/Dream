# :archtest

The Structure Checks from `.claude/guidance/new-feature-checklist.md` as tests. They read the project's files (settings, build scripts, sources, READMEs, strings, Maestro flows), not a classpath. Each failure starts with the check ID and the module, and says the fix.

## Contents

- `Project`, `Feature`: the scan (included modules, features, build-file dependencies, imports, sources) and `Violations`/`warn`
- `Exceptions`: accepted exceptions, keyed by check ID and module, each citing its `specs/decisions.yaml` entry
- `ModuleGraphTest`: M2-M3, D1-D5, X1 (X2 warning)
- `ReadmeTest`: R1-R2 (R3 stays with the review)
- `WiringTest`: W1-W4, I4
- `FeatureCompletenessTest`: M1, T1, E1-E2, I1-I3
- `StringsTest`: S4 (S1-S3 warnings)
- `ScopeSanityTest`: the scan finds the starter's modules, so no check passes on nothing
- Tasks: `./gradlew :archtest:test` (all), `./gradlew :archtest:fastArchTest` (graph, READMEs, sanity: the checks that hold mid-feature)

## Uses

- Libraries: kotlin-test (JUnit 5), kotlinx-serialization-json (reads `Localizable.xcstrings`)
