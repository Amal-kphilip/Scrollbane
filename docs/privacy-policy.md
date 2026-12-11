# Scrollbane Privacy Policy (Draft — Unpublished)

**Effective Date:** Draft  
**Developer:** Amal K Philip (`com.amalkphilip.scrollbane`)

## 1. Data That Stays On Your Device
Scrollbane is designed to be offline-first and privacy-preserving:
- **App Usage & Screen Time (`PACKAGE_USAGE_STATS`):** Computed locally on your device from Android usage events. Scrollbane **never** uploads which apps you use, when you open them, or your screen time breakdown.
- **Accessibility Service (`ScrollbaneAccessibilityService`):** Used solely to detect when a blocked app or website comes to the foreground during an active focus session, scheduled block, or App Intention. Scrollbane **never** collects, stores, or transmits passwords, keystrokes, messages, or personal screen content.

## 2. Data Synced When You Sign In (Optional)
If you choose to sign in to sync progress and compete in weekly leagues:
- **Account Identifiers:** Email address (for OTP/Google sign-in) and chosen `@username` + avatar color.
- **Aggregate Focus Session Events:** Session start/end timestamps, duration, block mode, strict-mode flag, and completion status (no app names or usage logs).
- **Gamification Stats:** XP ledger, streak count, daily record duration, and weekly league cohort rank.

## 3. Account & Data Deletion
You can permanently delete your account and all server-side data at any time from **Profile → Delete Account** (handled by the `delete-account` Edge Function).

## 4. Security
Authentication tokens are stored in Android Keystore–backed `EncryptedSharedPreferences`. All backend tables enforce Postgres Row Level Security (RLS).
