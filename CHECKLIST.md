**Release Checklist (3 Apps Created on 2025-09-27)**

- Root principles: Offline-first, ≤10MB, minimal permissions, AdMob banner + 1 interstitial per completed action, no login.

Apps in this batch
- id.local.tools.ussd — "Kode USSD Operator" (ListLite)
- id.local.tools.convert — "Unit Converter Lite" (Calculator)
- id.local.tools.habits — "Habit Tracker Lite" (Tracker)

Common status
- [x] Monorepo layout `apps/*`, `common/*`, `scripts/*`
- [x] Core/UI/Ads/Features modules wired
- [x] Compose + Material3 baseline
- [x] R8 enabled, resource shrink enabled, `resConfigs("en","id")`
- [x] Ads wrapper (banner + interstitial), policy pattern applied (1x per key action)
- [x] Debug builds use official Google test App ID/units (no policy risk)
- [x] Indonesian strings present in `values-id/`

Per‑app quick checks

1) Kode USSD Operator (`apps/app-ussd`)
- [x] Archetype: ListLite (offline list + search)
- [x] Seed data in `assets/seed_id.json`
- [x] Click item → copy to clipboard (task complete) → show interstitial once
- [x] Banner shown at screen bottom
- [x] No runtime permissions requested
- [ ] Replace AdMob App ID (Gradle `manifestPlaceholders`) and units in `strings.xml` for release
- [ ] Icon + screenshots

2) Unit Converter Lite (`apps/app-convert`)
- [x] Archetype: Calculator (kg↔lb)
- [x] Convert action button triggers single interstitial per session
- [x] Banner shown at screen bottom
- [x] Offline, no permissions
- [ ] Replace AdMob App ID (Gradle `manifestPlaceholders`) and units in `strings.xml` for release
- [ ] Icon + screenshots

3) Habit Tracker Lite (`apps/app-habits`)
- [x] Archetype: Tracker (text input + history via `SharedPreferences`)
- [x] Add entry (task complete) triggers single interstitial per session
- [x] Banner shown at screen bottom
- [x] Offline, no permissions
- [ ] Replace AdMob App ID (Gradle `manifestPlaceholders`) and units in `strings.xml` for release
- [ ] Icon + screenshots

Play Console prep (per app)
- [ ] App signing via Play App Signing
- [ ] Data Safety: no collection; AdMob SDK uses Ad ID
- [ ] Target countries: Indonesia (+ optional India)
- [ ] Store listing title/short/long descriptions
- [ ] Privacy policy URL
- [ ] Rollout: Internal → Open (2–7 days) → staged 10% → 30% → 100%

Release build steps
- [ ] Set real AdMob IDs
  - In each module `build.gradle.kts` set `manifestPlaceholders["ADMOB_APP_ID"] = "ca-app-pub-xxxxxxxxxxxxxxxx~yyyyyyyyyy"`
  - In `src/main/res/values/strings.xml` set `ad_banner` and `ad_interstitial` to real unit IDs
- [ ] Add signing (upload key) or use existing
  - Create upload key: `keytool -genkeypair -v -keystore upload.keystore -alias upload -keyalg RSA -keysize 4096 -validity 36500`
  - Put in `~/.gradle/gradle.properties`:
    - `RELEASE_STORE_FILE=/absolute/path/upload.keystore`
    - `RELEASE_STORE_PASSWORD=...`
    - `RELEASE_KEY_ALIAS=upload`
    - `RELEASE_KEY_PASSWORD=...`
  - Wire signingConfig `release` in each app if needed
- [ ] Build AAB: `./gradlew :apps:<app>:bundleRelease`
- [ ] Upload to Play Console → Internal testing → Open testing → Staged rollout

Store listing drafts (per app)
- See `apps/app-ussd/STORE.md`, `apps/app-convert/STORE.md`, `apps/app-habits/STORE.md` for Title, Short/Long desc (Bahasa), keywords, and icon spec.

Notes
- Interstitial is loaded on start and shown once after a clear, user-completed action only.
- Compose kept minimal; switch to XML variant if low-end perf requires.
