# CineK for Android (phones and Android TV)

The Android app uses Aperture's TV library and Media3 player under CineK branding. One APK runs on phones and Android TV. What it does is described in the [main README](../README.md#what-the-android-app-does).

On launch CineK asks for access to the device's videos and music, and scans in the background once access is granted. If access was refused, Android stops showing its prompt after the second refusal. CineK then sends you to Android settings, and rescans when you come back. If the library is empty, Home explains why and offers **Allow access**, **Open a file** and **Scan again**. The same controls are on the **Open** page, and in Settings under **Device videos and music**, **Media folders** and **Force Rescan Local Files**.

## How phones and TVs share one app

- **Install:** the manifest has both the `LAUNCHER` and `LEANBACK_LAUNCHER` entries, and declares touchscreen and leanback as optional. Phones and TVs can both install it.
- **Controls:** the screens use `androidx.tv.material3` controls, which only respond to the D-pad select key. `ui/component/touch` wraps `Surface`, `Button`, `OutlinedButton`, `IconButton` and `NavigationDrawerItem` with the same signatures. The wrappers keep the TV focus visuals and add tap and long-press. `touchSeek` adds dragging to sliders and seek bars.
- **Player gestures:** tap toggles the controls, double-tapping a side skips 10 seconds, and touch also dismisses the ambient screensaver.
- **Orientation:** phones are kept in landscape (`sensorLandscape`). TVs ignore that setting.
- **Library-independent playback:** **Open** and **Live TV** play through `MediaQueuePlayer`. It's a small Media3 player with standard touch and remote controls, and treats live channel addresses as HLS (`data/live`, `ui/screen/live`). Live TV playlists are saved as `live-channels.json` in the app's private files.

## Discover web players

Direct media streams use CineK's Media3 player. If Vidsrc returns an unsupported web player, **Play with Vidsrc web player** opens the provider's movie or selected episode inside CineK using Android System WebView. The app supports the page's JavaScript, embedded media, and fullscreen video, and stops web playback when the app leaves the foreground.

On Android TV the page fills the screen and `TvWebCursor` turns the remote into a pointer. The D-pad moves it, OK clicks, the screen edges scroll, and Play/Pause clicks the middle of the player. Pressing Up at the top of the page moves to **Back to sources** and **Reload**. Phones keep normal touch.

Ridomovies was removed in 1.0.7 because its site answers the app with a browser-verification page (HTTP 403). Titles last played from it look for a new source on StreamingUnity.

Web playback requires an enabled Android System WebView. It uses the provider's controls; native-player progress tracking and subtitle preferences do not apply. Popups and external app launches are blocked. Source pages have no JavaScript bridge into CineK or access to device files.

The web-player route stores only the title's stable content ID and provider name. It reconstructs the provider page from the saved title/episode metadata; it does not put media tokens or web page URLs in the navigation state.

## YouTube

The **YouTube** item in the left menu opens the `:youtube` library module in `android/youtube`, a modified version of [AeroTube](https://github.com/shelt33r/AeroTube). `CineKApp` starts it through `YouTubeRuntime`, and `YouTubeRuntime.homeIntent` opens its home. The module keeps AeroTube's `com.hhst.youtubelite` package and is English only. Its sign-in, caches and unfinished downloads are excluded from Android backups.

`:youtube:testDebugUnitTest` runs its tests. [NOTICE.md](NOTICE.md#aerotube) lists what CineK changed.

## Build

**Discover** integrates source lookup into TMDB thumbnails. Selecting a movie automatically finds sources; shows offer season/episode choices. StreamingUnity and Vidsrc feed the picker, with FileMoon/Dood host resolution. Play, Resume, Start over, source refresh/switching, Home Continue Watching and Discover recent history share saved remote progress. See the [architecture guide](../architecture.md) for source lookup, playback, and testing boundaries.

Install JDK 21, Android SDK platform 37.0, and build tools 36.0.0. Copy `local.properties.example` to `local.properties` and set `sdk.dir` for your machine. TMDB uses Flixvision's built-in application configuration from `tmdb-client.properties` by default; a nonblank `TMDB_API_KEY` in `local.properties` overrides it. Blank or missing overrides retain the bundled key. OpenSubtitles account features require their optional API key. Local videos remain available if metadata requests fail.

Run from the repository root:

```powershell
.\gradlew.bat -p android :app:assembleDebug
```

The APK is at `android/app/build/outputs/apk/debug/app-debug.apk`. `:app:testDebugUnitTest` runs the unit tests, including Robolectric UI tests for the touch controls, the Open page and Live TV. CI publishes this debug-signed APK as `CineK-<version>-Android.apk` in each pre-release. Release distribution requires a CineK signing key and a release build.

The package ID remains `com.sasami.cinek.experimental`. An APK can replace an installed one only when both are signed with the same certificate. CI creates a new debug certificate on each run, so installing a newer pre-release means uninstalling the previous one first. That also clears the app's library and settings. The minimum Android version is API 27.

The Android app is based on Aperture, and its YouTube section on AeroTube, both under GPLv3; see [NOTICE.md](NOTICE.md), [APERTURE-LICENSE](APERTURE-LICENSE) and [youtube/LICENSE](youtube/LICENSE).
