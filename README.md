# Real Wifi

A lightweight, dependency-free Android Quick Settings tile that actually turns Wi-Fi **off** (instead of just disconnecting) with a tap—no root or Shizuku required.

## Why This App Exists

In Android 17, tapping the built-in Quick Settings Wi-Fi tile only disconnects from the current network instead of turning the Wi-Fi radio off. **Real Wifi** solves this with a minimal, native `TileService` built using only standard Android framework APIs—keeping the app tiny with zero background services and zero standby battery drain.

## How to Use

1. Install **Real Wifi** on your phone (or build and run it via Android Studio).
2. Open the app and tap **Add Quick Settings Tile** to add it directly.
   * *Manual option:* Swipe down twice from the top of your screen, tap the **Edit (pencil)** icon, and drag the **Wi-Fi** tile into your active Quick Settings panel.
3. Tap the tile anytime to toggle the Wi-Fi radio completely on or off.

## How the Workaround Works

Since Android 10 (API 29), Google disabled `WifiManager.setWifiEnabled()` for apps targeting API 29 or higher—it silently returns `false`. However, Android still honors the call for apps targeting API 28 (Android 9).

**Real Wifi** compiles against a modern Android SDK while pinning `targetSdk = 28`. The Quick Settings tile registers a temporary Wi-Fi state listener only while the shade is pulled down (`onStartListening` / `onStopListening`) and unregisters it immediately when closed.

## Limitations

* **Cannot be published on Google Play:** Google Play requires apps to target recent Android API levels, so this app must be built from source or sideloaded.
* **System confirmation popup:** On some Android versions and OEM skins, tapping the tile to turn Wi-Fi **on** triggers a system confirmation dialog (*"Allow Real Wifi to turn on Wi-Fi?"*). Checking **Settings → Apps → Special app access → Wi-Fi control** may reduce prompts on some devices, though some OS builds enforce it regardless.
* **Sideloading warnings:** Installing an API 28 app may trigger a one-time *"This app was built for an older version of Android"* notice. If your device's package installer blocks installation outright, install via ADB using `adb install --bypass-low-target-sdk-block <path-to-apk>`.
* **Future Android updates:** Because this relies on a legacy `targetSdk = 28` carve-out, a future Android or Project Mainline update could disable `setWifiEnabled()` completely.

## Credits

Workaround concept inspired by [j4velin/WiFi-Automatic](https://github.com/j4velin/WiFi-Automatic).