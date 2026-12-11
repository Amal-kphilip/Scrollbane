# Changelog

All notable changes to Scrollbane will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Multi-module Clean Architecture (`:app`, `:core:*`, `:feature:*`, `:blocker:engine`, `:baselineprofile`, `:benchmark`).
- Core blocking engine with `AccessibilityService` detection, `UsageStatsManager` fallback, Beast Mode tamper protection, App Intentions, and overnight schedules.
- Gamified Home, Schedules, Leaderboard, Screen Time, and Onboarding screens in Jetpack Compose + Material 3.
- Supabase Postgres schema with Row Level Security, Edge Functions (`submit-session`, `weekly-league-rollover`, `delete-account`), and offline-first outbox sync.
- Hardening, Kover coverage (>= 70% on `:core:domain` and `:blocker:engine`), Baseline Profiles, Macrobenchmarks, and CI verification workflows.
