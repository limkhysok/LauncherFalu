<div align="center">

# LauncherFalu

**A minimal, ad-free Android home screen with a warm lit "F", made for LDPlayer and Android phones.**

<img src="screenshots/Screenshot.png" width="320" alt="LauncherFalu home screen: two columns of apps with icons over a warm lit F on black" />

</div>

---

## What is LauncherFalu?

LauncherFalu is a personal fork of [Slate - Minimal Android Launcher](https://github.com/roufsyed/Slate-Minimal-Launcher) by **roufsyed**, redesigned to replace LDPlayer's built-in launcher (which shows game ads on the home screen) with something calm, fast and clean.

No ads. No tracking. No network access. Just your apps.

## What's new compared to Slate

- **Warm lit "F" background:** a soft, cream "F" with a gold light spread and dark edges, drawn once by a custom `LitLetterView` (no animation, so it costs no extra battery).
- **Two-column app grid:** apps fill the left column top to bottom, then the right column, with every name left-aligned.
- **App icons:** each app shows its own original icon next to its name, cached after the first draw so scrolling stays smooth.
- **Simple, readable text:** every app name is white and the same size (18sp).
- **One-tap setup:** the welcome screen is reduced to the logo, the name and a single **Set as default launcher** button.
- **New name and icon:** `com.limkhi.launcherfalu`, with an adaptive icon (and a monochrome version for themed icons).
- **Modern build:** Android Gradle Plugin 9.3, Gradle 9.8, Java 17, built-in Kotlin, zero build warnings.
- **Small:** the release APK is about 2.8 MB.

Everything else from Slate still works: swipe gestures, search, hidden apps with a PIN, quick toggles, folders, notification highlight and settings backup.

## Roadmap

- [ ] **Recent** sorting (most recently opened apps first), as the default view
- [ ] A small sort dropdown on the top right: **Recent / A–Z**
- [ ] A gold notification dot on app icons

## Build it yourself

**Requirements:** Android Studio with support for AGP 9.3, and JDK 17 or newer.

```bash
git clone https://github.com/<your-username>/LauncherFalu.git
```

1. Open the project in Android Studio and let Gradle sync.
2. Choose the **release** build variant (*View → Tool Windows → Build Variants*) for the small optimised APK, or **debug** while developing.
3. Click **Run** with your device or LDPlayer selected, or build the APK and install it:

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

Without a `keystore.properties` file, release builds are signed with the debug key so they install directly for testing. Add your own keystore before publishing anywhere.

## Using it on LDPlayer

1. Install LauncherFalu and tap **Set as default launcher**.
2. Optional: remove LDPlayer's ad store for your user:

```bash
adb shell pm uninstall --user 0 com.android.ld.appstore
```

## Privacy

LauncherFalu does not collect, transmit or share any data. There is no analytics, no crash reporting and no network activity. All settings stay on the device. The permissions are the same as Slate's; see [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for details.

## Credits and license

- Original project: [Slate - Minimal Android Launcher](https://github.com/roufsyed/Slate-Minimal-Launcher) by roufsyed.
- LauncherFalu changes by Limkhi.

Released under the MIT License, the same as Slate. See [LICENSE](LICENSE).
