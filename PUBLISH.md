# Publishing Open Charade

## One-time setup

1. Open [Settings → Pages](https://github.com/TyranitarTar/Open-Charade/settings/pages).
2. Choose **Deploy from a branch**, select **main** and **/docs**, then **Save**.
3. Check [the site](https://tyranitartar.github.io/Open-Charade/) after the Pages deployment finishes.

The app reads [latest.json](https://raw.githubusercontent.com/TyranitarTar/Open-Charade/main/docs/latest.json) directly. Enabling Pages is optional for in-app updates.

## Next update

1. Increase versionCode and versionName in AndroidManifest.xml. Use a numeric version like 1.4 or 1.4.1. Update the version shown in Main.java, assets/history.txt, Check.java and CHANGELOG.md.
2. Run ./build.ps1 with the original local signing key. Keep a secure backup outside Git. Check the SHA-256 certificate fingerprint against the prior APK with apksigner verify --print-certs. The original signer fingerprint is 50bcbbb82ce5410527905690fb3d1d728062608626c7a36fa87c68a27ddec51a.
3. Test on a phone, including upgrade over the previous version, both tilt directions, pause and offline play.
4. Copy the signed APK to docs/OpenCharade-VERSION.apk. Update docs/latest.json with version, da, en, fr and the APK SHA-256 file digest. Update links in README.md and docs/index.html. Publish these changes together to main. Do not replace an old version with a different binary.
5. Check the public APK digest and test **Version history → Check for updates** from an earlier installation. The app checks the package ID, version name, increasing version code and installed signer before offering installation.

[GitHub Pages configuration guide](https://docs.github.com/en/pages/getting-started-with-github-pages/configuring-a-publishing-source-for-your-github-pages-site)
