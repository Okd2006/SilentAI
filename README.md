# SilentAI — private native Android voicemail companion

**Version 0.4.0.** Android 10+; no root, no cloud connection. It is not yet a complete autonomous cellular voice assistant.

## Features
- Captures eligible incoming call metadata only when Android reports true silent mode at screening time. Vibrate, normal, outgoing calls and disabled monitoring are excluded.
- Allows imported voicemail text only when attached to an existing eligible silent call. Importing later does not reset its age. Morning digest summarizes only these calls.
- All app-held call records and their messages automatically expire 24 hours after the original call. Expired records are excluded from the dashboard and summaries and purged on access or by an inexact Android background alarm. Android can delay physical cleanup while idle/force-stopped; this is not forensic secure erasure. The user's voice greeting remains saved; the system call log, external voicemail recordings and carrier records are unaffected.
- Optional **Send silent calls to carrier voicemail**, using Android's CallScreeningService. Disabled by default; enable only after you verify carrier voicemail works. Android may block a call instead of delivering it to voicemail if the carrier/device does not support the route. SilentAI cannot verify carrier delivery. Normal/vibrate calls are untouched. Urgent silent-mode calls may also be diverted. This does not auto-answer on the phone or send the saved greeting.
- Voice greeting recording and preview (local only).
- Rule-based transcript excerpts and urgency hints; not an LLM or speech-to-text engine.
- Daily approximate 8 AM notification. On-device records are private app data; no internet permission. Reading contacts is optional and may extend eligible screening to saved contacts, depending on the device.

## Install and test
Grant the call screening role only if you want SilentAI to observe incoming calls. This may replace your existing screening app. On a second phone, test incoming calls in normal, vibrate and silent mode before relying on it. Carrier voicemail routing must be tested separately, including checking that a caller actually reaches voicemail. Do not rely on an unverified feature for urgent calls.

The prior v0.1.0 build's records did not distinguish true silent and vibrate, so the new app excludes old records rather than mislabel them. The v0.2.0 debug APK has a different signing key from v0.1.0, requiring uninstall/reinstall if the earlier APK was installed. Uninstalling clears local data.

## Build
Open in Android Studio with Android SDK 35, JDK 17 and Gradle 8.9. Run `gradle assembleDebug`. Alternatively use `scripts/build-apk.sh` with Android SDK 35 + build tools 35.0.0. Set SILENTAI_SIGNING_KEY to your local debug key to preserve future updates. Never commit your signing key.

## Verification
Ten JVM policy checks in `tests/CallPolicyTest.java` cover silent/normal/vibrate, incoming/outgoing, disabled monitoring and exact 24h expiry. APK compiled and signature verified; physical-device audio, carrier routing, notification and deletion tests remain outstanding.

## Remaining real voice integration
Android restricts direct cellular call uplink/downlink audio to privileged system components. Selecting a screening role does not grant it. Samsung Direct Voicemail may support auto-answer and transcripts in its own Phone app, depending on firmware/carrier, but SilentAI cannot directly access its private audio. For custom automatic voice greetings and recording, a carrier-forwarded programmable voice service is the viable architecture (subject to carrier availability; no paid services activated). It must disclose recording to callers and return a call identifier and timestamp to associate with the silent event. Cloud retention would need a separate 24-hour policy.

## Jio configuration (v0.3.0)
See [the Jio integration plan](docs/JIO.md). This release adds local 8 kHz WAV greeting recording and export for an approved domestic cloud-voicemail provider. It does not activate or purchase telephony service, and no automatic greeting playback into Jio calls is implemented.


## Samsung Text Call (v0.4.0)
The target device has Text Call enabled, and its saved transcript offers Copy rather than Share. To import, start Text Call manually on a silent-mode incoming call while monitoring is enabled. Afterward, open Samsung Phone > Recents > Text Call transcript, copy the text, open SilentAI and tap **Paste Samsung Text Call transcript**. Select the matching silent call, review the message, and save. Clipboard access happens only on the user's explicit action in the foreground; it is not monitored or cleared in the background. Text is stored locally and expires with the original call. The Samsung Phone transcript is separate and must be deleted there if desired.
No carrier forwarding or paid service is required for this manual flow. Automatic Bixby Text Call initiation and automatic access to its private history are not implemented.
