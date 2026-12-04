<p align="center">
  <img src="logo.png" alt="The Beyond x C2ME Compat logo" width="200">
</p>

# The Beyond x C2ME Compat

A tiny NeoForge mod for Minecraft **1.21.1** that makes [The Beyond](https://www.curseforge.com/minecraft/mc-mods/the-beyond) work together with [C2ME (Concurrent Chunk Management Engine)](https://modrinth.com/mod/c2me-neoforge).

## The problem

The Beyond's rising blocks (`RisingBlockEntity`) check every tick whether the block above them is solid. They do this with `Level#getBlockState`. If the chunk at that position is not loaded, the call loads it **synchronously**. With C2ME's multithreaded chunk system this can stall or freeze the server.

## The fix

One mixin wraps that single `getBlockState` call in `RisingBlockEntity#onGround()`:

```java
return level.hasChunkAt(pos) ? original.call(level, pos) : Blocks.AIR.defaultBlockState();
```

- **Chunk loaded:** same behavior as before.
- **Chunk not loaded:** the position counts as air and no chunk gets loaded.

## Installation

1. Install NeoForge 21.1.x for Minecraft 1.21.1.
2. Put the jar into the `mods` folder of your server and/or client.

Notes:
- The mod works on either side by itself, so clients and servers don't have to match.
- The Beyond and C2ME are optional dependencies. Without The Beyond the mixin simply does nothing, and without C2ME the fix does no harm.
- Tested against The Beyond 1.0.1 and C2ME 0.4.0-alpha.0.124 (NeoForge).

## Building

```
./gradlew build
```

The jar ends up in `build/libs/`.

The game tests compile against The Beyond, which is not part of this repository. To run them:

1. Put `the_beyond-1.0.1.jar` into both `libs/` and `run/mods/`.
2. Run:

   ```
   ./gradlew runGameTestServer
   ```

The tests check three cases:
- A rising block over an unloaded chunk does not load it.
- A block above still stops a rising block in a loaded chunk.
- Air above does not stop a rising block in a loaded chunk.

## License

GNU Lesser General Public License v3.0 only (LGPL-3.0-only). See [LICENSE](LICENSE) and [LICENSE-GPL](LICENSE-GPL). The LGPL builds on the GPL, so both texts are included.
