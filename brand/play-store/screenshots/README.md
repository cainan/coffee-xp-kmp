# English phone screenshots

Upload these four PNGs in order:

1. `01-journal-1440x2560.png` — Your coffee. Your story.
2. `02-brew-1440x2560.png` — Keep the recipe. Repeat the joy.
3. `03-tasting-1440x2560.png` — Remember every tasting note.
4. `04-coffee-1440x2560.png` — Get to know your coffee.

Each image is an opaque 1440 × 2560 PNG (9:16), under 8 MB. `preview.png` is a contact sheet for review, not an upload asset. The files in `raw/` are original emulator captures, displayed without changing the interface in the final compositions.

The capture app uses a separate package, `com.cso.coffeexp.storecapture`. Its sample coffees and roaster names are demonstration data. Production source code and the production journal are not modified by this workflow.

Build the capture APK:

```powershell
.\gradlew.bat --offline --no-configuration-cache -I tools/play-store-capture.init.gradle :androidApp:assembleDebug
```

Install `androidApp/build/outputs/apk/debug/androidApp-debug.apk` in the emulator, then launch `com.cso.coffeexp.storecapture/com.cso.coffeexp.MainActivity` once to create its database. `node tools/capture-play-store.cjs seed` populates only this separate package. `node tools/capture-play-store.cjs capture <name>` saves a real screenshot to `raw/`.

Render the marketing frames:

```powershell
javac -d build/play-store-assets tools/GenerateAppIcons.java tools/GeneratePlayStoreAssets.java tools/GeneratePlayStoreScreenshots.java
java '-Djava.awt.headless=true' -cp build/play-store-assets GeneratePlayStoreScreenshots
```
