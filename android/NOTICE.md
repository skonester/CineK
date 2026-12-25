# Aperture attribution and changes

CineK for Android is a modified version of [Aperture by XDanfr](https://github.com/XDanfr/Aperture), an Android TV media player licensed under GPLv3. CineK is also GPLv3. Aperture's license text is in [APERTURE-LICENSE](APERTURE-LICENSE) and CineK's is in [LICENSE.md](../LICENSE.md).

## Source version

CineK is based on Aperture commit [`3beb278`](https://github.com/XDanfr/Aperture/commit/3beb278) from 2026-09-25 (`v0.5.0-pre-alpha`). It was added on 2026-09-29 as a source snapshot, so CineK's Git history does not include Aperture's commits. The base commit was identified later by comparing the files with Aperture's history.

To see every change to the app module, run this from a CineK clone:

```sh
git fetch https://github.com/XDanfr/Aperture.git master
git diff 3beb278:app HEAD:android/app
```

The code keeps its `me.xdan.aperture` package and many Aperture class names, which makes its origin clear and comparisons easier.

## What comes from Aperture

- Library scanning, filename parsing, TMDB matching, and the media database
- Home, Movies, Shows, My List, Search, title details, and Settings
- TV navigation and focus handling
- The library player, including its engine, quick menu, seek previews, and subtitle appearance
- OpenSubtitles integration
- Ambient mode
- The theme system, design tokens, and expressive components

## What CineK changed

**Removed**

- Sponsor prompts, sponsor verification, and the GitHub Sponsors link
- The in-app updater, which installed Aperture's releases
- Aperture's launch animation, logo, icons, and banner
- First-run onboarding and the tutorial. Their screens are still in the source, but CineK does not show them.
- The all-files access permission

**Changed**

- CineK name, logo, icons, and TV banner, with a gold-on-charcoal theme replacing Aperture Purple
- Android phone support: touch controls, player gestures, and landscape orientation
- A library access prompt, and a Home screen that explains why the library is empty
- Automatic playback of the next episode, with an Up next card
- Subtitle encoding, HD artwork, and hide Continue Watching settings
- Genres, runtime, and cast in title details
- Release year handling in show filenames and TMDB matching, and more video file types
- Application ID `com.sasami.cinek.experimental`

**Added**

- **Discover:** TMDB browsing and search, streaming source lookup, and provider web playback (`data/discover`, `data/sources`, `data/remoteplayback`, `ui/screen/discover`, `ui/screen/sources`)
- **Live TV:** M3U playlists and channel playback (`data/live`, `ui/screen/live`)
- **Open:** playback of files and network streams from outside the library (`ui/screen/open`, `ui/screen/player/ExternalPlayerScreen.kt`)
- **Touch wrappers** for the TV controls (`ui/component/touch`)

## Modified files

Each of these files starts with a header listing its changes and their dates. The dates are those of the CineK commits that contain the changes. Paths are relative to `android/`. Source folders such as `data/`, `di/`, and `ui/` are inside `app/src/main/java/me/xdan/aperture/`.

| Folder | File | Modified |
| --- | --- | --- |
| Package root | `CineKActivity.kt` (was `MainActivity.kt`) | 2026-09-29, 2026-10-24 |
|  | `CineKApp.kt` (was `ApertureApp.kt`) | 2026-09-29 |
| `data/local/` | `AppDatabase.kt` | 2026-09-29, 2026-10-24 |
| `data/remote/api/` | `OpenSubtitlesApi.kt` | 2026-09-29 |
|  | `TmdbApi.kt` | 2026-10-24, 2026-12-18 |
| `data/repository/` | `MediaRepositoryImpl.kt` | 2026-09-29, 2026-10-24 |
|  | `UserPreferencesRepositoryImpl.kt` | 2026-09-29, 2026-10-24 |
| `data/subtitles/` | `OpenSubtitlesSessionManager.kt` | 2026-09-29 |
| `di/` | `DatabaseModule.kt` | 2026-10-24 |
|  | `NetworkModule.kt` | 2026-10-24 |
| `domain/repository/` | `UserPreferencesRepository.kt` | 2026-10-24 |
| `ui/` | `MainViewModel.kt` | 2026-09-29, 2026-10-24 |
| `ui/artwork/` | `ArtworkAccent.kt` | 2026-09-29 |
| `ui/component/` | `ArtworkFallback.kt` | 2026-09-29 |
|  | `CineKBrandMark.kt` (was `ApertureBrandMark.kt`) | 2026-09-29 |
|  | `MediaCard.kt` | 2026-10-24 |
|  | `MediaContextMenu.kt` | 2026-10-24 |
| `ui/component/expressive/` | `ExpressiveSlider.kt` | 2026-10-24 |
| `ui/navigation/` | `Destination.kt` | 2026-10-24, 2026-11-15 |
|  | `NavGraph.kt` | 2026-09-29, 2026-10-24, 2026-11-15 |
| `ui/screen/ambient/` | `AmbientMode.kt` | 2026-09-29, 2026-10-24 |
| `ui/screen/details/` | `MediaDetailsModal.kt` | 2026-10-24 |
|  | `MediaDetailsViewModel.kt` | 2026-10-24 |
| `ui/screen/home/` | `HomeScreen.kt` | 2026-09-29, 2026-10-24 |
|  | `HomeViewModel.kt` | 2026-09-29, 2026-10-24 |
| `ui/screen/onboarding/` | `AppTutorial.kt` | 2026-09-29, 2026-10-24 |
|  | `OnboardingScreen.kt` | 2026-09-29, 2026-10-24 |
| `ui/screen/player/` | `ClassicPlayerOsd.kt` | 2026-10-24 |
|  | `PlayerScreen.kt` | 2026-10-24 |
|  | `PlayerViewModel.kt` | 2026-09-29, 2026-10-24 |
|  | `QuickMenuPages.kt` | 2026-10-24 |
| `ui/screen/search/` | `SearchScreen.kt` | 2026-10-24 |
| `ui/screen/settings/` | `AmbientSettingsDialog.kt` | 2026-09-29, 2026-10-24 |
|  | `SettingsQrCodes.kt` | 2026-09-29, 2026-10-24 |
|  | `SettingsScreen.kt` | 2026-09-29, 2026-10-24 |
|  | `SettingsViewModel.kt` | 2026-09-29, 2026-10-24 |
|  | `SubtitleAppearanceDialog.kt` | 2026-10-24 |
| `ui/theme/` | `Color.kt` | 2026-09-29 |
|  | `ExpressiveComponentPreview.kt` | 2026-10-24 |
|  | `Theme.kt` | 2026-09-29, 2026-10-24 |
|  | `TokenPreview.kt` | 2026-09-29 |
| `util/` | `FilenameParser.kt` | 2026-09-29, 2026-10-24 |
|  | `MediaScanner.kt` | 2026-10-24 |
| `android/` | `gradle.properties` | 2026-09-29 |
|  | `local.properties.example` | 2026-09-29, 2026-10-24 |
|  | `settings.gradle.kts` | 2026-09-29 |
| `app/` | `build.gradle.kts` | 2026-09-29, 2026-10-24, 2026-11-11, 2026-11-15, 2026-12-18 |
| `app/src/main/` | `AndroidManifest.xml` | 2026-09-29, 2026-10-24 |
| `app/src/main/res/values/` | `ic_launcher_background.xml` | 2026-09-29 |
|  | `strings.xml` | 2026-09-29 |
|  | `themes.xml` | 2026-09-29 |
| `app/src/test/java/me/xdan/aperture/` | `FilenameParserTest.kt` | 2026-10-24 |
| `gradle/` | `libs.versions.toml` | 2026-10-24, 2026-12-18 |

Launcher icons and banners were replaced with CineK artwork.

## Unmodified files

These files are the same as in Aperture `3beb278`, so they have no header.

| Folder | Files |
| --- | --- |
| `data/artwork/` | `ArtworkPrefetcher.kt` |
| `data/local/dao/` | `MediaDao.kt`, `PlaybackProgressDao.kt` |
| `data/local/entity/` | `MediaEntity.kt`, `PlaybackProgressEntity.kt` |
| `data/remote/dto/` | `TmdbSearchResponse.kt` |
| `di/` | `PlayerModule.kt`, `RepositoryModule.kt` |
| `domain/model/` | `AmbientSettings.kt` |
| `domain/repository/` | `LibraryPreparationProgress.kt`, `MediaRepository.kt` |
| `ui/component/` | `ClickPhysics.kt`, `FocusGlow.kt`, `FocusMemory.kt` |
| `ui/component/expressive/` | `ExpressiveLoadingIndicator.kt`, `ExpressiveProgressIndicator.kt`, `ExpressiveToggle.kt`, `ExpressiveWavyProgressIndicator.kt` |
| `ui/screen/actions/` | `MediaActionsViewModel.kt` |
| `ui/screen/ambient/` | `AmbientViewModel.kt` |
| `ui/screen/library/` | `LibraryViewModel.kt`, `MoviesScreen.kt`, `ShowsScreen.kt` |
| `ui/screen/mylist/` | `MyListScreen.kt`, `MyListViewModel.kt` |
| `ui/screen/player/` | `ExoPlayerEngine.kt`, `PlayerEngine.kt`, `PlayerEngineFactory.kt`, `PlayerEngineManager.kt`, `PreviewFrameLoader.kt`, `QuickMenuNavigation.kt` |
| `ui/screen/search/` | `SearchViewModel.kt` |
| `ui/theme/` | `Type.kt` |
| `ui/theme/tokens/` | `ApertureTokens.kt`, `Colors.kt`, `Elevation.kt`, `Motion.kt`, `Shapes.kt`, `Spacing.kt`, `Typography.kt` |
| `util/` | `BackdropArtwork.kt` |
| `android/` | `build.gradle.kts` |
| `app/` | `proguard-rules.pro` |
| `app/src/main/keepRules/` | `rules.keep` |
| `app/src/main/res/mipmap-anydpi-v26/` | `ic_launcher.xml`, `ic_launcher_round.xml` |
| `app/src/main/res/xml/` | `backup_rules.xml`, `data_extraction_rules.xml` |
| `app/src/test/java/me/xdan/aperture/` | `ExampleUnitTest.kt` |
| `app/src/test/java/me/xdan/aperture/ui/screen/home/` | `ContinueWatchingTest.kt` |

The font `app/src/main/res/font/outfit_semibold.ttf` also came with Aperture, unchanged.
