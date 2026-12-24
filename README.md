<div align="center">

<img src="src/main/resources/assets/ciptick/icon.png" width="128" alt="Ciptick icon">

# Ciptick

**Control Minecraft tick speed with smooth pistons, matching sound pitch, noclip and long reach.**

[![build](https://github.com/Cipolit/Ciptick/actions/workflows/build.yml/badge.svg)](https://github.com/Cipolit/Ciptick/actions/workflows/build.yml)
![Minecraft](https://img.shields.io/badge/Minecraft-26.4.1-3C8527)
![Loader](https://img.shields.io/badge/Loader-Fabric-DBD0B4)
[![License](https://img.shields.io/badge/License-GPL--3.0-blue)](LICENSE)

</div>

## Features

| Feature | Default key |
|---|:-:|
| Faster / slower (step 1 to 20) | Page Up / Page Down |
| Double / halve speed | K / J |
| Reset to 20 TPS | R |
| Toggle between 20 TPS and your own speed | Home |
| Open settings | U |
| Freeze / unfreeze ticks | H |
| Step one tick, while frozen | B |
| Noclip, while flying (singleplayer) | N |
| Long reach, 64 blocks (singleplayer) | V |

### Tick control

- Speed from 1 to 200 TPS
- Freeze ticks and step one tick at a time
- Client speeds up with the server above 20 TPS (optional)
- Player can move at normal speed while the world is faster or slower (optional)
- Sound pitch follows the speed (optional)
- Speed, freeze and step messages on screen (optional)

### Smooth pistons

- Frame-by-frame piston animation, 2 to 3 ticks long
- Stays in step after freeze and unfreeze

### Noclip

- Fly through blocks, without being pushed by pistons, blocks or fluids
- Aim past the blocks you are standing in, and place blocks around yourself
- Third-person camera goes through walls

### Noclip dithering

Nearby blocks become see-through with a pixel pattern while noclipping.

| Setting | Range | Default |
|---|:-:|:-:|
| Distance (blocks) | 1 to 32 | 4 |
| Pixel size | 1 to 8 | 1 |
| Nearest visibility | 0 to 100% | 50% |

Supports the vanilla and Sodium terrain renderers, and keeps working when another mod disables fog, such as Camera Tweaks.

### Settings

- Hover over a setting to read what it does
- English and Indonesian

On multiplayer, Ciptick sends `/tick` commands, so you need operator permission.

## Requirements

| | Version |
|---|---|
| Minecraft | 26.4.1 |
| Fabric Loader | 0.20.1 or newer |
| Java | 25 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api) | required |
| [YetAnotherConfigLib](https://modrinth.com/mod/yacl) | 3.9.12 or newer |
| [Mod Menu](https://modrinth.com/mod/modmenu) | optional |

## Installation

1. Install Fabric Loader for Minecraft 26.4.1.
2. Download `ciptick-1.1.0+26.4.1.jar` from the [v1.1.0 release](https://github.com/Cipolit/Ciptick/releases/tag/v1.1.0).
3. Put the Ciptick jar, Fabric API and YetAnotherConfigLib into your `mods` folder.

## Usage

Press the keys above in game, or open Ciptick from Mod Menu. Keys can be changed in Options > Controls. Settings are saved to `config/ciptick.json`.

## Building

```bash
./gradlew build
```

The jar is written to `build/libs/`.

## License

[GPL-3.0](LICENSE) © Cipolit
