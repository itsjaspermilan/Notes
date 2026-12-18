# Notes

A minimal, offline Android notes app built with Kotlin and Jetpack Compose.

## Features

- Create, edit, and delete plain-text notes (optional title, body)
- Pin notes; pinned notes appear first in a "Pinned" section
- Search across note titles and bodies (case-insensitive)
- Autosave while typing (500 ms debounce) and on leaving the editor
- Undo for deletions via snackbar
- Two-column staggered grid; notes sorted by pinned, then most recently edited
- Material 3 Expressive theme with dynamic color, light/dark following the system
- Edge-to-edge UI

## How to use

- **Create:** tap the "+" button. The title field is focused; press Next to jump to the body.
- **Edit:** tap a note card. Changes save automatically; Back or the arrow saves and returns to the list.
- **Pin/unpin:** tap the star on a card, or the star in the editor toolbar.
- **Delete:** long-press a card, or tap the trash icon in the editor. A snackbar offers "Undo".
- **Search:** tap the magnifier in the header, type a query, and the list filters live. Close the search field or press Back to clear it.
- **Empty notes:** a note with both title and body blank is discarded automatically.

## Data storage

Notes are stored locally on the device as a JSON array in a private `SharedPreferences` file named `notes` (key `notes`). Each note holds an id, title, body, pinned flag, and last-edited timestamp. Pinning alone does not change the edited time. Nothing is sent over the network, and `allowBackup` is disabled, so notes are not included in Android backups.

## Permissions

None. The app declares no permissions in its manifest.

## Build & install

Requirements: JDK 17+ and the Android SDK (compileSdk 37). minSdk is 31 (Android 12). The build is limited to the `arm64-v8a` ABI.

```sh
./gradlew assembleDebug   # APK: app/build/outputs/apk/debug/
./gradlew installDebug    # install on a connected device or emulator
```

## Project structure

```
app/src/main/
  AndroidManifest.xml
  kotlin/dev/notes/
    MainActivity.kt   # Activity, theme, note list, note cards, editor UI
    NoteStore.kt      # Note data class and SharedPreferences-backed store
  res/                # launcher icons and theme
```
