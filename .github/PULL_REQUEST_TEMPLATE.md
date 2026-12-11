## Summary
<!-- Concise description of what changed and why. -->

## Type of Change
- [ ] `feat`: New feature
- [ ] `fix`: Bug fix
- [ ] `perf`: Performance improvement
- [ ] `refactor`: Refactoring without behavior change
- [ ] `docs`: Documentation / ADRs
- [ ] `test`: Tests / coverage
- [ ] `ci` / `build` / `chore`: Tooling or dependencies

## Verification
- [ ] `./gradlew ktlintCheck detekt lintDebug testDebugUnitTest` passes
- [ ] Kover coverage on `:core:domain` and `:blocker:engine` >= 70%
- [ ] Relevant instrumentation / Compose UI tests pass
- [ ] No secrets, keystores, or PII added
- [ ] Module graph regenerated (`./gradlew generateModuleGraph`) if dependencies changed
