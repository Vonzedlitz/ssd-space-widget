# SSD Space — Android storage widget

A minimal Android home-screen widget that shows how much storage is free on your
phone. No permissions, no internet, no ads — it just reads `StatFs` and draws it.

- White text and bar on a dark translucent backdrop (readable on any wallpaper)
- Bar turns **red when less than 10% of storage is free**
- Refreshes every 30 minutes (Android's minimum for background widget updates)
  and instantly on tap
- Requires Android 8.0+ (min SDK 26)

## Install

Download `SSD-Space-widget.apk` (from the releases page or this repo), copy it to
your phone, tap it, and allow installing from your file manager when prompted.
Then long-press your home screen → Widgets → **SSD Space**.

## Build

The build needs no Gradle — just the Android SDK command-line tools
(`platforms;android-34`, `build-tools;34.0.0`) and a JDK 17+:

```sh
export ANDROID_HOME=~/android-sdk
./build.sh
```

Output: `SSD-Space-widget.apk`, signed with a throwaway debug key that is
deliberately **not** committed (`debug.keystore` is gitignored). If you rebuild,
generate your own keystore or copy the existing one in so updates install over
the top cleanly.

## Layout

- `src/dev/mike/ssdwidget/StorageWidget.java` — the whole app: one `AppWidgetProvider`
- `res/layout/widget.xml` — normal (white bar)
- `res/layout/widget_red.xml` — low-storage (red bar), picked at runtime
- `res/xml/widget_info.xml` — widget picker metadata