# Testing — Crypto Glance Spatial

Judge test script. No account, no key, no login needed anywhere.

## Automated tests (run on every change)

```bash
./gradlew testDebugUnitTest
```

JVM unit tests cover the data parsing (CoinGecko `simple/price` JSON):
real prices + 24h change, missing change reported as null (never invented),
missing coin skipped, empty response, unknown coin fallback.
See `app/src/test/.../CoinGeckoParsingTest.kt`.

## Manual test script (PICO Emulator, OS 6 v6.2)

1. **Cold start** on a clean emulator: install `app-debug.apk`
   (`adb install -r app/build/outputs/apk/debug/app-debug.apk`), launch
   "Crypto Glance Spatial". The app opens into the spatial room and the
   prices panel loads live BTC/ETH prices within ~10 s.
2. **Live data**: prices match CoinGecko within the 60 s refresh window;
   each row shows the 24h change; the footer names the source (CoinGecko)
   and the as-of time.
3. **Refresh**: tap the panel — prices refresh immediately.
4. **Offline**: turn on airplane mode in the emulator, tap to refresh —
   the panel keeps the last good prices, labelled "Stale data", plus
   "Unavailable — <reason>". No crash, no blank panel. Turn airplane mode
   off and refresh — live data returns.
5. **Soak (later milestones)**: 30 minutes running, no crash, no frozen panel.

## What cannot be tested here

True hand-tracking feel, headset comfort, real-world passthrough — the app
deliberately uses only gaze + controller input, which the emulator
emulates. Nothing in the app needs a headset to verify.
