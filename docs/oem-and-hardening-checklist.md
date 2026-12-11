# Scrollbane OEM & Hardening Checklist

## 1. Per-OEM Background Survival Verification
| OEM / OS | Required Setting | Verified On |
|---|---|---|
| Pixel / AOSP (Android 14–16) | Battery: Unrestricted + `SCHEDULE_EXACT_ALARM` | Pending emulator/device |
| Samsung One UI (`SM_A366B` / `RFGYC1RM4CL`) | Apps → Scrollbane → Battery → Unrestricted | Tested on `RFGYC1RM4CL` |
| Xiaomi MIUI / HyperOS | Security → Autostart + Battery Saver: No restrictions | Pending Xiaomi device |
| Oppo / Realme ColorOS | App battery management → Allow background & Auto launch | Pending Oppo/Realme device |
| Vivo Funtouch OS | Background power consumption → High background power usage | Pending Vivo device |

## 2. Baseline Profile Note
- **TODO:** Replace the hand-written `app/src/main/baseline-prof.txt` with a macrobenchmark-generated profile from a dedicated `:baselineprofile` Gradle module before Play Store release.

## 3. Full 30-Minute Monkey Test Command
```powershell
adb shell monkey -p com.amalkphilip.scrollbane.debug --throttle 150 --pct-touch 60 --pct-motion 25 --pct-nav 15 -v 12000
```
