# CB2Txt

**Minecraft 26.3 · Fabric · client + server**

Select an area and the mod finds every command block inside, writing each one to its own `.txt`. Every export gets a new folder with one file per block: `001_x_y_z.txt`. Relative `~ ~ ~` coordinates are resolved to absolute ones based on the block's own position, so the files are ready to use as they are.

## Why

Command blocks are the fastest way to build something in a world and the most awkward way to share it. You can't copy a contraption as text — you hand over the whole world. CB2Txt pulls the commands out of an area and drops them into plain text files: readable, editable, diffable, easy to keep in git and paste into another world.

Use cases:

- back up a redstone contraption before rebuilding the area;
- take apart someone else's build and see what the commands do;
- move a mechanism to another server;
- keep a folder of tricks as text.

## Features

- Finds every command block in the selected area: impulse, chain and repeating.
- One file per block, named with an index and the coordinates.
- Resolves `~` and `~N` into absolute coordinates from the block position.
- Each export goes into its own dated folder: `cb2txt/2026-12-02_23-32-59_name/`.
- If there are no command blocks, nothing is created and the mod says so.
- Guards against selecting a whole world: anything over 262,144 blocks is refused.

## Menu

Press **K**:

- two corners of the area, three coordinate fields each;
- **From position** — fill the fields with your coordinates, 8×8×8;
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

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) 0.19.0+ and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Drop the jar into `mods`.
3. Java 25 is required.

Singleplayer works out of the box. On a server, install the mod both on the server and on the client. It does not work on Paper or Spigot — this is Fabric.

## Where files go

`<game dir>/cb2txt/<date>_<name>/`

For singleplayer that's `.minecraft/cb2txt/`, for a server it's the server folder.

## Limits

- The area is capped at 262,144 blocks.
- Only command blocks are exported, not redstone or structures.
- `~` inside NBT and selectors is left alone — only coordinates passed as standalone arguments are resolved.
- Without the mod on the server, `/cb2txt` doesn't exist there.

## Supported versions

26.3.

## FAQ

**The files are empty or missing.** There were no command blocks in the area; the mod says so in chat.

**Why are the coordinates not where I stood?** They are recalculated from the block's position, not the player's, so the command can be run from anywhere.

**Can I get a datapack instead of txt?** Not in this version — plain files only.

## How this was made

Code and text were written together with an AI assistant. The goals, behaviour, in-game testing and decisions are the author's. If something misbehaves, it's a bug worth an issue, not "the AI did it".

## License

MIT.
