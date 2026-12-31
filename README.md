# SilentAI — native Android voicemail companion

A privacy-first, non-root Android 10+ MVP. **Not an autonomous cellular voicemail service yet.** Android restricts direct cellular uplink and downlink access to privileged system components. Selecting the call screening role does not grant audio access.

## Working design
- Detect silent/vibrate mode; observe eligible incoming calls while silent using the user-approved call screening role. Calls are always allowed and never auto-answered or rejected.
- Record a personal greeting locally and preview it (not injected into phone calls).
- Import or paste real voicemail transcripts from an external source, if your phone exposes sharing/export. No automatic Samsung transcript access.
- Local rule-based summaries and urgency hints, clearly labeled; not an LLM or speech-to-text engine.
- Daily approximate 8 AM local notification and a dashboard for the last 24 hours.
- Private app storage; no internet permission. Contact access is optional and extends screening coverage to saved contacts, subject to OS/device limitations.
- Delete history and greeting in the app.

## Build
Open in Android Studio with Android SDK 35, JDK 17 and Gradle 8.9. Run `gradle assembleDebug` or use the IDE. A standalone SDK build script is also provided. The APK requires sideload installation; accept the Android call screening role only if you want this feature (it can replace your current screening app).

## Real call integration
Samsung Direct Voicemail may record/transcribe calls in its own Phone app, depending on firmware/carrier. SilentAI has no privileged access to those recordings. A carrier/cloud forwarding route with explicit caller recording disclosure and user approval would enable playback and capture; no paid service or forwarding has been activated. Calls saved by this MVP are observations, not proof of voicemail or missed calls. Emergency contacts are not blocked because no calls are blocked.

### v0.1.0 build status
The first debug APK was compiled against Android API 35 using the official Android SDK build tools and Eclipse Java compiler, then signed and verified with apksigner. Physical-device call screening, notifications and recording have not yet been tested; do not rely on this build for urgent calls. Local summary is a short transcript excerpt and keyword hint, not generative AI.
