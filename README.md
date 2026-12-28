# Open Charade

A free, offline charades game for Android 8+. One player holds the screen facing out at their forehead while everyone else gives clues. Tilt the screen down for correct and up to pass. Return to your neutral angle between answers.

**[Download Open Charade 1.6](https://raw.githubusercontent.com/TyranitarTar/Open-Charade/main/docs/OpenCharade-1.6.apk)** · [Version history](CHANGELOG.md)

- 3,000 cards in English, Danish and French, across 12 classics and 33 themed decks, with a shuffle mode
- 5–3600 second rounds, optional sound and button controls
- Light (15°), Normal (25°) and Firm (40°) tilt presets
- Independent angles from 10° to 60° for correct and pass. Choose a category, open **Tilt sensitivity**, select **Custom**, then **Test tilt** and **Save**.

Swipe right on the category screen or tap ☰. Open **Settings → Tilt sensitivity → Calibrate neutral**. Hold the phone at your forehead and keep still after the countdown. Your natural angle (up to 25° either way) becomes neutral. Test and save. To undo, select **Reset to vertical** and save.

Select Disney films or Marvel films to choose a film group. The titles are provided as text prompts. This independent game is not affiliated with the studios.

## Custom shuffle and score correction

Tap **Custom shuffle** on the home screen and select the categories you want. The counter shows how many unseen cards are left. Tap **Continue** to remember the selection on this device. Choose **Edit mix** to change it, or use **Shuffle all** for the entire library.

Tap any answered card in the round recap to switch between correct and pass. The total changes immediately. Tap again to undo. Correcting a result keeps the card out of circulation for this session.

## Decks

The eight themed folders cover Film & TV, Fantasy & sci-fi, Gaming, Arts & culture, Geography, Nature & science, Medicine, and Party & hobbies. The six medicine decks cover cardiology, echocardiography, anatomy, bones, oncology and medical specialties. These are vocabulary prompts for a game.

## Sessions and orientation

The 12 classics include Countries and Feelings. Open a themed folder for the other 33 categories. Menus and results use portrait. Countdown, gameplay, pause, tilt practice and calibration use fixed landscape so steep tilts cannot flip the game.

Each card counts as seen as soon as it appears, including passes and unfinished cards. This applies across languages, film groups and shuffle. The app saves the session on the phone across restarts. A round ends if the deck runs out. Swipe right from the home screen and tap **New session** to make every card available again.

In **Settings**, choose a light or dark theme, sound and optional vibration. High five is the Android launcher icon. The five icon choices in Settings change the main menu logo.
## Installation and updates

Version 1.6 replaces Tilt Party on devices using the same signing certificate. Install this APK manually once. Subsequent versions can be checked from **Version history → Check for updates**. Android asks before installation. If an update fails signature verification, do not uninstall the existing app to bypass the warning.

Games and preferences stay on your phone. The app contacts GitHub only for user-requested updates. No ads or analytics. This is a direct-download build signed with the project's original local test key. It has not been tested on every device.

## Build and test

On Windows with PowerShell 7.4+, extract JDK 17 into `.tools/jdk-17*`, Android SDK platform 35 into `.tools/android-35` and Windows Android build tools 35.0.0 into `.tools/android-15`. Run `./build.ps1`. The script compiles the Java sources, packages and signs OpenCharade.apk, verifies its signature and runs Check.java. A new checkout generates its own development key and cannot sign updates for existing installations.

Card rows in assets/cards.txt and assets/extra.txt are Danish, English and French separated by |. Category headers have an extra leading symbol. The included artwork can be regenerated with Node.js and sharp via art.cjs and icons.cjs. Fredoka is distributed under [its bundled font license](assets/OFL.txt).

## Publishing

Serve the docs directory from main using GitHub Pages. See [the publishing guide](PUBLISH.md). Only distribute builds signed with the original certificate for this package. Never commit keystores, SDKs or local credentials.




