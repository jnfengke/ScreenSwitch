# Screen Switch

A tiny Android app for foldable phones that adds a **Quick Settings tile to swap
between the inner and outer screen with one tap**, without physically folding
or unfolding the phone.

- One tap: inner screen ⇄ outer screen
- The tile shows which screen is on (highlighted = outer screen)
- No root, no Shizuku, no permissions, no ads, no network access
- No app screen to deal with: the launcher icon just offers to add the tile

Developed and tested on a Google Pixel Fold-series phone (Android 13+).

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

- **Phone open** → switches to the outer screen while the phone stays open.
- **Tap again** → back to the inner screen.
- Folding or unfolding the phone afterwards behaves normally again: the app
  always hands control back to the hinge sensor first and only overrides it
  when the hinge position doesn't match the screen you asked for.

## How it works

Android's device-state service decides which screen is active
(`CLOSED` → outer screen, `OPENED` → inner screen). The app talks to it through
the `cmd device_state` shell command, which a normal app is allowed to run on
supported devices:

| Command                          | Used for                              |
|----------------------------------|---------------------------------------|
| `cmd device_state print-states`  | Find the CLOSED / OPENED state ids    |
| `cmd device_state print-state`   | Read the current state                |
| `cmd device_state state <id>`    | Override the hinge with a given state |
| `cmd device_state state reset`   | Give control back to the hinge        |

You can try the same commands yourself with `adb shell`.

## Troubleshooting

- **"Screen switch failed: …" toast** – your phone doesn't let regular apps
  use `cmd device_state`. Some foldables need elevated access for this;
  [Fold Switcher](https://github.com/eiyooooo/Fold_Switcher) supports those
  through Shizuku.
- **Stuck on one screen** – tap the tile again, or fold and unfold the phone.
  Rebooting always clears any override.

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
minimal one-tap inner/outer screen toggle. If you need more fold states
(tent, half-open, dual screen) or Shizuku support, use Fold Switcher.

## License

[Apache License 2.0](LICENSE)
