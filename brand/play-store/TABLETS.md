# Tablet store screenshots

Each tablet folder contains four upload images numbered 01–04, a contact sheet (`preview.png`, for review only), and untouched source captures (`raw/`). Upload only the numbered `*-1440x2560.png` files.

Both sets are opaque RGB PNGs at 1440 × 2560 (9:16), below 8 MB per image.

The real Android app was captured using the separate `com.cso.coffeexp.storecapture` installation with sample data. The emulator display was configured separately for each tablet class:

| Folder | Capture resolution | Density | Approximate diagonal | Width in dp |
| --- | --- | --- | --- | --- |
| tablet-7 | 1200 × 1920 | 320 dpi | 7.1 inches | 600 |
| tablet-10 | 1600 × 2560 | 300 dpi | 10.1 inches | 853 |

The marketing frames preserve the capture proportions. The tablet UI is rendered by the app at each profile's actual dp size. These are emulator captures, not physical-device validation.

Set `COFFEEXP_CAPTURE_PROFILE` to `tablet-7` or `tablet-10` when running `node tools/capture-play-store.cjs capture <name>`. Render a set with:

```powershell
java '-Djava.awt.headless=true' -cp build/play-store-assets GeneratePlayStoreScreenshots tablet-7
java '-Djava.awt.headless=true' -cp build/play-store-assets GeneratePlayStoreScreenshots tablet-10
```

Archives `tablet-7-screenshots-en.zip` and `tablet-10-screenshots-en.zip` contain only the four respective upload assets.
