# Spotify Widget

A home-screen widget for Android: album art, back, play/pause and next.
If nothing is playing, the play button resumes whatever Spotify last played.

## Get the APK (free, about 5 minutes, no computer needed)

1. Sign in at github.com (a free account is fine) and create a new **public** repository,
   e.g. `spotify-widget`. Public repos get free build minutes.
2. Upload this folder's contents, keeping the folder structure
   (`.github/workflows/build.yml` must end up at that exact path).
   The easiest way on a phone is the GitHub desktop site: "Add file → Upload files".
   If you're on a computer, drag the whole unzipped folder in.
3. Open the repo's **Actions** tab. A "Build APK" run starts on its own
   (if not, pick "Build APK" → "Run workflow"). It takes about 3–4 minutes.
4. When it's green, open the repo's **Releases** → "Latest build" and download
   `SpotifyWidget.apk` on your phone.

## Install and set up

1. Open the APK and allow your browser / My Files to install unknown apps when asked.
2. Open **Spotify Widget** and tap **Grant notification access**, then turn it on.
   - If the switch is greyed out ("Restricted setting"): tap **Open App info**,
     ⋮ (top right) → **Allow restricted settings**, then try again.
3. Long-press your home screen → **Widgets** → **Spotify Widget** → drag it on.

## Why notification access?

Android only lets apps see and control another app's player (track, cover art,
play/pause) through the notification-listener permission. The app does not read,
store or send your notifications; it only watches Spotify's media session.
It has no internet permission.

## Notes

- Play when Spotify is closed sends the same "play" signal a Bluetooth headset does,
  so Android resumes the app that most recently played audio. If you've played
  something in another app (e.g. YouTube) since Spotify, that app may resume instead;
  the widget then also nudges Spotify directly after 3 seconds.
- Samsung battery saving can occasionally stop background services. If the widget stops
  updating, go to Settings → Apps → Spotify Widget → Battery → **Unrestricted**.
