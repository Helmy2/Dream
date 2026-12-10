# :shared:core-testing

Test helpers shared by feature test source sets.

## Contents

- `FakeTimeProvider` — settable clock implementing `TimeProvider`
- Tests: `FakeTimeProvider` behavior

## Uses

- `:shared:core-domain` — `TimeProvider`
- `:shared:core-data`
- Libraries: kotlinx-coroutines and coroutines-test, kotlinx-datetime
