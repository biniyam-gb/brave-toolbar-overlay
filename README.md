# Brave Toolbar Companion — experimental prototype

An Android accessibility-overlay experiment for Brave Browser on Android. It is **not** a modification of Brave and cannot remove Brave's native toolbar. It draws a separate bar over the bottom of Brave while Brave is foregrounded.

## Current prototype features

- Toggle a predefined set of toolbar actions.
- Reorder enabled actions using Up/Down controls.
- Persist the selected order in app preferences.
- Display an accessibility overlay only for package `com.brave.browser`.
- Attempt to activate matching visible Brave controls through accessibility labels.

## Important limitations

- This is experimental source code. It has not been built or tested on a physical device in this environment.
- Brave's accessible control labels may differ by version, language, screen layout, and configuration. Some buttons may do nothing until aliases are verified on the target phone.
- The overlay covers the native toolbar visually; it does not hide or disable Brave's original controls. It may overlap Android gesture navigation or system insets on some devices.
- The prototype has no drag-and-drop, custom icons, or guaranteed Forward action.
- Search/menu/tab labels can be ambiguous. The service only clicks controls whose accessible text matches its configured aliases, but this still requires real-device testing.
- Android Accessibility permission is powerful. Review the source before enabling it. The service is configured to receive events only from `com.brave.browser` and does not implement network access or data collection.
- The app currently targets Android SDK 35 and requires JDK 17 to build.

## Cloud build with GitHub Actions

The workflow at `.github/workflows/build-apk.yml` builds a debug APK on a GitHub-hosted Linux runner.

1. Upload the contents of this folder to the root of a GitHub repository, including `.github/workflows/build-apk.yml`.
2. Push to `main` or `master`, or manually run **Build companion APK** from the Actions tab.
3. Open the completed workflow run and download the `brave-toolbar-companion-debug-apk` artifact.
4. Extract the artifact ZIP to obtain the APK.

## Install and test

Install the debug APK on your own Android device. Open the app, tap **Open Accessibility settings**, enable **Brave toolbar overlay**, then return to Brave. Disable the service from Android Accessibility settings to stop it.

A successful CI build proves only that the source compiles. It does not prove the overlay aligns correctly or that every Brave button can be activated.
