# EasyPlaceFix

EasyPlaceFix is a client-side Fabric add-on for Litematica. It improves schematic block placement by supplying block-specific hit results, correcting placement orientation, and handling interactions that vanilla Easy Place does not cover reliably.

## Features

- Places schematic blocks with block-specific hit positions and repeat interactions.
- Sends server-bound rotations needed by directional blocks and can optionally restore the player's original rotation.
- Supports optional relaxed matching for walls, fence gates, trapdoors, and coral fans.
- Provides optional inventory matching that ignores item components (NBT).
- Adds an option to allow interactions with blocks that would otherwise stop Easy Place.
- Can check whether the block in front of a schematic observer has been placed correctly.
- Includes special handling for containers, signs, flower pots, pistons, and crafters.
- Adds EasyPlaceFix options to Litematica's configuration screen.

## Compatibility

This source branch targets **Minecraft 1.21.1**, Fabric Loader, Java 21, and the 1.21.1 releases of Litematica and MaLiLib.

Recommended dependency versions:

- Minecraft 1.21.1
- Fabric Loader 0.16.14 or newer
- Fabric API 0.116.6+1.21.1
- Litematica 0.19.58
- MaLiLib 0.21.9

Install matching Fabric builds of Litematica and MaLiLib. EasyPlaceFix works with Litematica's **AUTO** protocol, including single-player; no protocol change is required.

## In-game settings

Open Litematica's configuration screen (default hotkey: `M` + `C`) and use the **Easy Fix** tab, or find the EasyPlaceFix options in the **Generic** tab. Enable **Enable EasyPlace Fix** to activate the custom placement behavior.

EasyPlaceFix uses its own client-tick task queue and does not require TickPredictor.

## Installation

1. Install Fabric Loader for Minecraft 1.21.1 and run the game with Java 21.
2. Install Fabric API, Litematica, and MaLiLib versions compatible with Minecraft 1.21.1.
3. Place the EasyPlaceFix JAR in the instance's `mods` directory.
4. Open Litematica's configuration screen and enable **Enable EasyPlace Fix**. Configure the additional options as needed.

## Build from source

Requirements: Java 21 and an internet connection for Gradle to download Minecraft and mod dependencies.

On Windows, run:

```powershell
.\gradlew.bat clean build
```

The remapped mod JAR is created under `build/libs/` and includes the target Minecraft and mod versions in its filename (for this release: `EasyPlaceFix-mc1.21.1-0.6.2.jar`). To launch the development client, run:

```powershell
.\gradlew.bat runClient
```

## Credits

EasyPlaceFix is based on the original project by **223225zzzkkk**:
[https://github.com/223225zzzkkk/easyplaceFix](https://github.com/223225zzzkkk/easyplaceFix)

The project is distributed under the MIT License. See [LICENSE](LICENSE).
