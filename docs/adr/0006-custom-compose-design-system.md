# ADR-0006: Custom Compose Design System on Material 3

- **Status:** Accepted
- **Date:** 2026-12-10

## Context
Scrollbane's UX relies on bespoke components (perspective-curved `WeekArcCarousel`, animated `FlipClock`, 3D pressed `PrimaryButton3D`, `GradientHeader`, `StatPill`, `AppIconStack`) that do not map cleanly to stock Material 3 widgets.

## Decision
Build `:core:designsystem` with explicit color, shape, typography, and motion tokens (`ScrollbaneTheme`, `ScrollbaneColors`, `ScrollbaneShapes`) wrapping Material 3, plus a live `DesignSystemCatalogScreen` for visual and Compose UI accessibility testing.

## Alternatives Considered
- **Stock Material 3 components with theme overrides:** Insufficient for the flip-clock, curved week carousel, and 3D button edge.

## Consequences
- Zero ad-hoc color/radius values in feature modules; consistent light/dark theme parity and 48dp touch targets.
