# Open Charade

A free, offline charades game for Android 8+. One player holds the screen facing out at their forehead while everyone else gives clues. Tilt the screen down for correct and up to pass. Return to vertical between answers.

**[Download Open Charade 1.3](https://raw.githubusercontent.com/TyranitarTar/Open-Charade/main/docs/OpenCharade-1.3.apk)** · [Version history](CHANGELOG.md)

- 600 cards in English, Danish and French, across 20 categories and a mixed deck
- 5–3600 second rounds, optional sound and button controls
- Light (15°), Normal (25°) and Firm (40°) tilt presets
- Independent angles from 10° to 60° for correct and pass. Choose a category, open **Tilt sensitivity**, select **Custom**, then **Test tilt** and **Save**.

## Installation and updates

Version 1.3 replaces Tilt Party on devices using the same signing certificate. Install this APK manually once. Subsequent versions can be checked from **Version history → Check for updates**. Android asks before installation. If an update fails signature verification, do not uninstall the existing app to bypass the warning.

Games and preferences stay on your phone. The app contacts GitHub only for user-requested updates. No ads or analytics. This is a direct-download build signed with the project's original local test key. It has not been tested on every device.

## Build and test

On Windows with PowerShell 7.4+, extract JDK 17 into `.tools/jdk-17*`, Android SDK platform 35 into `.tools/android-35` and Windows Android build tools 35.0.0 into `.tools/android-15`. Run `./build.ps1`. The script compiles the Java sources, packages and signs OpenCharade.apk, verifies its signature and runs Check.java. A new checkout generates its own development key and cannot sign updates for existing installations.

Card rows in assets/cards.txt are Danish, English and French separated by |. Category headers have an extra leading symbol. The included artwork can be regenerated with Node.js and sharp via art.cjs. Fredoka is distributed under [its bundled font license](assets/OFL.txt).

## Publishing

Serve the docs directory from main using GitHub Pages. See [the publishing guide](PUBLISH.md). Only distribute builds signed with the original certificate for this package. Never commit keystores, SDKs or local credentials.
