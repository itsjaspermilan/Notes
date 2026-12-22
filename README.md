# Notes

A minimal, offline Android notes app built with Kotlin and Jetpack Compose.

## Features

- Create, edit, and delete plain-text notes in a single field: the first line is the title, the rest is the body
- Bulleted lists (type `- ` or `* `) and checklists (type `--`); tap a checkbox to tick it
- Star notes to keep them near the top
- Flag notes to post a notification (and a badge on the home screen) until dismissed
- Search across note titles and bodies (case-insensitive)
- Autosave while typing (500 ms debounce) and on leaving the editor
- Undo for deletions via snackbar
- List view grouped into Flagged, Starred, then Others, each sorted by most recently edited
- Material 3 Expressive theme with dynamic color, light/dark following the system
- Edge-to-edge UI

## How to use

- **Create:** tap the "+" button and start typing. The first line becomes the title; press Enter to write the body.
- **Lists:** at the start of a line, `- ` or `* ` starts a bullet and `--` starts a checkbox. Enter continues the list; Enter on an empty item ends it. Tap a checkbox to tick or untick it.
- **Edit:** tap a note card. Changes save automatically; Back or the arrow saves and returns to the list.
- **Star:** tap the star on a note, or in the editor toolbar.
- **Flag:** tap the bell on a note, or in the editor toolbar. A silent notification is posted for the note; tapping it opens the note, and dismissing it unflags the note.
- **Delete:** tap the trash icon in the editor. A snackbar offers "Undo".
- **Search:** tap the magnifier in the header, type a query, and the list filters live. Close the search field or press Back to clear it.
- **Empty notes:** a note with both title and body blank is discarded automatically.

## Data storage

Notes are stored locally on the device as a JSON array in a private `SharedPreferences` file named `notes` (key `notes`). Each note holds an id, title, body, pinned (starred) and flagged flags, and last-edited timestamp. List markers are stored as plain characters (`•`, `☐`, `☑`). Starring or flagging alone does not change the edited time. Nothing is sent over the network, and `allowBackup` is disabled, so notes are not included in Android backups.

## Permissions

`POST_NOTIFICATIONS`, requested the first time you flag a note, so flagged notes can be shown as notifications.

## Build & install

Requirements: JDK 17+ and the Android SDK (compileSdk 37). minSdk is 31 (Android 12). The build is limited to the `arm64-v8a` ABI.

```sh
./gradlew assembleDebug   # APK: app/build/outputs/apk/debug/
./gradlew installDebug    # install on a connected device or emulator
```

### Signing

Android only installs an update if it is signed with the same key as the installed app, so builds look for your own key in `~/Developer/tools/signing.properties`:

```properties
storeFile=/home/you/Developer/tools/local.keystore
storePassword=...
keyAlias=eclipse
keyPassword=...
```

The [Eclipse installer](https://itsjaspermilan.com/eclipse) creates this key the first time it runs. To make one by hand, use `keytool -genkeypair -keystore ~/Developer/tools/local.keystore -alias eclipse -keyalg RSA -keysize 4096 -validity 10000`. If the file is missing, Gradle falls back to the standard Android debug key. No key is stored in this repo, and builds are never signed with anyone else's key. Back your key up: if you lose it, you have to uninstall the apps (which wipes their data) before you can update them.

## Project structure

```
app/src/main/
  AndroidManifest.xml
  kotlin/dev/notes/
    MainActivity.kt     # Activity, theme, note list, editor UI
    NoteStore.kt        # Note data class and SharedPreferences-backed store
    NoteNotifier.kt     # Flagged-note notifications and dismiss receiver
    ListFormatting.kt   # Bullet/checklist shortcuts and editor styling
  res/                # launcher icons and theme
```
