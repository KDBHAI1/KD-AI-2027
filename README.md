# KD AI - Advanced Pro (Always Listening)

Android voice assistant. Package `com.kdai.assistant`. Kotlin + Jetpack Compose.

- Wake words: Hey KD / Hello KD plus 90+ similar wordings (on-device, Vosk)
- 104 voice commands in Gujarati, Hindi, English (ids 91-100 control the assistant)
- Foreground microphone service with a persistent notification
- Confirmation before calls, SMS, WhatsApp, email, uninstall
- Optional AI answers through your own backend (`backend/`)

## Build (phone only)
1. Put every file in this repo, keep the folder names.
2. GitHub > Actions > "Android Build" runs automatically.
3. Download the artifact `kdai-debug-apk`, unzip, install the `.apk`.
The workflow downloads the offline wake-word model during the build.

## Backend (optional)
Deploy `backend/` on any free host (Render, Railway). Set `APP_TOKEN` and
`ANTHROPIC_API_KEY` (or `AI_PROVIDER=openai` + `OPENAI_API_KEY`) as environment variables.
Start command: `uvicorn main:app --host 0.0.0.0 --port $PORT`.
In the app: Settings > AI backend > URL and token.

## Limits (Android rules)
- Microphone service cannot auto-start after reboot: open the app once and tap Start.
- Opening apps from the background needs "Display over other apps"; otherwise a notification is shown.
- Wake word model is English; say "Hey KD" in English, then speak Gujarati/Hindi/English.
