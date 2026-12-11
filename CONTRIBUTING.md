# Contributing to Scrollbane

Thank you for your interest in contributing to Scrollbane!

## Prerequisites
- **JDK 21**
- **Android Studio** (Ladybug / Meerkat or newer) with Android SDK 36 (`compileSdk = 36`, `targetSdk = 35`, `minSdk = 26`)
- **Supabase CLI** + **Deno** (optional, for local Edge Function & Postgres RLS testing)

## Local Setup
1. Fork and clone the repository:
   ```bash
   git clone https://github.com/Amal-kphilip/Scrollbane.git
   cd Scrollbane
   ```
2. Copy `.env.example` to `.env` and add non-production Supabase credentials if testing remote sync, or leave `secrets.defaults.properties` defaults for offline-first local builds. Never commit `local.properties`, `.env`, or keystores.
3. Verify local checks before opening a PR:
   ```bash
   ./gradlew ktlintCheck detekt lintDebug testDebugUnitTest
   ```

## Branch Naming & Commits
- Branch names: `feat/<topic>`, `fix/<topic>`, `docs/<topic>`, `perf/<topic>`, `ci/<topic>`, `test/<topic>`
- Commit messages follow **Conventional Commits**:
  - `feat: ...`, `fix: ...`, `docs: ...`, `perf: ...`, `refactor: ...`, `test: ...`, `ci: ...`, `build: ...`, `chore: ...`

## Pull Request Checklist
- [ ] `ktlintCheck`, `detekt`, and `lintDebug` pass with zero errors.
- [ ] Unit tests added/updated; `:core:domain` and `:blocker:engine` Kover coverage remains >= 70%.
- [ ] New architectural decisions documented in `docs/adr/` if applicable.
- [ ] Module graph regenerated (`./gradlew generateModuleGraph`) if module dependencies changed.
- [ ] No secrets, keystores, or PII included in code or logs.
