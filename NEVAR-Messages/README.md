# NEVAR Messages — v1.0.0

A private SMS dashboard scaffold inside the Legend repository.

## Current contents
- `index.html`: Persian, responsive web dashboard with Supabase Auth, private message listing, search and counters.
- `supabase/schema.sql`: message table and Row Level Security policies.
- Android companion app: planned next step; this repository does not yet contain a built APK.

## Setup
1. Create a Supabase project.
2. Run `supabase/schema.sql` in the Supabase SQL Editor.
3. Open `index.html` and replace `YOUR_SUPABASE_URL` and `YOUR_SUPABASE_ANON_KEY`.
4. Publish this folder with GitHub Pages or serve it over HTTPS.
5. Configure Supabase Auth email confirmation and strong account security.

## Important
The dashboard does not read SMS from a browser. Android's companion app must be installed by the device owner, clearly explain what data is shared, request the required Android permissions through the system prompt, and provide an obvious pause/disconnect control. Sync must be tied to the signed-in owner's account. Do not collect SMS secretly, from another person's device, or without their informed permission. Avoid syncing one-time passwords and sensitive financial/security messages.

The Android app is not included in this initial commit, and no APK has been built. SMS permissions and background delivery are subject to Android and app-store policy restrictions.
