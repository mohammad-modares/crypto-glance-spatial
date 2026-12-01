# Crypto Glance Spatial

A spatial crypto command center for **PICO OS 6** — live prices, Fear & Greed,
ETF flows, top movers and a Gemini AI brief as floating panels arranged around
the user in 3D space. Built for the **PICO Space Program** (Devpost:
`pico-space-program.devpost.com`), Android track.

- **Entrant:** Mohammad Modares (solo), org `blackatlas`
- **Status:** Phase 1 — scaffold + live prices panel. See `PLAN.md` in
  `~/workspace/hackathons/pico/` for the full plan (not in this repo).
- **Target submission:** Sun 24 Jan 2027 · **Hard deadline: Mon 1 Feb 2027, 23:30 Tehran**
- **License:** MIT

## What it does (Phase 1)

One floating panel in a spatial window: live BTC/ETH prices + 24h change from
the CoinGecko public API, auto-refreshing every 60 s, tap to refresh. The panel
names its source and as-of time on every state. A failed fetch shows
"Unavailable" with the reason and keeps the last good data, clearly labelled
as stale. **No number is ever invented.**

Later milestones add the Fear & Greed panel, ETF flows panel, top movers,
the Gemini AI brief panel, and grab/move/resize with persistent layout.

## Stack (verified 1 Dec 2026)

| Layer | Version |
|---|---|
| Language | Kotlin 2.0.0 |
| Android Gradle Plugin | 8.8.2 (Gradle 8.10.2) |
| compileSdk / targetSdk / minSdk | 35 / 35 / 35 (Android 15 — PICO OS 6) |
| PICO Spatial SDK BOM | 6.2.8 (Maven: `com.pico.spatial:bom`) |
| PICO Spatial Plugin (Android Studio) | 6.2.3 (JetBrains Marketplace, 12 Nov 2026) |
| PICO OS Emulator | OS 6 v6.2 (plugin ↔ OS must share major.minor 6.2) |
| Android Studio | 2026.1.4 recommended (2025.1.x minimum) |
| Networking | OkHttp 4.12.0 + Gson 2.11.0, coroutines 1.8.1 |
| UI | Jetpack Compose via PICO SpatialUI (`DefaultWindowContainer`, `PicoTheme`) |

Data (all free, no keys): CoinGecko public API (prices/movers),
alternative.me (Fear & Greed), Farside Investors (ETF flows — HTML parse,
no CORS problem natively).

## Build

Prerequisites: JDK 17, Android SDK with Platform 35 + Build-Tools 35.0.0.

```bash
export JAVA_HOME=<path-to-jdk-17>
export ANDROID_HOME=<path-to-android-sdk>
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest   # JVM unit tests (data parsing)
```

## Run it on the emulator (user's Windows laptop)

The emulator does **not** run on the build VM (no `/dev/kvm`, 8 GB RAM —
the emulator needs 16 GB minimum). Run the 7 Dec GO/NO-GO gate on the
Windows laptop, in this order:

1. Check the laptop: Windows 10/11 64-bit, **16 GB RAM**, **40 GB free disk**,
   Intel Core i5 or better, NVIDIA GeForce GTX 1060 or better.
2. Install **Android Studio 2026.1.4** (or any 2025.1.x+).
3. Android Studio → Settings → Languages & Frameworks → Android SDK →
   SDK Platforms (Show Package Details): install **Android SDK Platform 35**
   + **Sources for Android 35**.
4. Install the **PICO Spatial Plugin 6.2.3** from the JetBrains Marketplace
   (or the offline .zip).
5. Android Studio → Settings → Languages & Frameworks → **PICO Spatial
   Tools** (Show Package Details): under **PICO OS 6 v6.2**, tick
   **Spatial Editor** and **PICO Emulator**. Plugin and emulator/OS versions
   must share major.minor (6.2.x ↔ v6.2).
6. Device Manager → Add device → Create a **PICO Emulator**; start it.
7. **GO/NO-GO #1 (Mon 7 Dec):** run the official solar-system sample in the
   emulator. If it runs, the gate passes. Then open this project in Android
   Studio and run it on the same emulator — the prices panel should load
   live BTC/ETH prices within ~10 s.
8. Optional: install **PICO CLI 0.5.0** for agent-driven builds/launches.

If the emulator does not boot on the laptop, stop and reassess before
writing more app code — this is the project's top risk (see PLAN.md §10).

## Project structure

```
app/src/main/java/com/blackatlas/cryptoglance/spatial/
├── Main.kt                  # spatial entry: DefaultWindowContainer + PicoTheme
├── app/                     # CryptoGlanceApplication, LaunchActivity (Spatial SDK)
├── data/
│   ├── api/                 # CoinGeckoApi (OkHttp + Gson, no key)
│   ├── model/               # PriceQuote, PricesState
│   └── repo/                # MarketRepository (cache-first, 60 s refresh)
└── ui/
    ├── PricesViewModel.kt   # refresh loop
    └── panels/              # PricesPanel (more panels in later milestones)
docs/AI_USAGE.md             # AI tools/models used (required for the
                             # Agentic Workflow / Frontier Models categories)
TESTING.md                   # judge test script
```

## AI-assisted development

Built with **PICO CLI** + **Rio (Muse Spark)** as the coding agent — this is
the Agentic Workflow story for the submission. See `docs/AI_USAGE.md` for the
tools/models used and what the human did vs the agent. Prompt logs are kept
from day one.
