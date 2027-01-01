<div align="center">

<img src="docs/maizi-icon.png" width="128" height="128" alt="麦子输入法" />

# 麦子输入法 · Maizi-IME

**一套 APK，覆盖实体全键盘手机和普通全触摸 Android 手机的中文输入法。**

中文界面显示「麦子输入法」，其他语言显示「MZ IME」。安装包 ID 是 `mz.ime`。

[![Latest Release](https://img.shields.io/github/v/release/joei4cm/Maizi-IME?label=Release)](https://github.com/joei4cm/Maizi-IME/releases/latest)
[![License](https://img.shields.io/badge/License-LGPL--2.1--or--later-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-23%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/about/versions)
[![Fork](https://img.shields.io/badge/Fork-izilooong%2FTapFeet-orange)](https://github.com/izilooong/TapFeet)

[下载 APK](https://github.com/joei4cm/Maizi-IME/releases/latest) · [用户手册](docs/USER_MANUAL.md) · [更新内容](docs/更新内容.txt) · [English](#english)

</div>

> **本仓库是 [`izilooong/TapFeet`](https://github.com/izilooong/TapFeet)（大脚输入法）的 fork。**  
> 大脚输入法基于 [`fcitx5-android`](https://github.com/fcitx5-android/fcitx5-android) 二次开发。麦子输入法在此基础上继续做触摸键盘、中州韵方案、本地语音和日常输入体验。

---

## English

**Maizi-IME** is an Android Chinese IME. One APK serves both hardware-keyboard phones (Q25, Titan, BlackBerry KEY) and ordinary touch phones (26-key or T9).

This repository is a **fork of [izilooong/TapFeet](https://github.com/izilooong/TapFeet)**. Relative to that upstream, this fork adds a universal touch layout, built-in Rime with optional Ice / Frost / Mint packs, and on-device voice engines including streaming X-ASR and TinyASR live partials.

Download the latest APK from [GitHub Releases](https://github.com/joei4cm/Maizi-IME/releases/latest). The package id is `mz.ime`. Builds signed as `tapfeet.ime` cannot be upgraded in place.

---

## 相对上游，这个 fork 多了什么

对照当前 [`izilooong/TapFeet`](https://github.com/izilooong/TapFeet) 的代码与说明，麦子输入法主要多出这些已经落地的能力：

| 方向 | 麦子输入法现在有的 |
| --- | --- |
| **一套包装两种机** | 实体全键盘机和普通触摸机共用同一个 APK。触摸机默认 26 键，可切九键。 |
| **屏幕键盘** | 26 键点偏会记下邻键；整串拼不成拼音时改打备选。九键把 `2`–`9` 数字串解成拼音。 |
| **中州韵方案** | 主包装进朙月拼音。雾凇、白霜、薄荷可在设置里下载。方案和词库没变时，启动跳过整库重新部署。 |
| **本地语音** | 默认流式 X-ASR，可中英混说并边说边出字。另可选 TinyASR、SenseVoice、Qwen3。上游目前提供 SenseVoice 按需下载。 |
| **TinyASR 边说边出字** | 选 TinyASR 后按语言包流式预览；自动检测时先按系统语言出字，听清后再换模型重认。 |
| **加载期间不漏键** | 拼音还没就绪时屏幕键盘先锁住，顶栏显示「拼音加载中」，避免中州韵部署期间按键漏成英文字母。 |

实体键盘上的巨硬选字、飞字手势、Alt 锁定，来自大脚输入法，这个 fork 继续保留。

---

## 下载与安装

从本仓库的 [GitHub Releases](https://github.com/joei4cm/Maizi-IME/releases/latest) 下载最新 APK，文件名形如 `mz.ime-vX.Y.Z.apk`。应用内「检查更新」查询 GitHub Releases。

1. 安装 APK，在系统设置里启用麦子输入法。
2. 首次打开可走应用内「设置向导」。
3. 实体键盘机首次安装会按机型套用键盘预设；触摸机默认 26 键。

从包名 `tapfeet.ime` 换过来时，需要先卸载旧版，再安装 `mz.ime`。

系统要求：Android 6.0（API 23）及以上。

---

## 适合哪些设备

| 设备 | 代表型号 | 输入方式 |
| --- | --- | --- |
| Q25 | BlackBerry Classic 复刻 | 实体键盘，深度适配 |
| Unihertz Titan | Titan 2 / Titan 2 Elite / Titan Slim / Titan Pocket | 实体键盘 |
| BlackBerry KEY | KEYone / KEY2 / KEY2 LE | 实体键盘 |
| 普通 Android 手机和平板 | 无实体键盘的机型 | 屏幕 26 键或九键 |

键盘预设目前有：触屏键盘、BlackBerry、Titan2、Titan2 Elite、Titan2 Elite（改键）。

---

## 核心功能

### 实体键盘

实体键盘机可以用物理键完成输入和选字。首次安装会按机型和键盘触摸面套用预设，之后仍可在「设置 → 键盘 → 物理键盘」里改。

**巨硬选字。** 底排功能键直接对应候选位置。可在物理键盘设置里开关。

| 候选 | 1 | 2 | 3 | 4 | 5 |
| --- | --- | --- | --- | --- | --- |
| Q25 / BlackBerry KEY | 左 Shift | `0` | 空格 | Sym | 右 Shift |
| Titan 2 | 左 Shift | Control | 空格 | Tab | 右 Alt |
| Titan 2 Elite | Alt | 左 Shift | 空格 | Fn | 右 Shift |

Titan 2 Elite 默认这套键位避开系统返回键。键盘触摸面左右滑可以翻页。若已在系统按键设置里把 ⭕️ 改成 `0`、⬛️ 改成 `Ctrl`，可在物理键盘页点「套用 Elite 改键巨硬布局」。

候选可见时，数字键 `1`–`5` 也能选当前页对应候选。`Alt + 数字` 同样选词。这些键位都可以改。

**键盘飞字。** 带触摸面的键盘（例如 Titan 2 Elite）可以在键面上滑。默认上滑选中文，下滑上屏拼音或英文，左右滑翻页，双指左右滑切换拼音和英文。没有候选时，左右滑移动光标。手势在「设置 → 键盘 → 物理键盘 → 飞字」里改。

**Alt 锁定和长按出符号。** 双击锁定键（默认左 Alt）后，后续按键都带 Alt。再按 Alt、空格或回车解锁。打开「长按按键输入符号」后，长按字母或数字直接上屏该键的符号。Sym 打开符号、表情和颜文字窗口，窗口里的项目按 QWERTY 键位排布。

| 快捷键 | 作用 |
| --- | --- |
| Alt + 空格 | 在已启用的输入法之间循环 |
| Shift + 空格 | 打开系统输入法选择器 |
| 拼音下短按 Shift | 在中文和英文之间切换 |
| Titan 系 `Sym + N`，黑莓 `右Shift + N` | 切换拼音和英文 |
| Titan 系 `Sym + R`，黑莓 `右Shift + R` | 开始或结束语音输入 |
| Titan 系 `Sym + G`，黑莓 `右Shift + G` | 打开快捷短语 |
| Titan 系 `Sym + O`，黑莓 `右Shift + O` | 打开剪贴板历史 |

Titan 2 Elite 打拼音且候选还在时，左 Shift 和左 Alt 是选词键，这时用 `Sym + N` 切换拼音和英文。复制、粘贴、移动光标等动作在「设置 → 键盘 → 快捷键」里，键位可以改。

「设置 → 键盘 → 物理键盘 → 按键测试」可以查看物理键的扫描码和修饰键。

### 屏幕键盘

触摸机默认 26 键。长按左下角 `?123` 切到九键，九键上的「26键」切回来。「设置 → 键盘 → 屏幕键盘」会记住上次布局。

| 布局 | 中文 | 英文 |
| --- | --- | --- |
| 26 键 | 逐字母拼音 | 逐字母，并给出单词联想 |
| 九键 | `2`–`9` 的数字串解成拼音 | 同一键连点循环字母 |

双拼和五笔用 26 键。九键按全拼数字解码。

26 键点在键心附近仍出该键。点偏到键缝、而且这串字母已经拼不成拼音时，会改用旁边那个键。两串都能拼成拼音时，候选会把两种读法排在一起。有候选时，在字母键上滑可以把对应候选送上屏，左右滑翻页。

拼音还没就绪时，屏幕键盘会先锁住，顶栏显示「拼音加载中」，这时只有地球键可以切到英文。

实体键盘机默认也会显示屏幕键盘。只想用物理键时，点顶栏键盘按钮收起，或把候选窗口的显示模式改成「根据输入设备而定」。

### 候选和外观

设置首页按打字、键盘、候选、外观、辅助输入、系统、关于分组。

候选栏可以调整序号、拼音提示、字体、字号、排列方向和选字动画。内置 Noto Sans SC，并用遍黑体覆盖扩展区生僻字。也可以导入 TTF 或 OTF，只作用于候选文字。

拼音下先打 `v` 可以出日期、中文数字，或做简单计算。打开通讯录词库后，联系人里的中文姓名可以按拼音打出，姓名留在本机。翻译释义默认打开，联网整句翻译默认关闭，需要时在「设置 → 辅助输入 → 翻译」里改。

空闲时顶栏默认收起，出候选后再显示。主题默认跟随系统。

---

## 中文引擎与中州韵

「设置 → 打字 → 中文拼音引擎」点选即加载。小企鹅拼音、双拼、中州韵和五笔都在主安装包里。默认是小企鹅拼音。

| 选项 | 说明 |
| --- | --- |
| 小企鹅拼音 | 默认 |
| 双拼 | 内置双拼 |
| 中州韵 | 内置朙月拼音·简化字 |
| 雾凇拼音 | 首次点选下载约 47 MB 预编译包，来源 [iDvel/rime-ice](https://github.com/iDvel/rime-ice) |
| 白霜拼音 | 首次点选下载约 42 MB，第一次使用需要编译词库，来源 [gaboolic/rime-frost](https://github.com/gaboolic/rime-frost) |
| 薄荷拼音 | 首次点选下载约 23 MB，第一次使用需要编译词库，来源 [Mintimate/oh-my-rime](https://github.com/Mintimate/oh-my-rime) |
| 五笔 | 内置五笔 |

雾凇、白霜、薄荷和朙月共用中州韵引擎。三套方案包可以同时缓存，点选哪一套就启用哪一套。方案和词库没变时，再次打开输入法会直接用已经部署好的结果。

请勿再安装独立的中州韵插件，它会和内置引擎抢同一份数据。

粤语、注音、日语、韩语等在「设置 → 系统 → 插件」安装后，再到「输入法」里启用。主包装还带英语；越南语、泰语、僧伽罗语走对应插件。自定义码表可在应用内导入。

---

## 语音输入

语音识别在本机完成。第一次使用会下载所选模型。「设置 → 辅助输入 → 语音输入」的模型管理里，各引擎各占一行，可以单独下载或删除。

| 引擎 | 体积 | 说明 |
| --- | --- | --- |
| 流式 X-ASR（默认） | 约 128 MB | 中英文可以混说；说话时预览跟着往前走 |
| TinyASR | 每份约 36 MB | 按所选语言下载；选中后自己做边说边出字 |
| SenseVoice-Small | 约 230 MB | 中英日韩粤；流式预览之后，结束时再校正一遍 |
| Qwen3-ASR 0.6B | 约 940 MB | 更准、语种更多；流式预览之后，结束时再校正一遍 |

TinyASR 默认识别语言是自动检测：先按系统语言边说边出字，听清是另一种语言后再换模型，把已经说过的话重认一遍。也可以指定简体中文、繁体中文、英语、日语和法语、德语等语言。

物理键盘用 `Sym + R`（黑莓用 `右Shift + R`）开始或结束。触摸键盘点顶栏麦克风。开始后顶栏出现音浪：没声音时静止，有声音时按音量抖动。默认停说数秒后自动结束。

快捷短语和剪贴板历史分别用 `Sym + G` 和 `Sym + O`。短语在「设置 → 打字 → 快捷短语」里编写。

---

## 从源码构建

版本以 [`build-logic/convention/src/main/kotlin/Versions.kt`](build-logic/convention/src/main/kotlin/Versions.kt) 为准：

- Android SDK Platform 36、Build-Tools 36.1.0
- Android NDK 28.0.13004108、CMake 3.31.6
- [extra-cmake-modules](https://github.com/KDE/extra-cmake-modules)
- GNU Gettext，需要 `msgfmt`

Windows 需要开启开发者模式，并执行 `git config --global core.symlinks true`。

```shell
git clone https://github.com/joei4cm/Maizi-IME
cd Maizi-IME
git submodule update --init --recursive
./gradlew assembleDebug
```

只打一个 ABI 的调试包：

```shell
./gradlew :app:assembleDebug -PbuildABI=arm64-v8a
```

仓库里也有 Nix 开发环境（`flake.nix`）。Nix 下可以直接跑 `./gradlew`。

---

## 项目结构

```text
app/        输入法主体：界面、键盘、候选、语音、中州韵方案、更新
lib/        Fcitx5、libime、中文附加引擎等原生库
plugin/     可选语言插件（注音、粤拼、日语、韩语等）和剪贴板过滤
docs/       用户手册、更新内容、应用图标
```

更细的操作步骤见 [用户手册](docs/USER_MANUAL.md)。版本变化见 [更新内容](docs/更新内容.txt)。

---

## 常见问题

**Q25 长按 Alt 后字母变成符号。**  
这是系统层的 Alt 粘滞锁定，发生在输入法收到按键之前。再按一次空格即可解除。它和输入法自己的「双击左 Alt 锁定」是两套机制。

**汉字显示成方块。**  
先到「设置 → 候选 → 候选栏」确认当前字体。默认已经内置常用字和扩展区字体。

**中州韵加载失败。**  
确认没有再安装独立的中州韵插件。雾凇、白霜、薄荷需要先下载对应方案包。

---

## 隐私与联网

打字和语音识别在本机完成。应用声明了网络权限，用于检查更新、下载语音模型、下载中州韵方案包，以及打开联网整句翻译。关掉这些可选功能后，日常输入可以不依赖网络。通讯录词库需要读取联系人权限，姓名留在本机。

---

## 上游与致谢

麦子输入法是 fork，基础能力来自下面这些项目：

- Fork 来源：[大脚输入法 TapFeet](https://github.com/izilooong/TapFeet)
- Android 移植：[fcitx5-android](https://github.com/fcitx5-android/fcitx5-android)
- 输入法框架：[Fcitx5](https://github.com/fcitx/fcitx5)
- 中州韵引擎：[librime](https://github.com/rime/librime)
- 可选方案：[雾凇拼音](https://github.com/iDvel/rime-ice)、[白霜拼音](https://github.com/gaboolic/rime-frost)、[薄荷 / oh-my-rime](https://github.com/Mintimate/oh-my-rime)
- 本地语音运行时：[sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx)
- TinyASR 库与模型：[dkaraush/tinyasr](https://github.com/dkaraush/tinyasr)、[TelegramMessenger/TinyASR](https://huggingface.co/TelegramMessenger/TinyASR)
- 内置字体：[Noto Sans SC](https://github.com/notofonts/noto-cjk)、[遍黑体](https://github.com/Fitzgerald-Porthmouth-Koenigsegg/Plangothic_Project)

---

## 许可证

本项目使用 **LGPL-2.1-or-later**，详见 [LICENSE](LICENSE)。

内置字体为 Noto Sans SC 与遍黑体扩展区回退，均为 SIL Open Font License 1.1，文件在 `app/src/main/assets/fonts/`。TinyASR 相关代码与模型按其上游 Apache License 2.0 使用。
