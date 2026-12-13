# :compose:core-presentation

Base ViewModel for Compose features.

## Contents

- `MviViewModel<State, Action, Event>` — exposes `state` (`StateFlow`) and `eventFlow`; `onAction()` queues actions for `handleAction()`
- Tests: state updates and event delivery

## Uses

- `:shared:core-domain`
- Libraries: AndroidX Lifecycle ViewModel (exported), kotlinx-coroutines
