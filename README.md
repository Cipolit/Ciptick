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

- Speed from 1 to 200 TPS
- Client speeds up with the server above 20 TPS
- Optional: player moves at normal speed while the world is faster or slower
- Smooth piston animation, 2 to 3 ticks
- See-through blocks with pixel dithering while noclipping (optional)
- Hover descriptions for every setting
- Sound pitch follows the speed (optional)
- Speed message on screen (optional)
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
