# Google Play Console Declarations — Scrollbane

## 1. Foreground Service (`foregroundServiceType="specialUse"`)

**Service:** `com.amalkphilip.scrollbane.blocker.engine.BlockerMonitorService`  
**Property (`android:foregroundServiceType`):** `specialUse`

### Play Console Justification Text
> Scrollbane is a user-initiated digital wellbeing and app-blocking application. When a user starts an active Focus Session or Scheduled Blocking Session, the app must continuously detect when a user-selected distracting app comes to the foreground and immediately present a full-screen focus intervention (`BlockActivity`).  
>
> When the user has not enabled Scrollbane's AccessibilityService (or if the OEM revokes it), `BlockerMonitorService` runs as a `specialUse` foreground service while a blocking session is active, polling `UsageStatsManager.queryEvents` once per second to enforce the user's active focus session and maintain a live countdown notification. No standard foreground service type (such as `dataSync`, `mediaPlayback`, or `health`) covers real-time user-configured app-blocking enforcement, and `shortService` cannot be used because focus sessions last 15 minutes to 12 hours. The service stops automatically as soon as the session ends.

## 2. `AccessibilityService` Prominent Disclosure

Displayed in-app before redirecting to Android Accessibility Settings:
> Scrollbane uses Android's Accessibility Service solely to detect which app is currently in the foreground so it can block distracting apps you selected during active focus sessions, scheduled blocks, and App Intentions. If you enable Website Blocking, it also reads the browser address bar to block distracting domains. Scrollbane does not collect, store, or transmit passwords, keystrokes, messages, or personal screen content.

## 3. `SYSTEM_ALERT_WINDOW` ("Display over other apps")

Used solely so the `UsageStatsManager` fallback service (`BlockerMonitorService`) can launch `BlockActivity` from the background when a blocked app opens on Android 10+ (where background activity launches are otherwise restricted).
