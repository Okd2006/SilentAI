# Jio integration — test plan and provider boundary

## What is verified
- Jio offers no-answer, busy, unreachable and unconditional forwarding to eligible domestic numbers. Jio states forwarding is free with an active plan; a receiving telephony service may charge separately. See [Jio forwarding FAQ](https://www.jio.com/help/faq/mobile/services/hd-voice/how-can-i-activate-call-forwarding-service/) and [forwarding types](https://www.jio.com/help/faq/mobile/services/hd-voice/what-are-different-types-of-call-forwarding/).
- Jio does **not** document ringer-mode-specific forwarding. No-answer also forwards unanswered calls when the phone is not silent. Do not enable permanent no-answer forwarding and call it silent-only.
- The Android app's opt-in screening route requests carrier voicemail, but neither Jio native voicemail availability nor forwarding on a screening-disallowed call is established. Do not enable this mode until it is tested with your SIM. Verify the receiving caller actually hears the greeting.
- A programmable Indian telephony number could play the exported voice WAV and record a response. Exotel documents [custom audio](https://docs.exotel.com/business-phone-system/greeting-applet), [voicemail applet](https://support.exotel.com/support/solutions/articles/129083-voicemail) and [webhook routing](https://docs.exotel.com/voice-apis/working-with-passthru-applet). Commercial activation, personal-account eligibility, pricing, data deletion SLA and Jio forwarding compatibility must be confirmed with the provider. Nothing is purchased or deployed.

## Safe proposed flow (not deployed)
1. Confirm a domestic receiving number and voicemail setup with Jio/provider. Do not replace other forwarding settings.
2. Use a second phone to test conditional forwarding in silent, vibrate and normal. Check caller-ID preservation and caller experience; if Jio forwards non-silent calls, disable forwarding until a reliable alternative is available.
3. The phone tracks real silent incoming events and sends a timestamped, one-time record authorization to a backend only after explicit user consent. The provider's synchronous pre-recording gate must match the original caller identifier and recent silent event, deny unknown/stale/ambiguous matches, and never record normal/vibrate calls.
4. Approved callers hear the user's exported greeting disclosing recording, then leave a voicemail. A post-call webhook retrieves the recording, transcribes it, summarizes it and binds it to the original call ID, not the time of import.
5. Delete app/server audio, transcript and summary no later than 24 hours after the original event; require verified provider deletion behavior before accepting data. Provider records may have separate retention, which must be disclosed. No unverified cloud-retention promise.

## Greeting export
SilentAI v0.3.0 records an 8 kHz mono, unsigned PCM8 WAV (maximum 60 seconds, under 0.5 MB). Use the export button to choose where to save it, then upload manually to a trusted provider if approved. The user's previous M4A can still be played but must be re-recorded for WAV export. No upload or automatic change to Jio settings is made by the app.

Suggested message: "Hi, this is my automated voicemail assistant. I'm unavailable right now. Please tell me your reason for calling and whether I need to call you back. Your message will be recorded and summarized. Thank you."

## Testing checklist
- Incoming call, true silent: one call record; normal and vibrate: no record, no recording; outgoing: no record.
- Caller sees greeting and can leave a response on a verified carrier/provider route.
- Busy, another active call, withheld caller ID, repeated caller, loss of internet and delayed webhook: fail closed for recording.
- 24h expiry anchored to call arrival, including attachments. Jio/Phone app system history and provider-owned records are outside Android app deletion.
- Verify disabling forwarding using [Jio's official instructions](https://www.jio.com/help/faq/mobile/services/hd-voice/how-can-i-deactivate-call-forwarding-service/).
