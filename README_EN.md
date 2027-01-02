<div align="center">

<img src="docs/maizi-icon.png" width="128" height="128" alt="Maizi IME" />

# Maizi-IME · 麦子输入法

**One APK for hardware-keyboard phones and ordinary touch Android phones.**

The Chinese UI shows 「麦子输入法」. Other languages show 「MZ IME」. The package id is `mz.ime`.

[中文](README.md) · **English**

[![Latest Release](https://img.shields.io/github/v/release/joei4cm/Maizi-IME?label=Release)](https://github.com/joei4cm/Maizi-IME/releases/latest)
[![License](https://img.shields.io/badge/License-LGPL--2.1--or--later-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-23%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/about/versions)
[![Fork](https://img.shields.io/badge/Fork-izilooong%2FTapFeet-orange)](https://github.com/izilooong/TapFeet)

[Download APK](https://github.com/joei4cm/Maizi-IME/releases/latest) · [User manual](docs/USER_MANUAL.md) · [Changelog](docs/更新内容.txt)

</div>

> **This repository is a fork of [`izilooong/TapFeet`](https://github.com/izilooong/TapFeet).**  
> TapFeet is based on [`fcitx5-android`](https://github.com/fcitx5-android/fcitx5-android). Maizi-IME continues that work with a touch keyboard, Rime schemas, on-device voice input, and everyday typing fixes.

---

## What's New in This Fork

Compared with the current [`izilooong/TapFeet`](https://github.com/izilooong/TapFeet) tree and docs, this fork adds:

| Area | What Maizi-IME has now |
| --- | --- |
| **One APK, two device types** | Hardware-keyboard phones and ordinary touch phones share one APK. Touch phones default to 26-key and can switch to T9. |
| **On-screen keyboard** | A 26-key miss near a seam is remembered. If the typed string cannot form pinyin, the neighbor key is used. T9 decodes `2`–`9` digit strings into pinyin. |
| **Rime schemas** | Luna Pinyin is bundled. Ice, Frost, and Mint can be downloaded in Settings. If the schema and dictionaries are unchanged, startup skips a full redeploy. |
| **On-device voice** | The default engine is streaming X-ASR. It recognizes Chinese and English only, and types as you speak. TinyASR, SenseVoice, and Qwen3 are also available; SenseVoice and Qwen3 include Japanese. |
| **TinyASR live streaming** | With TinyASR selected, partial results stream into the text field for the current language pack. Auto-detect starts in the system language. If another language is heard, the matching model re-recognizes what was already said. Pause corrections replace only the changed words. |
| **No key leak while loading** | Until pinyin is ready, the on-screen keyboard stays locked and the top bar shows 「拼音加载中」. Keys do not leak as English letters during Rime deploy. |

Hardware-keyboard features from TapFeet stay in this fork: candidate keys on the bottom row, swipe gestures, and Alt lock.

---

## Download & Install

Download the latest APK from [GitHub Releases](https://github.com/joei4cm/Maizi-IME/releases/latest). File names look like `mz.ime-vX.Y.Z.apk`. In-app update checks query GitHub Releases.

1. Install the APK and enable Maizi-IME in system settings.
2. On first launch, you can follow the in-app setup wizard.
3. Hardware-keyboard phones apply a layout preset on first install. Touch phones default to 26-key.

If you are moving from package id `tapfeet.ime`, uninstall the old app first, then install `mz.ime`.

Requires Android 6.0 (API 23) or later.

---

## Supported Devices

| Device | Examples | Input |
| --- | --- | --- |
| Q25 | BlackBerry Classic clone | Hardware keyboard, deep support |
| Unihertz Titan | Titan 2 / Titan 2 Elite / Titan Slim / Titan Pocket | Hardware keyboard |
| BlackBerry KEY | KEYone / KEY2 / KEY2 LE | Hardware keyboard |
| Ordinary Android phones and tablets | Devices without a hardware keyboard | On-screen 26-key or T9 |

Current keyboard presets: touch keyboard, BlackBerry, Titan2, Titan2 Elite, and Titan2 Elite (remapped).

---

## Core Features

### Physical keyboard

Hardware-keyboard phones can type and pick candidates with physical keys. First install applies a preset for the model and keyboard touch surface. You can change it later in **Settings → Keyboard → Physical keyboard**.

**Candidate keys.** Bottom-row keys map to candidate slots. This can be turned off in physical-keyboard settings.

| Candidate | 1 | 2 | 3 | 4 | 5 |
| --- | --- | --- | --- | --- | --- |
| Q25 / BlackBerry KEY | Left Shift | `0` | Space | Sym | Right Shift |
| Titan 2 | Left Shift | Control | Space | Tab | Right Alt |
| Titan 2 Elite | Alt | Left Shift | Space | Fn | Right Shift |

The default Titan 2 Elite layout leaves the system Back key alone. Swipe left or right on the keyboard touch surface to page candidates. If you remapped ⭕️ to `0` and ⬛️ to `Ctrl` in system key settings, use **Apply Elite remapped candidate layout** on the physical-keyboard page.

When candidates are visible, number keys `1`–`5` also pick that slot on the current page. `Alt + number` does the same. These bindings can be changed.

**Keyboard swipes.** Keyboards with a touch surface, such as Titan 2 Elite, can swipe on the keys. Defaults: swipe up to commit Chinese, swipe down to commit raw pinyin or English, swipe left or right to page, two-finger swipe to switch pinyin and English. With no candidates, left or right swipe moves the cursor. Change gestures in **Settings → Keyboard → Physical keyboard → Swipe**.

**Alt lock and long-press symbols.** Double-tap the lock key (Left Alt by default) to keep Alt on later keys. Tap Alt, Space, or Enter to unlock. With long-press symbols on, long-press a letter or number to type that key's symbol. Sym opens the symbol, emoji, and kaomoji panel. Items in that panel follow QWERTY key positions.

| Shortcut | Action |
| --- | --- |
| Alt + Space | Cycle enabled input methods |
| Shift + Space | Open the system input-method picker |
| Short-press Shift in pinyin | Switch Chinese and English |
| Titan `Sym + N`, BlackBerry `Right Shift + N` | Switch pinyin and English |
| Titan `Sym + R`, BlackBerry `Right Shift + R` | Start or stop voice input |
| Titan `Sym + G`, BlackBerry `Right Shift + G` | Open quick phrases |
| Titan `Sym + O`, BlackBerry `Right Shift + O` | Open clipboard history |

On Titan 2 Elite, Left Shift and Left Alt pick candidates while pinyin candidates are showing. Use `Sym + N` then to switch pinyin and English. Copy, paste, and cursor actions live in **Settings → Keyboard → Shortcuts**.

**Settings → Keyboard → Physical keyboard → Key test** shows scan codes and modifiers.

### On-screen keyboard

Touch phones default to 26-key. Long-press `?123` in the lower left to switch to T9. On T9, tap **26键** to switch back. **Settings → Keyboard → On-screen keyboard** remembers the last layout.

| Layout | Chinese | English |
| --- | --- | --- |
| 26-key | Letter-by-letter pinyin | Letter-by-letter, plus word suggestions |
| T9 | Digit strings on `2`–`9` decoded as pinyin | Multi-tap letters on the same key |

Use 26-key for Shuangpin and Wubi. T9 decodes full-pinyin digits.

A tap near the center of a 26-key still types that key. If the tap lands near a seam and the string can no longer form pinyin, the neighbor key is used. If both strings can form pinyin, both readings appear in the candidate list. With candidates showing, swipe up on a letter key to commit that candidate, and swipe left or right to page.

Until pinyin is ready, the on-screen keyboard stays locked and the top bar shows 「拼音加载中」. Only the globe key can switch to English then.

On a hardware-keyboard phone, typing on the physical keys hides the on-screen keys and keeps the horizontal candidate bar at the bottom. Keyboard-surface swipes pick and page that bar. That is the follow-input-device candidate mode; touching the screen brings the on-screen keyboard back.

### Candidates and appearance

The settings home page is grouped as Typing, Keyboard, Candidates, Appearance, Assist, System, and About.

The candidate bar can change numbers, pinyin hints, font, size, order, and commit animation. Noto Sans SC is bundled, with Plangothic for rare CJK extension characters. You can also import a TTF or OTF font for candidate text only.

Type `v` first in pinyin for dates, Chinese numerals, or a small calculator. With the contacts dictionary on, Chinese contact names can be typed in pinyin. Names stay on the device. Translation glosses are on by default. Online sentence translation is off by default. Change both in **Settings → Assist → Translation**.

The idle top bar hides by default and shows again when candidates appear. Theme follows the system by default.

---

## Chinese Engines & Rime

Open **Settings → Typing → Chinese pinyin engine** and tap an engine to load it. Fcitx pinyin, Shuangpin, Rime, and Wubi are in the main APK. The default is Fcitx pinyin.

| Option | Notes |
| --- | --- |
| Fcitx pinyin | Default |
| Shuangpin | Bundled |
| Rime | Bundled Luna Pinyin, simplified |
| Rime Ice | First tap downloads about 47 MB of prebuilt data from [iDvel/rime-ice](https://github.com/iDvel/rime-ice) |
| Rime Frost | First tap downloads about 42 MB. First use compiles dictionaries. Source: [gaboolic/rime-frost](https://github.com/gaboolic/rime-frost) |
| Rime Mint | First tap downloads about 23 MB. First use compiles dictionaries. Source: [Mintimate/oh-my-rime](https://github.com/Mintimate/oh-my-rime) |
| Wubi | Bundled |

Ice, Frost, Mint, and Luna share the Rime engine. The three downloadable packs can stay cached together. Tap one to make it active. If the schema and dictionaries are unchanged, the next launch reuses the last successful deploy.

Do not install the separate Rime plugin APK. It shares the same data directory as the built-in engine.

Japanese is bundled. Add **日语** under **Settings → Typing → Input methods**. The 26-key and hardware keyboards take romaji. When the saved touch layout is the nine-key pad, Japanese uses a kana flick keyboard: tap for the first kana in a row, and flick left, up, right, or down for the rest. Typing only the start of a word still shows predictions. A romaji slip is corrected when exactly one neighboring key makes the spelling possible. Space converts, and Enter commits. With translation gloss on, Japanese candidates show Chinese and English meanings. Cantonese, Zhuyin, Korean, and similar languages need a plugin from **Settings → System → Plugins**, then enable them under Input methods. English is in the main APK. Vietnamese, Thai, and Sinhala use their plugins. Custom table dictionaries can be imported in the app. Do not install the Anthy plugin.

---

## On-device Voice Input

Speech recognition runs on the device. The first use downloads the selected model. In **Settings → Assist → Voice input**, each engine has its own row. You can download or delete one model without switching engines.

| Engine | Size | Notes |
| --- | --- | --- |
| Streaming X-ASR (default) | About 128 MB | Chinese and English only. The preview moves forward as you speak. |
| TinyASR | About 36 MB per pack | Download the pack for the selected language, including Japanese. TinyASR streams partials itself. |
| SenseVoice-Small | About 230 MB | Chinese, English, Japanese, Korean, and Cantonese. Corrects the utterance at the end. |
| Qwen3-ASR 0.6B | About 940 MB | 30 languages, including Japanese. Corrects the utterance at the end. |

**TinyASR live streaming.** With TinyASR selected, the preview in the text field follows speech. TinyASR recognizes one language at a time. The default language is auto-detect: it starts streaming in the system language. If another language is heard, it switches to that model and re-recognizes what was already said. If the utterance is too short or unclear, it stays on the system language. You can also pick a language, including Simplified Chinese, Traditional Chinese, Cantonese, English, Japanese, Korean, French, and German. Changing language downloads that pack. TinyASR also needs about 2 MB of silence detection. Auto-detect downloads about 4 MB more for language identification. After a pause, if earlier words change, only the changed words are replaced.

On a hardware keyboard, `Sym + R` (BlackBerry: `Right Shift + R`) starts or stops voice input. On the touch keyboard, tap the microphone on the top bar. A waveform appears: still when there is no sound, moving with volume when there is sound. By default, a few seconds of silence ends the session.

Quick phrases and clipboard history use `Sym + G` and `Sym + O`. Edit phrases in **Settings → Typing → Quick phrases**.

---

## Build from Source

Versions follow [`build-logic/convention/src/main/kotlin/Versions.kt`](build-logic/convention/src/main/kotlin/Versions.kt):

- Android SDK Platform 36 and Build-Tools 36.1.0
- Android NDK 28.0.13004108 and CMake 3.31.6
- [extra-cmake-modules](https://github.com/KDE/extra-cmake-modules)
- GNU Gettext, including `msgfmt`

On Windows, enable Developer Mode and run `git config --global core.symlinks true`.

```shell
git clone https://github.com/joei4cm/Maizi-IME
cd Maizi-IME
git submodule update --init --recursive
./gradlew assembleDebug
```

To build one ABI only:

```shell
./gradlew :app:assembleDebug -PbuildABI=arm64-v8a
```

The repo also has a Nix shell in `flake.nix`. Under Nix you can run `./gradlew` directly.

---

## Project Structure

```text
app/        IME app: UI, keyboards, candidates, voice, Rime packs, updates
lib/        Fcitx5, libime, and Chinese addon engines
plugin/     Optional language plugins (Zhuyin, Jyutping, Korean, ...) and clipboard filter
docs/       User manual, changelog, app icon
```

Step-by-step use is in the [user manual](docs/USER_MANUAL.md). Version notes are in the [changelog](docs/更新内容.txt).

---

## FAQ

**On Q25, long-pressing Alt turns letters into symbols.**  
That is a system-level Alt sticky lock. It happens before the IME receives the key. Press Space once to clear it. This is separate from the IME's own double-tap Left Alt lock.

**Chinese characters show as boxes.**  
Open **Settings → Candidates → Candidate bar** and check the current font. Common characters and CJK extension glyphs are already bundled.

**Rime fails to load.**  
Make sure the separate Rime plugin is not installed. Ice, Frost, and Mint need their schema packs downloaded first.

---

## Privacy

Typing and speech recognition run on the device. The app declares network permission for update checks, voice-model downloads, Rime schema downloads, and optional online sentence translation. With those optional features off, everyday typing does not need the network. The contacts dictionary needs contacts permission. Names stay on the device.

---

## Upstream & Credits

Maizi-IME is a fork. Core pieces come from:

- Fork source: [TapFeet](https://github.com/izilooong/TapFeet)
- Android port: [fcitx5-android](https://github.com/fcitx5-android/fcitx5-android)
- Input-method framework: [Fcitx5](https://github.com/fcitx/fcitx5)
- Rime engine: [librime](https://github.com/rime/librime)
- Optional schemas: [Rime Ice](https://github.com/iDvel/rime-ice), [Rime Frost](https://github.com/gaboolic/rime-frost), [Mint / oh-my-rime](https://github.com/Mintimate/oh-my-rime)
- On-device speech runtime: [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx)
- TinyASR library and models: [dkaraush/tinyasr](https://github.com/dkaraush/tinyasr), [TelegramMessenger/TinyASR](https://huggingface.co/TelegramMessenger/TinyASR)
- Bundled fonts: [Noto Sans SC](https://github.com/notofonts/noto-cjk), [Plangothic](https://github.com/Fitzgerald-Porthmouth-Koenigsegg/Plangothic_Project)

---

## License

This project uses **LGPL-2.1-or-later**. See [LICENSE](LICENSE).

Bundled fonts are Noto Sans SC and a Plangothic CJK-extension fallback. Both are SIL Open Font License 1.1. Files are in `app/src/main/assets/fonts/`. TinyASR code and models follow the upstream Apache License 2.0.
