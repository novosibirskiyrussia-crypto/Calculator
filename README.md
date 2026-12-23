<h1 align="center">Material Calculator</h1>

<p align="center">
  A beautiful native Android calculator built with <b>Kotlin</b> + <b>Jetpack Compose</b> + <b>Material 3</b>.<br/>
  Material You dynamic color, Nothing design, a "Liquid Glass" mode, and a full scientific engine — no WebView, no HTML.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.4.20-7F52FF?logo=kotlin&logoColor=white"/>
  <img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.06.01-4285F4?logo=jetpackcompose&logoColor=white"/>
  <img src="https://img.shields.io/badge/Material%203-You-6750A4"/>
  <img src="https://img.shields.io/badge/minSDK-26-green"/>
  <img src="https://img.shields.io/badge/license-GPL%203.0-blue"/>
</p>

<p align="center">
  <img src="screenshots/main.png" width="280"/>
</p>

## ✨ Features

- 🎨 **Material You 3** — dynamic color from your wallpaper (Android 12+)
- 🖤 **Nothing Design** — monochrome black & white theme inspired by Nothing Phone
- 🫧 **Liquid Glass** — Kyant0 Backdrop buttons + PrismalAGSL liquid bottom tabs
- 🧠 **Scientific mode** with `2nd` shift: inverse trig, `eˣ`, `10ˣ`
- π, e, √, x², xʸ, n!, 1/x, %, brackets, implicit multiplication (`2π`, `3(4+1)`)
- 📐 **DEG / RAD** toggle
- ⚡ **Live result preview** as you type
- 🕘 **Persistent calculation history** with one-tap reuse
- 🗂 **4 tabs** — Calculator / History / Settings / About with animated transitions
- ℹ️ **About tab** — license, author, Telegram channel and source code links
- 🌍 **3 languages** — EN / RU / UA, instant switching
- 🌗 Light / dark / auto theme + 8 custom accent colors
- 🌀 Spring animations + tab transitions
- ⌨️ Hardware keyboard support
- 💾 Persistent settings via DataStore
- 🧮 Pure-Kotlin recursive-descent expression engine (no `eval`, no WebView)

## 🛠 Tech stack

| | |
|---|---|
| Language | Kotlin 2.4.20 |
| UI | Jetpack Compose (BOM 2026.06.01) + Material 3 |
| State | ViewModel + StateFlow |
| Storage | DataStore Preferences |
| Async | Kotlin Coroutines / Flow |
| SDK | min 26 · target 37 |

### PrismalAGSL

The `Prismal/` directory is an Android-only local module based on [PrismalAGSL](https://github.com/styropyr0/PrismalAGSL) (MIT license). It provides the liquid-glass bottom tabs without requiring JitPack.

## 🔨 Build

> Built entirely from the command line — **no Android Studio required.**

**Requirements:** JDK 17, Android SDK (`platforms;android-37`, `build-tools;37.0.0`).

```bash
git clone https://github.com/novosibirskiyrussia-crypto/Calculator.git
cd MaterialCalculator

# point Gradle at your SDK
echo "sdk.dir=/path/to/Android/sdk" > local.properties   # Windows: sdk.dir=C\\:\\\\Android\\\\sdk

./gradlew assembleDebug        # Windows: gradlew.bat assembleDebug

-----------

## 📜 License

Licensed under the **GNU General Public License v3.0** (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    https://www.gnu.org/licenses/gpl-3.0.txt

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.

Copyright 2026 dart
