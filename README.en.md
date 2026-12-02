# CB2Txt

**Minecraft 26.3 · Fabric** · [Русская версия](README.md)

![Minecraft](https://img.shields.io/badge/Minecraft-26.3-62b47a)
![Loader](https://img.shields.io/badge/Loader-Fabric-e6bd5a)
![License](https://img.shields.io/badge/License-MIT-blue)

<img src="src/main/resources/assets/cb2txt/icon.png" width="128" alt="CB2Txt">

Select an area, and the mod finds every command block inside and writes each one to its own `.txt`. Every export gets a new folder with one file per block: `001_x_y_z.txt`. Relative `~ ~ ~` coordinates are resolved against the block's own position.

Install it on the client and on the server. Singleplayer works out of the box; on a server the mod has to be installed there too.

## Install

1. [Fabric Loader](https://fabricmc.net/use/) 0.19.0+ and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Drop the jar into `mods`. Java 25.
3. Ready-made archive: `dist/cb2txt-0.1.0.zip`.

Exports go to `<game dir>/cb2txt/<date>_<name>/`.

## Menu

Press **K** (same key closes it): area corners (three fields per corner), a "Position" button next to each corner to fill it with your coordinates, "Export", a list of recent exports, plus "Open folder" and "Refresh".

## Commands

```
/cb2txt pos1                        corner 1 at your position
/cb2txt pos2                        corner 2
/cb2txt info                        what's in the area
/cb2txt export [name]               export the selection
/cb2txt area x1 y1 z1 x2 y2 z2 [name]  export by coordinates (works from console/RCON)
```

## Limits

- Area is capped at 262,144 blocks.
- If there are no command blocks, nothing is written — the mod says so.
- Without the mod on the server, the commands don't exist there.

## Build

```
gradle build
```

Jar: `build/libs/cb2txt-26.3.x-0.1.0.jar`.

## How this was made

Code and text were written together with an AI assistant. The goals, behaviour, in-game testing and decisions are the author's.

## License

MIT — see [LICENSE](LICENSE).
