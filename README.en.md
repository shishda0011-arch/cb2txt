# CB2Txt

**Minecraft 26.3 · Fabric** · [Русская версия](README.md) · [Download](../../releases/latest)

![Minecraft](https://img.shields.io/badge/Minecraft-26.3-62b47a)
![Loader](https://img.shields.io/badge/Loader-Fabric-e6bd5a)
![License](https://img.shields.io/badge/License-MIT-blue)

<img src="src/main/resources/assets/cb2txt/icon.png" width="128" alt="CB2Txt">

Select an area and the mod finds every command block inside, writing each one to its own `.txt`. Every export gets a new folder with one file per block: `001_x_y_z.txt`. Relative `~ ~ ~` coordinates are resolved to absolute ones from the block's own position, so the files are ready to use as they are.

The mod goes on the client and on the server. In singleplayer it works out of the box; on a server you need the mod installed and permission to run commands.

## What's new in 0.1.0

- A menu on **K** — the same key opens and closes it.
- A "Position" button next to each corner; coordinate fields start empty and remember what you typed.
- Its own icon and category name in "Controls → Key Binds".
- No more `index.txt`: only the block files and one folder per export.
- If the area has no command blocks, no folder is created.

## Download

The jar for 26.3 and a zip with the mod are in [Releases](../../releases/latest).

## Install

1. [Fabric Loader](https://fabricmc.net/use/) 0.19.0+ and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Drop the jar into `mods`. Java 25 required.
3. Exports go to `<game dir>/cb2txt/<date>_<name>/`.

## Menu

Press **K**:

- two corners of the area, three coordinate fields each;
- "Position" next to each corner — fill it with your coordinates;
- a name field;
- "Export" — write the area out;
- a list of recent exports, click to open the folder;
- "Open folder" and "Refresh".

## Commands

```
/cb2txt pos1                          corner 1 at your position
/cb2txt pos2                          corner 2
/cb2txt info                          what is in the area
/cb2txt export [name]                 export the selection
/cb2txt area x1 y1 z1 x2 y2 z2 [name] export by coordinates (works from console/RCON)
```

## Limits

- The area is capped at 262,144 blocks.
- Only command blocks are exported, not redstone or structures.
- `~` inside NBT and in selectors is left alone — only standalone coordinate arguments are resolved.
- Without the mod on the server, `/cb2txt` doesn't exist there.

## Build

```
gradle build
```

Jar: `build/libs/cb2txt-26.3.x-0.1.0.jar`.

## How this was made

The code and text were written together with an AI assistant (ML AI Code). Goals, behaviour, in-game checks and decisions are the author's.

## License

MIT — see [LICENSE](LICENSE).
