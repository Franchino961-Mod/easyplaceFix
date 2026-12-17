# 🧱 EasyPlaceFix

**Accurate, reliable schematic block placement for Litematica on Fabric.**

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-green.svg)](https://www.minecraft.net/)
[![Version](https://img.shields.io/badge/version-0.6.2-blue.svg)](https://github.com/Franchino961-Mod/easyplaceFix/releases/tag/0.6.2)
[![Fabric](https://img.shields.io/badge/Fabric-0.16.14%2B-blue.svg)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://adoptium.net/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> 📝 **Changelog:** See [Docs/CHANGELOG.en.md](Docs/CHANGELOG.en.md) for version history.

---

## 📖 Overview

EasyPlaceFix is a client-side Fabric add-on for Litematica. It improves schematic placement with block-specific hit positions, correct directional orientation, and more reliable interactions for blocks that vanilla Easy Place does not handle consistently.

## ✨ Main Features

- **Accurate placement:** Uses block-specific hit positions and repeats interactions when a block requires them.
- **Correct orientation:** Sends the rotation needed by directional blocks, with an option to restore the player's previous rotation.
- **Flexible item matching:** Supports relaxed matching for selected blocks and optional inventory matching that ignores item components (NBT).
- **Additional interactions:** Can allow placement through otherwise obstructive interactions and verify placement in front of schematic observers.
- **Special block support:** Includes handling for containers, signs, flower pots, pistons, and crafters.
- **Integrated settings:** Adds EasyPlaceFix options to Litematica's configuration screens.

## 📦 Requirements

- **Minecraft:** 1.21.1
- **Java:** 21 or newer
- **Fabric Loader:** 0.16.14 or newer
- **Fabric API:** 0.116.6+1.21.1
- **Litematica:** 0.19.58
- **MaLiLib:** 0.21.9

Install Fabric-compatible versions of Litematica and MaLiLib for Minecraft 1.21.1.

## 📥 Installation

1. Install Fabric Loader for Minecraft 1.21.1 and launch the game once with Java 21.
2. Add Fabric API, Litematica, and MaLiLib to the instance's `mods` folder.
3. Download `EasyPlaceFix-mc1.21.1-0.6.2.jar` from the [0.6.2 release](https://github.com/Franchino961-Mod/easyplaceFix/releases/tag/0.6.2) and place it in `mods`.
4. Start the game and enable EasyPlaceFix in Litematica's settings.

## 🎮 In-game Settings

Open Litematica's configuration screen (default hotkey: `M` + `C`). Find the options in the **Easy Fix** tab or the **Generic** tab, then enable **Enable EasyPlace Fix**. Adjust the other options to suit your placement workflow.

EasyPlaceFix works with Litematica's **AUTO** protocol, including in single-player; no protocol change is required. It uses its own client-tick task queue and does not require TickPredictor.

## 🛠️ Build from Source

You need Java 21 and an internet connection so Gradle can download Minecraft and mod dependencies.

**Windows**

```powershell
.\gradlew.bat clean build
```

**Linux / macOS**

```bash
./gradlew clean build
```

The remapped JAR is written to `build/libs/`:

```text
EasyPlaceFix-mc1.21.1-0.6.2.jar
```

To launch the development client, run `.\gradlew.bat runClient` on Windows or `./gradlew runClient` on Linux/macOS.

## 🐛 Support & Feedback

Report bugs or request features on the [GitHub issue tracker](https://github.com/Franchino961-Mod/easyplaceFix/issues). Please include:

- EasyPlaceFix and Minecraft versions
- Fabric Loader, Fabric API, Litematica, and MaLiLib versions
- Steps to reproduce the issue
- Relevant logs or a crash report

## 🤝 Credits

EasyPlaceFix is based on the original project by [223225zzzkkk](https://github.com/223225zzzkkk/easyplaceFix). The 1.21.1 fork is maintained by **Franchino961** as part of [Franchino961-Mod](https://github.com/Franchino961-Mod).

## 📄 License

Distributed under the [MIT License](LICENSE).

---

**Made for the Litematica community.**
