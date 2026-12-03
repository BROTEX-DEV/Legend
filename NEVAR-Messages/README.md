# NEVAR Messages — v1.1.0

A private SMS dashboard and Android companion app inside the Legend repository.

## Project files
- `index.html`: Persian responsive web dashboard with Supabase Auth and private message listing.
- `supabase/schema.sql`: SMS table and Row Level Security policies.
- `android/`: Android Studio / Gradle project for owner-authorized SMS import.
- `.github/workflows/nevar-messages-android.yml`: builds a debug APK and publishes it as a workflow artifact.

## Supabase setup
1. Use a Supabase project you control.
2. Run `supabase/schema.sql` in the Supabase SQL Editor.
3. In the web dashboard, replace `YOUR_SUPABASE_URL` and `YOUR_SUPABASE_ANON_KEY`.
4. In the Android app, enter the same Project URL, anon/publishable key, and the email/password of your own Supabase account.
5. Keep Row Level Security enabled. Never put a Supabase service-role key in the website or APK.

## Build the Android APK
1. Open the repository's **Actions** tab.
2. Select **Build NEVAR Messages APK** and run the workflow, or push a change under `NEVAR-Messages/android/`.
3. When the workflow succeeds, open its run and download the `NEVAR-Messages-debug-apk` artifact.
4. This is a debug APK for personal testing, not a Play Store release.

## Android behavior and privacy
- The app asks Android for the SMS read permission. The device owner must grant it.
- The owner enters their own Supabase project and account and taps the sync button.
- The current implementation is **manual sync**, not continuous/background sync. It imports inbox messages newer than the last successful sync.
- Messages that match common OTP, verification, banking, or security patterns are skipped as a precaution. This filter is best-effort and cannot guarantee that every sensitive message is detected.
- The app does not send SMS in secret and should only be used on a device you own or are explicitly authorized to manage.
- Android SMS permissions are sensitive and distribution through Google Play is restricted. This project is intended for transparent personal testing; a debug APK is not a Play Store approval.

## Current limitations
- The website and app need the same Supabase project.
- No Supabase project URL or anon key is embedded in the repository; configure your own values.
- No APK is committed to the repository. GitHub Actions creates a downloadable build artifact after a successful run.
- Continuous background syncing, push notifications, and production signing are not implemented.
