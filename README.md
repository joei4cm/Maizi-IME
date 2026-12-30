<img width="280" height="280" alt="麦子输入法" src="docs/maizi-icon.png" />

# 麦子输入法

英文名 **MZ IME**。中文界面显示「麦子输入法」，其他语言显示「MZ IME」。桌面图标是麦穗。

> 麦子输入法从 [大脚输入法（TapFeet）](https://github.com/izilooong/TapFeet) 分出来继续做。大脚输入法基于 [fcitx5-android](https://github.com/fcitx5-android/fcitx5-android) 二次开发。安装包 ID 是 `mz.ime`。从 `tapfeet.ime` 换过来的版本不能覆盖安装，需要先卸载旧版。

> 一套 APK 同时支持实体全键盘手机和普通全触摸安卓手机。实体键盘机首次安装会按机型自动套用对应键盘预设。

---

## 下载与安装

从本仓库的 [GitHub Releases](https://github.com/joei4cm/TapFeet/releases/latest) 下载最新 APK。应用内「检查更新」也查这里。

---

## 适配设备

| 设备系列 | 代表型号 | 适配状态 |
| --- | --- | --- |
| **Q25** | Q25 (BlackBerry Classic 复刻) | 深度适配 |
| **Unihertz Titan 系列** | Titan 2 / Titan 2 Elite / Titan Slim / Titan Pocket | 已适配 |
| **BlackBerry KEY 系列** | KEYone / KEY2 / KEY2 LE | 已适配 |
| **普通全触摸安卓** | 任意无实体键盘的手机 / 平板 | 屏幕 26 键 / 九键 |

实体 QWERTY 机与普通触摸机共用同一 APK。其他设备欢迎到 [Issues](https://github.com/joei4cm/TapFeet/issues) 反馈。

---

## 屏幕键盘（触摸机 / 收起实体键盘时）

默认 26 键全键盘；长按左下角 **?123**（键上标注 9键）切九键，九键上 **26键** 切回来。「设置 → 键盘 → 屏幕键盘」会记住上次布局。数字/符号页的 **ABC** 回到当前选中的那种。

| 布局 | 中文 | 英文 |
| --- | --- | --- |
| 26 键 | 逐字母拼音 | 逐字母 + 单词联想 |
| 九键 | 2–9 数字串解成拼音出候选 | 多击循环字母 + 单词联想 |

双拼、五笔请用 26 键。实体键盘机若只想用物理键：点顶栏键盘按钮收起屏幕键盘，或到「设置 → 候选与外观 → 候选栏 → 候选窗口」把显示模式设为「根据输入设备而定」。

26 键点在键心附近仍出该键。点偏到键缝时，会记下旁边那个键：整串拼不成拼音就改打备选；两串都能拼成拼音时，候选会把两种读法排在一起。有候选时，在字母键上滑可以把对应候选送上屏，左右滑翻页。

---

## 物理键盘专项适配

以下特性在所有支持的物理键盘设备上均可使用，部分特性源于 Q25 的深度定制需求。

### 巨硬模式（物理键盘选字）

物理键盘底排功能键直接映射候选词位置，无需触摸屏幕即可完成选词。可在「选项 → 物理键盘」中开关。

- **Q25 / BlackBerry KEY**：5 大金刚键（左 Shift、0、空格、Sym、右 Shift）对应候选词 1~5
- **Unihertz Titan 2**：顶部导航键 + 空格键快捷选词
- **Unihertz Titan 2 Elite**：巨硬居中为 Alt / 左 Shift / 空格 / Fn / 右 Shift。轻按 **Sym** 打开符号窗口。候选翻页用键盘触摸面左右滑。键盘触摸面：上滑选中文、下滑上屏拼音/英文、双指左右滑切换拼音和英文。

首次安装会按机型（以及键盘触摸面）自动套用预设；仍可在「选项 → 物理键盘 → 键盘布局预设」里改。

### Alt + 数字组合键选词

按住 Alt 或双击锁定 Alt，物理数字键（1~5）直接选词，空格键快速上屏。

<img width="680" height="150" alt="Alt 数字选词" src="https://github.com/user-attachments/assets/a27f825e-9000-4deb-adbc-e7a055097ab6" />

### 物理键盘布局切换

使用物理键盘前，确认预设与机型一致（首次安装会自动选）：

1. 进入 **选项 → 物理键盘**
2. 选择 **键盘布局预设**，切换为对应的实体键盘布局

<img width="480" height="480" alt="键盘布局预设" src="https://github.com/user-attachments/assets/59bfdde9-cb5a-4b23-b4e4-023fc34349c3" />

### 快捷输入法切换

| 快捷键 | 功能 |
| --- | --- |
| **Alt + 空格** | 循环切换输入法 |
| **Shift + 空格** | 弹出输入法选择面板 |
| **Shift**（拼音模式下） | 切换中/英文输入 |

### Alt 锁定

双击左 Alt 键锁定 Alt 状态，锁定后后续按键自动附加 Alt 修饰符。再次按 Alt / Space / Enter 即可解锁。可在「选项 → 物理键盘」中开关，触发键也可改。

### 按键测试页面

「选项 → 物理键盘 → 按键测试」可检测物理按键的扫描码和修饰键状态。

---

## 候选栏

| 设置项 | 说明 |
| --- | --- |
| **候选栏序号** | 可选择隐藏候选词前序号 |
| **编码提示** | 候选旁显示拼音/编码（默认开） |
| **候选字字体大小 / 导入字体 / 加粗 / 字距** | 可导入 TTF/OTF |
| **选字动画** | 选词时的视觉反馈，可关闭 |
| **候选栏排列顺序** | 左→右 / 右→左 |
| **隐藏状态栏** | 空闲时收起顶栏，出候选再显示 |
| **V 模式** | `v` + 数字/运算符：日期、中文数字、迷你计算 |
| **通讯录词库** | 把联系人中文名写成拼音词（需权限，可关） |

空闲顶栏从左到右是功能、表情、剪贴板、光标、语音、收起。设置和主题在功能里。

---

## 支持的语言

- 英语（含拼写检查）
- 中文：拼音、双拼、五笔、仓颉、自定义码表
  - 注音（Chewing 插件）
  - 粤拼（Jyutping 插件）
- 越南语（UniKey 插件）
- 日语（Anthy 插件）
- 韩语（Hangul 插件）
- 僧伽罗语（Sayura 插件）
- 泰语（Thai 插件）
- 通用输入法（RIME 插件）

中州韵引擎已内置。雾凇、白霜、薄荷方案可在「设置 → 中文拼音引擎」里下载。

---

## 构建与运行

### 环境依赖

- Android SDK Platform & Build-Tools 35
- Android NDK 25 与 CMake 3.22.1
- [extra-cmake-modules](https://github.com/KDE/extra-cmake-modules)
- GNU Gettext（需要 `msgfmt`）

Windows 需要开启开发者模式，并执行 `git config --global core.symlinks true`。

```shell
git clone https://github.com/joei4cm/TapFeet
cd TapFeet
git submodule update --init --recursive
./gradlew assembleDebug
```

仓库名目前仍是 `TapFeet`，之后会改成 `mz-ime`。改名之前用上面的地址；改名之后旧地址会跳转。

---

## 常见问题

### Q25 长按 Alt 触发系统级 Alt 锁定

在 Q25 上，长按物理 Alt 会触发系统层的 Alt 粘滞锁定。这发生在输入法收到按键之前，麦子输入法检测不到。再按一次空格即可解除。它和输入法自己的「双击左 Alt 锁定」不是同一件事。

---

## 许可证

本项目继承 LGPL-2.1-or-later，详见根目录 LICENSE。

内置字体为 Noto Sans SC 与遍黑体扩展区回退，均为 SIL Open Font License 1.1，文件在 `app/src/main/assets/fonts/`。

## 隐私

麦子输入法不要求联网权限，也不收集任何个人信息。

---

本仓库从大脚输入法（TapFeet）分出。基础输入能力来自 Fcitx5 与 fcitx5-android。
