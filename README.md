# MAYA KEYBOARD — Android source project

A native Android Input Method Editor (IME) starter project branded with the supplied MAYA KEYBOARD logo.

## Included in this first source build
- Android keyboard service (IME), selectable in Android Settings.
- English QWERTY and Amharic Ethiopic character layouts, with a layout-page toggle for additional fidel.
- Number/symbol panel, emoji browser, tap-to-insert, and a ten-item favorites row (long-press an emoji to save it).
- 2,143 emoji symbols and common sequences in the included catalog, with category filters, pagination, and a ten-item favorites row. Emoji appearance depends on the emoji font installed on the phone; newer symbols may look different on older Android devices.
- 105 themes: 15 illustrated Nature wallpapers, 15 original generic sports-car wallpapers, 15 original fictional football-player wallpapers, and 60 extra color themes.
- Theme selection, keyboard font size, and key height are saved locally on the device.
- No INTERNET permission and no analytics or network transmission are included in this starter project.

## Open and build
1. Install Android Studio on a computer and open this `MayaKeyboardAndroid` folder.
2. Let Android Studio install the Android SDK Platform 35 and the Android Gradle Plugin dependencies.
3. Choose **Build > Build APK(s)**.
4. Install the debug APK on an Android 6.0 (API 23) or newer phone.

This environment did not contain Android SDK/Gradle, so an APK has not been compiled or device-tested here. The delivered artifact is the editable Android Studio source project.

## Enable the keyboard on a phone
1. Open MAYA KEYBOARD.
2. Tap **Enable keyboard** and enable MAYA KEYBOARD in Android settings.
3. Return to the app and tap **Choose keyboard**.
4. Select MAYA KEYBOARD from the system keyboard picker.

## GitHub
Create a repository named `MayaKeyboard`, then upload the contents of this folder. The `.gitignore` excludes local build output and IDE-specific files. The GitHub connector still needs to be connected in ChatGPT before I can publish files directly to your account.

## Notes for the next development pass
- Amharic layout is an initial direct-Ge'ez character layout, not a full predictive phonetic/Ge'ez transliteration engine.
- The 15 Football fan themes use original, fictional football-player artwork and names as fan-style labels; they are not official player portraits or club-endorsed artwork.
- The 45 wallpaper images are bundled so those themes work offline. The project does not add filler files merely to inflate the APK; new high-resolution packs can be added as real optional content.

## Automatic APK build with GitHub Actions
A workflow is included at `.github/workflows/build-android.yml`. After the source is pushed to GitHub, open the repository's **Actions** tab and download the `maya-keyboard-debug-apk` artifact from a successful run. This produces a debug APK for testing; a signed release build is a separate step.
