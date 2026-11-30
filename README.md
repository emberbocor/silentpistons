# Silent Pistons

Wax your pistons with a honeycomb and they move without a sound.

A flying machine, a piston door or a busy farm clock fills the air with piston noise. Silent Pistons lets you wax a piston or sticky piston with a honeycomb. It then extends and retracts silently, and works exactly as before. Scrape the wax off with an axe and it sounds like a normal piston again.

The mod runs on the server only. Players join with a plain vanilla client.

Available for NeoForge, Forge and Fabric.

## Features

- **Wax with a honeycomb.** Right click a piston or sticky piston with a honeycomb. Its extend and retract sounds are gone from then on, for every player.
- **Undo with an axe.** Right click a waxed piston with an axe and it makes its normal sounds again.
- **Nothing else changes.** Movement, timing and redstone stay vanilla. Sculk sensors still detect the piston, and they also detect waxing and scraping, as with copper.
- **Moves with the piston.** A waxed piston that is pushed or pulled by another piston stays waxed, so a silent flying machine stays silent.
- **Saved with the world.** Wax survives server restarts and chunk reloads.
- **No config, nothing to install on clients.**

## How it works

| Action | Result |
|---|---|
| Honeycomb on a piston that is not waxed | The piston is waxed. One honeycomb is used (none in Creative mode), with the particles and sound of waxing copper. |
| Honeycomb on a waxed piston | Nothing happens, and the honeycomb is not used. |
| Axe on a waxed piston, without sneaking | The wax is removed. The axe loses 1 durability (none in Creative mode), with the particles and sound of scraping wax off copper. |
| Axe on a piston that is not waxed | Nothing happens. |
| Waxed piston pushed or pulled by another piston | It stays waxed at its new position, also when moved by a sticky piston or through slime and honey blocks. |
| Waxed piston broken, blown up or replaced by another block | The wax is gone. A piston placed there afterwards makes its normal sounds. |

- **Pistons.** The vanilla piston and sticky piston, extended or not. Click the piston body, not the piston head. Pistons added by other mods are not affected.
- **Sounds.** Only the extend and retract sounds of a waxed piston are silenced. Placing and breaking sounds, the sounds of the blocks it pushes and the sounds of other pistons stay as they are.
- **Looks.** A waxed piston looks the same as any other piston.
- **Hands.** The main hand goes first, as in vanilla. Waxing does not work in Adventure mode, as with copper.

## Requirements

| | NeoForge | Forge | Fabric |
|---|---|---|---|
| Minecraft | 26.1–26.1.2 | 26.1–26.1.2 | 26.1–26.1.2 |
| Java | 25 | 25 | 25 |
| Loader | NeoForge 26.1.0.1-beta or newer for your Minecraft version | Forge 62.0.0 (26.1), 63.0.0 (26.1.1) or 64.0.0 (26.1.2) or newer for that Minecraft version | Fabric Loader 0.18.4 or newer |
| Jar | `silentpistons-neoforge-26.1-26.1.2-<version>.jar` | `silentpistons-forge-26.1-26.1.2-<version>.jar` | `silentpistons-fabric-26.1-26.1.2-<version>.jar` |

On Minecraft 26.1–26.1.2, NeoForge and Forge are separate loaders that do not run each other's mods, so each has its own jar. Pick the jar that matches your server's loader. Fabric API is not needed.

### Client and server

Install the mod on the server only, on every loader. It adds no items, blocks, entities, sounds, commands, network messages or registries, so the server has nothing a client needs to know about:

- **NeoForge:** vanilla clients and NeoForge clients without the mod can join.
- **Forge:** vanilla clients and Forge clients without the mod can join. The mod is marked as server-only, so a Forge client without it still shows the server as compatible in the server list.
- **Fabric:** vanilla clients and Fabric clients without the mod can join.

The server decides which piston sounds it sends, so players without the mod hear the silence too. Installing it on a client as well does no harm.

In singleplayer, install it in your own game; the built-in server runs it.

## Saved data

Waxed pistons are stored by position in `data/silentpistons/marks.dat` of each dimension, and older worlds import their marks from `data/silentpistons.dat`.

## Removing the mod

The world opens normally and every piston makes its normal sounds again, because the mod does not change the blocks. The mod's data stays in the world folder; vanilla ignores it, and it does no harm. If you install the mod again, pistons that have not changed are waxed again. The mod cannot see changes made while it is removed, so if a waxed piston was moved or broken and a piston stands at that spot when the mod returns, that piston counts as waxed. Use an axe to remove the wax.

## Compatibility

- **Pistons added by other mods** are not supported.
- **Mods that change right click interactions** may conflict. A protection mod that cancels the right click stops the waxing too. A mod that handles honeycomb or axe clicks on pistons in its own way may get there first, or be skipped.
- **Mods that move blocks in their own way** (other than through vanilla pistons) do not carry the wax along.

## Building

Use JDK 25 and the included Gradle wrapper:

```
./gradlew build
```

The jars are written to `neoforge/build/libs/`, `forge/build/libs/` and `fabric/build/libs/`.

Development profiles use `runs/26.1/neoforge` for both NeoForge sides, and separate `runs/26.1/forge-client`, `forge-server`, `fabric-client` and `fabric-server` directories. These directories are ignored by Git.

## License

MIT, copyright emberbocor. See [LICENSE](LICENSE).

The original NeoForged template notice is retained in [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt).
