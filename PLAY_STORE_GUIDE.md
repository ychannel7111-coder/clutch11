# Clutch11 — Google Play Store Publishing Guide

Everything inside the codebase is ready for Google Play review (`com.aistudio.clutch11.xktqzm`, `targetSdk = 37`, Photo Picker only, no risky permissions, Privacy Policy & Account Deletion pages included).

---

## 1. Host Privacy Policy & Delete Account Pages (FREE via GitHub Pages)
1. Open your GitHub repo **Settings → Pages**.
2. Source: **Deploy from a branch** → Branch: `main` → Folder: **`/docs`** → **Save**.
3. Wait 1–2 minutes. Your live Play Store links will be:
   - **Privacy Policy URL:** `https://ychannel7111-coder.github.io/clutch11/privacy-policy.html`
   - **Account Deletion URL:** `https://ychannel7111-coder.github.io/clutch11/delete-account.html`

---

## 2. Replace AdMob Test IDs with Your Real IDs (Before Live Revenue)
Create an app at `https://admob.google.com`, then replace:
- `app/src/main/AndroidManifest.xml` → `com.google.android.gms.ads.APPLICATION_ID`
- `app/src/main/java/com/example/data/ClutchConfig.kt` → `ADMOB_REWARDED_AD_UNIT_ID`

---

## 3. Generate Signed Release `.aab` (Via GitHub Actions)
1. Generate a permanent upload keystore (`my-upload-key.jks`, alias `upload`) once using `keytool` (keep a safe backup — never lose it!).
2. Base64-encode it and add these 3 secrets under **GitHub Repo → Settings → Secrets and variables → Actions**:
   - `KEYSTORE_BASE64` — base64 text of `my-upload-key.jks`
   - `STORE_PASSWORD` — keystore password
   - `KEY_PASSWORD` — key password
3. Go to **Actions → Build Clutch11 Play Store AAB → Run workflow**.
4. Download **`Clutch11-PlayStore-AAB`** (`Clutch11-release.aab`) and upload it to Play Console.

---

## 4. Play-Policy-Compliant Store Listing Copy
- **App Name (28/30 chars):** `Clutch11 - Scrims & Pro Tools`
- **Short Description (78/80 chars):** `Community scrims, sensitivity presets, weapon stats, and stylish gaming names.`
- **Full Description:**
  > Clutch11 is an independent community esports companion and scrim manager built for mobile battle-royale players.
  >
  > Features:
  > - Community scrim lobbies with virtual coin entries (zero real-money deposits)
  > - One-tap Room ID copy, live notifications, and quick game launch
  > - AI-assisted match result screenshot verification
  > - Pro sensitivity & gyroscope presets (2F, 3F, 4F)
  > - Weapon damage, fire-rate, and attachment loadout guide
  > - Stylish gaming name generator with one-tap copy
  > - Leaderboards, referral bonuses, and Fair Play reporting
  >
  > Disclaimer: Clutch11 is an independent community platform and is not affiliated with, endorsed by, or sponsored by KRAFTON, Inc. No real-money gambling or wagering is offered.

---

## 5. Play Console Declarations (Quick Answers)
- **Ads:** Yes, contains ads (Google AdMob rewarded video ads).
- **App Access:** Provide one demo email/password account so Google reviewers can sign in.
- **Data Safety:** Collects Email (Auth), User IDs/IGN (App functionality), Photos (only user-selected screenshots for match proof), Device/Ad IDs (AdMob). All encrypted in transit (HTTPS). Account deletion link provided above.
- **Closed Testing Requirement:** Personal Play Console accounts require **12 testers opted in for 14 continuous days** before applying for Production access.
