# CB2Txt

Select an area and the mod finds every command block inside, writing each one to its own `.txt`. Every export gets a new folder with one file per block: `001_x_y_z.txt`. Relative `~ ~ ~` coordinates are resolved to absolute ones based on the block's own position, so the files are ready to use as they are.

## Features

- Finds every command block in the selected area: impulse, chain and repeating.
- One file per block, named with an index and the coordinates.
- Resolves `~` and `~N` into absolute coordinates from the block position.
- Each export goes into its own dated folder: `cb2txt/2026-12-02_23-32-59_name/`.
- If there are no command blocks, nothing is created and the mod says so.
- Guards against selecting a whole world: anything over 262,144 blocks is refused.

## Menu

Press **K**:

- two corners of the area, three coordinate fields each; the fields start empty and remember what you typed;
- **Position** next to each corner — fill that corner with your coordinates;
- a name field;
- **Export** — write this area out;
- a list of recent exports — click to open the folder;
- **Open folder** and **Refresh**.

## Commands

| Command | What it does |
| --- | --- |
| `/cb2txt pos1` | set corner 1 at your position |
| `/cb2txt pos2` | set corner 2 |
| `/cb2txt info` | show the area and how many command blocks are in it |
| `/cb2txt export [name]` | export the selection |
| `/cb2txt area x1 y1 z1 x2 y2 z2 [name]` | export by coordinates, works from the server console too |

## Where files go

`<game dir>/cb2txt/<date>_<name>/`

For singleplayer that's `.minecraft/cb2txt/`, for a server it's the server folder.

## Limits

- The area is capped at 262,144 blocks.
- Only command blocks are exported, not redstone or structures.
- `~` inside NBT and selectors is left alone — only coordinates passed as standalone arguments are resolved.
- Without the mod on the server, `/cb2txt` doesn't exist there.
