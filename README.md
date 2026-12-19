# Dexter Bot

**Dexter Bot** is an offline-first Android automation bot. It turns supported natural-language requests into local Android workflows that can be reviewed, saved, run and inspected.

## Download

Installable APKs are published under **GitHub Releases** after a version tag is pushed.

- Latest release: `https://github.com/Black7i77/Dexter-Bot/releases/latest`
- Website source: [`website/`](website/)

## v0.1.1 features

- Offline rule-based natural-language automation builder
- Visual workflow preview
- Manual **Run now** workflows
- Charger connected/disconnected triggers
- Daily time trigger
- Battery-threshold trigger via WorkManager
- Notifications
- Vibrate action
- Media volume action
- Wi-Fi, Bluetooth and battery-saver settings actions
- Enable/disable and delete saved automations
- Persistent run history
- Automation restoration after reboot
- **No INTERNET permission**

## Android limitations

Modern Android restricts normal apps from silently changing some protected settings or opening UI from the background. Dexter Bot handles those restrictions explicitly rather than claiming an action happened when Android blocked it.

Battery threshold monitoring uses WorkManager, whose periodic scheduling is approximate and has a minimum interval around 15 minutes.

## Build locally

Requirements:

- Android SDK 36
- JDK 21 (17 also works for the Android toolchain used here)
- Gradle 9.6.0

```bash
printf 'sdk.dir=/home/YOUR_USER/Android/Sdk\n' > local.properties
./build.sh :app:testDebugUnitTest :app:assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Create a release

GitHub Actions builds `Dexter-Bot.apk` when a version tag is pushed:

```bash
git tag v0.1.1
git push origin v0.1.1
```

The website's download button points to the latest GitHub Release asset named `Dexter-Bot.apk`.

## Website / Cloudflare Pages

The static site is in `website/`.

For Cloudflare Pages:

- Framework preset: **None**
- Build command: leave empty
- Build output directory: `website`

If the GitHub repository name changes, edit `website/config.js`.

## Package

`com.black7i77.dexterbot`

## License

Original code and documentation are [source-available under the Dexter-Bot Non-Commercial Licence 1.0](LICENSE). Free personal and educational use, modification and sharing are permitted for non-commercial purposes with attribution. Commercial use, including resale and internal business use, requires prior written permission. Third-party terms and earlier grants remain in force. [Previous licence](https://github.com/Black7i77/Dexter-Bot/blob/e5cd6b85a56e20e9158946b4a76de988f4519709/LICENSE).
