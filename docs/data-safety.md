# Google Play Data Safety Form Answers (Draft — Unpublished)

| Question | Answer | Notes |
|---|---|---|
| Does your app collect or share any of the required user data types? | **Yes (Collects, if signed in; Does NOT share with third parties)** | Offline-only usage collects zero data off-device. |
| Is all user data collected encrypted in transit? | **Yes** | All Supabase Auth/REST/Edge Function calls use HTTPS/TLS. |
| Do you provide a way for users to request that their data is deleted? | **Yes** | In-app **Profile → Delete Account** triggers `delete-account` Edge Function. |
| **Personal info → Email address** | Collected (Optional, Account management / Auth) | Used only for Supabase OTP / Google Sign-In. |
| **Personal info → User IDs / Username** | Collected (Optional, App functionality) | `@username` displayed in weekly league cohorts. |
| **App activity → In-app actions** | Collected (Optional, App functionality) | Aggregate focus session durations & XP events only; **no** installed-app list or screen-time history leaves the device. |
| **Data shared with third parties** | **None** | Zero ads, zero analytics SDKs, zero data brokers. |
