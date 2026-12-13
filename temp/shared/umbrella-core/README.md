# :shared:umbrella-core

The Kotlin Swift export entry point for iOS: aggregates the non-UI shared and feature modules. It has no code of its own.

## Contents

- Swift export config: exports `:shared:core-domain` (and every feature `-data` / `-domain` added with `api(...)`) as Swift modules

## Uses

- `:shared:core-domain` (exported)
