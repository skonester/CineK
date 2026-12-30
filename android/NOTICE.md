# Attribution and changes

CineK for Android includes modified versions of two GPLv3 projects: [Aperture](#aperture), which the app is based on, and [AeroTube](#aerotube), which its YouTube section is based on.

# Aperture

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

- **Discover:** TMDB browsing and search, streaming source lookup, and provider web playback with a remote-controlled pointer on TV (`data/discover`, `data/sources`, `data/remoteplayback`, `ui/screen/discover`, `ui/screen/sources`)
- **Live TV:** M3U playlists and channel playback (`data/live`, `ui/screen/live`)
- **Open:** playback of files and network streams from outside the library (`ui/screen/open`, `ui/screen/player/ExternalPlayerScreen.kt`)
- **Touch wrappers** for the TV controls (`ui/component/touch`)
- **YouTube:** a drawer item that opens the [AeroTube](#aerotube) module

## Modified files

Each of these files starts with a header listing its changes and their dates. The dates are those of the CineK commits that contain the changes. Paths are relative to `android/`. Source folders such as `data/`, `di/`, and `ui/` are inside `app/src/main/java/me/xdan/aperture/`.

| Folder | File | Modified |
| --- | --- | --- |
| Package root | `CineKActivity.kt` (was `MainActivity.kt`) | 2026-09-29, 2026-10-24, 2026-12-30 |
|  | `CineKApp.kt` (was `ApertureApp.kt`) | 2026-09-29, 2026-12-30 |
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
|  | `NavGraph.kt` | 2026-09-29, 2026-10-24, 2026-11-15, 2026-12-30 |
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
| `android/` | `build.gradle.kts` | 2026-12-30 |
|  | `gradle.properties` | 2026-09-29 |
|  | `local.properties.example` | 2026-09-29, 2026-10-24 |
|  | `settings.gradle.kts` | 2026-09-29, 2026-12-30 |
| `app/` | `build.gradle.kts` | 2026-09-29, 2026-10-24, 2026-11-11, 2026-11-15, 2026-12-18, 2026-12-30 |
| `app/src/main/` | `AndroidManifest.xml` | 2026-09-29, 2026-10-24 |
| `app/src/main/res/values/` | `ic_launcher_background.xml` | 2026-09-29 |
|  | `strings.xml` | 2026-09-29 |
|  | `themes.xml` | 2026-09-29 |
| `app/src/main/res/xml/` | `backup_rules.xml`, `data_extraction_rules.xml` | 2026-12-30 |
| `app/src/test/java/me/xdan/aperture/` | `FilenameParserTest.kt` | 2026-10-24 |
| `gradle/` | `libs.versions.toml` | 2026-10-24, 2026-12-18, 2026-12-30 |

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
| `app/` | `proguard-rules.pro` |
| `app/src/main/keepRules/` | `rules.keep` |
| `app/src/main/res/mipmap-anydpi-v26/` | `ic_launcher.xml`, `ic_launcher_round.xml` |
| `app/src/test/java/me/xdan/aperture/` | `ExampleUnitTest.kt` |
| `app/src/test/java/me/xdan/aperture/ui/screen/home/` | `ContinueWatchingTest.kt` |

The font `app/src/main/res/font/outfit_semibold.ttf` also came with Aperture, unchanged.

# AeroTube

CineK's YouTube section, in [`android/youtube`](youtube), is a modified version of [AeroTube by shelt33r](https://github.com/shelt33r/AeroTube), a YouTube client licensed under GPLv3. AeroTube is a fork of [Litube by HydeYYHH](https://github.com/HydeYYHH/Litube). It uses [HydeYYHH's fork of MediaServiceCore](https://github.com/HydeYYHH/MediaServiceCore), the YouTube engine from [SmartTube](https://github.com/yuliskov/SmartTube), and credits [NewTube](https://github.com/aleixrodriala/newtube) as an inspiration. Its license text is in [youtube/LICENSE](youtube/LICENSE).

## AeroTube source version

The code comes from AeroTube 4.0.0, commit [`b5437a1`](https://github.com/shelt33r/AeroTube/commit/b5437a19b13d72ca5ff61bf8078df60782bbb124). It was added to CineK and modified on 2026-12-30 as a source snapshot, so CineK's Git history does not include AeroTube's commits. To see every change, run this from a CineK clone:

```sh
git fetch https://github.com/shelt33r/AeroTube.git master
git diff b5437a1:app/src HEAD:android/youtube/src
```

The code keeps its `com.hhst.youtubelite` package and class names.

## What CineK changed in AeroTube

All of these changes were made on 2026-12-30.

**Removed**

- The separate app: its application class, launcher entry and icons, backup rules, and network configuration. It is now a library module inside CineK.
- All translations and the language setting. The section is English only.
- The update check and release links, which pointed to Litube

**Changed**

- CineK name, colors, and mark in place of AeroTube's and Litube's, including file names, reports, and the `Downloads/CineK` folder
- Dark theme by default
- Back from the YouTube home returns to CineK, and playback handling ignores CineK's other screens
- Videos open in full screen on TV, and the remote cannot reach the page hidden behind the player
- Videos use YouTube's HLS stream when the direct links would stop after about a minute with HTTP 403, and wait longer for that stream to open. Both rules come from CineK's sister project Shiira (GPL-3.0).
- Fixed a crash and a blank home page when going back from a video opened through a link

**Added**

- Remote control keys for the player, and a focus outline for pages, dialogs, and menus (`ui/tv`)
- `YouTubeRuntime.kt`, which starts the section from CineK
- Tests for the above. AeroTube's debug fixtures moved into the test sources.

## Modified AeroTube files

Each of these files was modified on 2026-12-30 and, except for the resources, starts with a line saying so. Paths are relative to `android/youtube/src/`. Kotlin folders are inside `java/com/hhst/youtubelite/`.

| Folder | Files |
| --- | --- |
| `main/` | `AndroidManifest.xml` |
| `main/account/domain/` | `AccountModels.kt` |
| `main/cast/` | `CastFailureReport.kt`, `DlnaTransport.kt` |
| `main/data/media/` | `ContentRepositories.kt` |
| `main/diagnostics/` | `ActionFailureReport.kt`, `AppLog.kt`, `DiagnosticArchive.kt`, `PlaybackFailureReport.kt` |
| `main/downloader/io/` | `DownloadFileNames.kt`, `DownloadPublisherImpl.kt` |
| `main/downloader/ui/` | `DownloadActivity.kt`, `DownloadShareActivity.kt`, `DownloadSheetActivity.kt` |
| `main/extension/` | `ExtensionManager.kt`, `PreferenceKeys.kt` |
| `main/gallery/` | `GalleryActivity.kt` |
| `main/home/` | `HomeActivity.kt` |
| `main/player/` | `PlaybackLifecycle.kt` |
| `main/player/datasource/` | `MediaSourceResolver.kt`, `StreamSelection.kt`, `YoutubeHttpDataSource.kt` |
| `main/player/surface/` | `PlayerSurface.kt` |
| `main/settings/` | `SettingsActivity.kt` |
| `main/settings/presentation/` | `SettingsScreen.kt` |
| `main/shorts/` | `ShortsActivity.kt` |
| `main/shorts/data/` | `ShortsMediaPreloader.kt` |
| `main/ui/` | `NativeActivity.kt` |
| `main/ui/about/` | `AboutActivity.kt`, `AboutScreen.kt` |
| `main/ui/extension/` | `SettingsDataScreen.kt` |
| `main/watch/` | `WatchActivity.kt` |
| `main/res/drawable/` | `ic_litube_mark.xml` |
| `main/res/values/` | `strings.xml` |
| `main/res/xml/` | `download_file_paths.xml` |
| `test/extractor/` | `YoutubeMediaRequestsTest.kt` |
| `test/player/datasource/` | `StreamSelectionTest.kt` |

Every other file under `android/youtube/src` is AeroTube's, unchanged, apart from the files listed under **Added**. `android/youtube/build.gradle.kts` was written for CineK from AeroTube's `app/build.gradle.kts`.
