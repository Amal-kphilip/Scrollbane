# OEM Background Compatibility

Aggressive OEM battery managers frequently kill background services or suppress background activity launches even when `FOREGROUND_SERVICE` is declared. Scrollbane includes an in-app **Background Settings** guide (`BackgroundSettingsScreen`) and multiple engine-level safeguards.

## Per-OEM Behavior & Mitigations

| OEM / Skin | Known Behavior | Scrollbane Mitigation |
| :--- | :--- | :--- |
| **Samsung (One UI)** | Sleeping / Deep Sleeping apps list halts background alarms and FGS after ~3 days of no UI open. | Requests `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, uses `foregroundServiceType="specialUse"`, and guides users to *Unrestricted* battery mode. |
| **Xiaomi / Redmi / POCO (MIUI / HyperOS)** | Requires explicit **Autostart** toggle and **Display pop-up windows while running in the background** in addition to battery exemption. | Deep-links to MIUI Autostart / Permissions settings; `BlockerLauncher` falls back to high-priority `FullScreenIntent` notifications if `startActivity()` is blocked. |
| **Oppo / Realme (ColorOS / Realme UI)** | Kills background tasks on screen lock unless *Allow Background Activity* and *Auto Launch* are enabled. | Guided OEM checklist + `BootReceiver` rehydration on `BOOT_COMPLETED`. |
| **Vivo (FuntouchOS / OriginOS)** | Restricts background `startActivity` without `SYSTEM_ALERT_WINDOW` and throttles `UsageStatsManager` queries. | Prominent disclosure + `SYSTEM_ALERT_WINDOW` onboarding step + 10s `UsageEvents` lookback + 30-min stall detector. |
| **OnePlus (OxygenOS)** | Aggressive Doze / App Auto-Lock kills non-exempt services overnight. | Exact alarms (`USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM`) wake `ScheduleTriggerReceiver` reliably across overnight windows. |
| **Stock Android / Pixel** | Android 10+ blocks background `startActivity` without `SYSTEM_ALERT_WINDOW` or active `AccessibilityService`. | AccessibilityService primary path + `SYSTEM_ALERT_WINDOW` fallback + `FullScreenIntent` notification fallback. |
