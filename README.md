# Screen Switch

**A workaround for the original Google Pixel Fold no longer switching between
its inner and outer screens after recent software updates.**

Screen Switch adds a Quick Settings tile that swaps between the inner and outer
screen with one tap, so the phone stays usable while automatic switching is
broken.

- One tap: inner screen ⇄ outer screen
- The tile shows which screen is on (highlighted = outer screen)
- No root, no Shizuku, no computer, no permissions, no ads, no network access
- No app screen to deal with: the launcher icon just offers to add the tile

## The problem

Since the spring 2026 updates (Android 16 April/May patches, and continuing
on Android 17), many owners of the **original Pixel Fold** (2023, codename
`felix`) report that the phone stops switching screens by itself:

- Folding the phone doesn't move anything to the outer screen.
- The outer screen shows the Google logo while booting, then goes black once
  Android has started and stays black.
- The phone is effectively stuck on the inner screen, open or closed.

The Android framework decides which screen to use from the **hinge angle
sensor**. On affected phones that sensor stops delivering readings to
Android, so the system never learns that the phone was folded and never
changes screens. The rest of the phone, including both displays, still works.

Google has not published a fix or explanation yet (see
[Google issue 504375651](https://issuetracker.google.com/issues/504375651) and
[GrapheneOS issue #7565](https://github.com/GrapheneOS/os-issue-tracker/issues/7565)
for reports and logs).

### Check whether your phone has it

With USB debugging enabled, run:

```
adb shell dumpsys device_state | grep mLastHingeAngleSensorEvent
```

(On Windows use `findstr` instead of `grep`.) If it shows
`Hinge Angle (wake-up) : null`, Android isn't receiving hinge readings and
Screen Switch is for you.

## Install

1. Download `ScreenSwitch-v1.0.apk` from the
   [Releases](../../releases/latest) page.
2. Open it on your phone and allow installing from that source when Android asks.
3. Tap the **Screen Switch** app icon. Android asks
   *"Add tile to Quick Settings?"* – tap **Add tile**.

   (Or add it by hand: swipe down twice, tap the pencil / edit icon and drag
   the **Screen** tile into your tiles.)

## Use

Swipe down to Quick Settings and tap the **Screen** tile.

- **Going to the outer screen:** tap the tile, then fold the phone.
- **Going back to the inner screen:** unfold the phone, swipe down on the
  outer screen and tap the tile again.
- **Outer screen black after a restart?** Open the phone, tap the tile on the
  inner screen, then fold it.

Switching is manual: Screen Switch doesn't detect folding by itself. If Google
fixes the hinge sensor in a future update, the app gets out of the way: every
tap first hands control back to the hinge sensor and only overrides it when
the sensor doesn't put the phone on the screen you asked for.

## How it works

Android's device-state service decides which screen is active
(`CLOSED` → outer screen, `OPENED` → inner screen). Normally the hinge sensor
drives it; Screen Switch sets it directly through the `cmd device_state` shell
command, which a regular app is allowed to run on the Pixel Fold:

| Command                          | Used for                              |
|----------------------------------|---------------------------------------|
| `cmd device_state print-states`  | Find the CLOSED / OPENED state ids    |
| `cmd device_state print-state`   | Read the current state                |
| `cmd device_state state <id>`    | Override the hinge with a given state |
| `cmd device_state state reset`   | Give control back to the hinge        |

You can do the same by hand with `adb shell cmd device_state state 0`
(outer screen) and `adb shell cmd device_state state reset`.

## Troubleshooting

- **"Screen switch failed: …" toast** – your phone doesn't let regular apps
  use `cmd device_state`. [Fold Switcher](https://github.com/eiyooooo/Fold_Switcher)
  can do it through Shizuku.
- **Stuck on one screen** – tap the tile again. Rebooting always clears the
  override.

## Other workarounds

- [Fold Switcher](https://github.com/eiyooooo/Fold_Switcher) – full-featured
  manual switcher (all fold states, tent / half-open, dual screen, Shizuku
  support).
- [fold-fix](https://github.com/grossi/fold-fix) and
  [FoldFix](https://github.com/washington-gif/FoldFix) – try to restore
  *automatic* switching by watching the hall (magnet) sensor instead of the
  hinge sensor. They need an accessibility service or Shizuku and don't
  support half-open positions.

Screen Switch is the minimal option: one tile, nothing running in the
background.

## Build from source

Open the project in Android Studio and run the `app` configuration, or:

```
gradlew assembleDebug
```

Release builds are signed with a key that's not part of this repository; with
no `keystore.properties` file the release APK is built unsigned.

## Acknowledgements

Inspired by [Fold Switcher](https://github.com/eiyooooo/Fold_Switcher) by
eiyooooo (Kaiming Hu), licensed under Apache 2.0. Screen Switch uses the same
`cmd device_state` approach (Fold Switcher's "user mode"), packaged as a
minimal one-tap inner/outer screen toggle.

## License

[Apache License 2.0](LICENSE)
