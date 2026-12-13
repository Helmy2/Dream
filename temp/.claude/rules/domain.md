---
paths:
  - "feature/*-domain/**"
  - "shared/core-domain/**"
---

# Domain rules

Full rules: `.claude/best-practices/09-domain-layer-practices.md` (and 10 for time). Enforced by archtest D1.

- Pure Kotlin in `commonMain`: no `android.*`, `androidx.*`, `java.*`, Compose, Room, Ktor or Koin, and no dependency on `-data`, `-api`, `-impl` or any UI module (`[arch-4]`, D1)
- Models describe business meaning, not storage shape; time fields are named with their unit (`createdAtMillis`) (`[dom-1]`)
- Expected failures return `Result<T>` with an `AppError` from `shared/core-domain`, never a thrown exception (`[dom-2]`); rethrow `CancellationException` (`[dom-3]`)
- Use cases are named for business intent: `ObserveX`, `SetX`, `ToggleX`, `MarkX` (`[dom-4]`)
- Time only through an injected `TimeProvider` (add it to `shared/core-domain` per 10.1 if missing); tests use a fake (`[dom-5]`, `[anti-3]`)
- No `String.format`, `java.text.*` or `java.util.*` in common code (`[anti-9]`)
- Every domain module has tests for model rules and use cases (`[test-6]`, T1)
